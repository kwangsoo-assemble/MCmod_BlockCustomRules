package kr.asmbl.block_custom_rules.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.IdentityHashMap;

import kr.asmbl.block_custom_rules.config.Render;
import kr.asmbl.block_custom_rules.config.Rules;
import kr.asmbl.block_custom_rules.rules.Resolved;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

/**
 * 26.4 는 그리기 층이 블록이 아니라 사각면 재질(`BakedQuad.materialInfo()`)에 붙는다 — 1.21.8 의 `getChunkRenderType` 같은 한 자리가 없다.
 * 그래서 규칙이 있는 블록은 사각면을 «규칙 층 · 기울임을 입힌 사본» 으로 바꿔 넘긴다. 규칙 없는 블록은 그대로 지나간다.
 * 아이템 그리기 종류도 바닐라 `MaterialInfo.of` 와 같은 짝으로 고른다(블록 아틀라스면 블록 아이템 시트 · 아니면 아이템 시트).
 * ⚠ 26.4 아이템 시트는 cutout · translucent 둘뿐이다 — 손 · 바닥 아이템 · 블록 디스플레이의 `solid` 는 cutout 으로 그린다.
 */
public final class BcrQuads {
	private BcrQuads() {
	}

	/** 규칙의 렌더 칸 · 바닐라 그대로면 null. */
	public static Render mode(BlockState state) {
		Resolved r = Rules.get(state);
		if (r == null) {
			return null;
		}
		Render m = r.render();
		return m == null || m == Render.DEFAULT ? null : m;
	}

	public static ChunkSectionLayer layer(Render mode) {
		return switch (mode) {
			case SOLID -> ChunkSectionLayer.SOLID;
			case CUTOUT -> ChunkSectionLayer.CUTOUT;
			default -> ChunkSectionLayer.TRANSLUCENT;
		};
	}

	/** 층 · 아이템 그리기 종류를 규칙대로 바꾼 사본 · 이미 같으면 그대로. */
	public static BakedQuad withMode(BakedQuad q, Render mode) {
		BakedQuad.MaterialInfo m = q.materialInfo();
		ChunkSectionLayer layer = layer(mode);
		boolean translucent = mode == Render.TRANSLUCENT;
		boolean blocks = TextureAtlas.LOCATION_BLOCKS.equals(m.sprite().atlasLocation());
		RenderType item = blocks
			? (translucent ? Sheets.translucentBlockItemSheet() : Sheets.cutoutBlockItemSheet())
			: (translucent ? Sheets.translucentItemSheet() : Sheets.cutoutItemSheet());
		if (m.layer() == layer && m.itemRenderType() == item) {
			return q;
		}
		RenderType glint = blocks
			? (translucent ? Sheets.translucentBlockItemGlintSheet() : Sheets.cutoutBlockItemGlintSheet())
			: (translucent ? Sheets.translucentItemGlintSheet() : Sheets.cutoutItemGlintSheet());
		RenderType special = blocks
			? (translucent ? Sheets.translucentBlockItemGlintSpecialSheet() : Sheets.cutoutBlockItemGlintSpecialSheet())
			: (translucent ? Sheets.translucentItemGlintSpecialSheet() : Sheets.cutoutItemGlintSpecialSheet());
		BakedQuad.MaterialInfo n = new BakedQuad.MaterialInfo(m.sprite(), layer, item, glint, special, m.tintIndex(), m.shadeDirectionOverride(), m.lightEmission());
		return new BakedQuad(q.position0(), q.position1(), q.position2(), q.position3(),
			q.packedUV0(), q.packedUV1(), q.packedUV2(), q.packedUV3(), q.direction(), n);
	}

	/** 휘기 — 아래 면 고정 · 위로 갈수록 민다(1.21.8 포즈 기울임과 같은 식). s = {kx, kz, 기둥 안 높이} */
	public static BakedQuad sheared(BakedQuad q, float[] s) {
		return new BakedQuad(shear(q.position0(), s), shear(q.position1(), s), shear(q.position2(), s), shear(q.position3(), s),
			q.packedUV0(), q.packedUV1(), q.packedUV2(), q.packedUV3(), q.direction(), q.materialInfo());
	}

	private static Vector3f shear(org.joml.Vector3fc p, float[] s) {
		float h = p.y() + s[2]; // 기둥 위 칸은 아래 칸 바닥에서 잰 높이
		return new Vector3f(p.x() + s[0] * h, p.y(), p.z() + s[1] * h);
	}

	/** 아이템 사각면 묶음 — 같은 묶음 · 같은 규칙이면 다시 만들지 않는다(매 프레임 불린다) · 묶음은 모델마다 하나라 같음은 동일성으로 본다(레코드 equals 는 사각면을 다 비교한다) · 리소스를 다시 읽으면 비운다. */
	private static final Map<ItemQuads, ItemQuads[]> ITEM_CACHE = new IdentityHashMap<>();

	public static ItemQuads items(ItemQuads quads, Render mode) {
		synchronized (ITEM_CACHE) {
			ItemQuads[] byMode = ITEM_CACHE.computeIfAbsent(quads, k -> new ItemQuads[Render.values().length]);
			ItemQuads hit = byMode[mode.ordinal()];
			if (hit == null) {
				List<BakedQuad> all = new ArrayList<>(quads.all().size());
				for (BakedQuad q : quads.all()) {
					all.add(withMode(q, mode));
				}
				hit = ItemQuads.split(all);
				byMode[mode.ordinal()] = hit;
			}
			return hit;
		}
	}

	/** 리소스 · 규칙이 다시 읽힐 때 — 묶음이 새로 생기니 버린다. */
	public static void clearCache() {
		synchronized (ITEM_CACHE) {
			ITEM_CACHE.clear();
		}
	}
}
