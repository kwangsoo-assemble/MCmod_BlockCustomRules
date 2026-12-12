package kr.asmbl.block_custom_rules.render;

import java.util.ArrayList;
import java.util.List;
import kr.asmbl.block_custom_rules.config.Render;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;

/**
 * 블록 하나를 그리는 동안만 쓰는 모델 감싸개 — 조각(part)의 사각면을 규칙 층 · 휘기 기울임을 입힌 사본으로 내준다.
 * 출력이 아니라 모델을 감싸는 까닭: Fabric 렌더러 API(움직이는 블록 · Sodium 없는 지형의 Indigo)가 `tesselateBlock` 호출을
 * 자기 그리기로 바꿔 출력을 안 쓰고, 사각면 재질의 층(`chunkLayer`)으로 버퍼를 고른다. 모델은 바닐라 · Fabric 둘 다 `collectParts` 로 읽는다.
 */
public final class RuleModel implements BlockStateModel {
	private final BlockStateModel inner;
	private final Render mode; // null = 층 그대로
	private final float[] shear; // null = 안 기울임

	private RuleModel(BlockStateModel inner, Render mode, float[] shear) {
		this.inner = inner;
		this.mode = mode;
		this.shear = shear;
	}

	/** 바꿀 것이 없으면 받은 모델을 그대로 돌려준다(규칙 없는 블록은 사본을 만들지 않는다). */
	public static BlockStateModel wrap(BlockStateModel model, Render mode, float[] shear) {
		return mode == null && shear == null ? model : new RuleModel(model, mode, shear);
	}

	@Override
	public void collectParts(RandomSource random, List<BlockStateModelPart> parts) {
		int start = parts.size();
		this.inner.collectParts(random, parts);
		for (int i = start; i < parts.size(); i++) {
			parts.set(i, new Part(parts.get(i), this.mode, this.shear));
		}
	}

	@Override
	public Material.Baked particleMaterial() {
		return this.inner.particleMaterial();
	}

	@Override
	public int materialFlags() {
		return this.inner.materialFlags();
	}

	private record Part(BlockStateModelPart inner, Render mode, float[] shear) implements BlockStateModelPart {
		@Override
		public List<BakedQuad> getQuads(Direction side) {
			List<BakedQuad> src = this.inner.getQuads(side);
			if (src.isEmpty()) {
				return src;
			}
			List<BakedQuad> out = new ArrayList<>(src.size());
			for (BakedQuad q : src) {
				if (this.mode != null) {
					q = BcrQuads.withMode(q, this.mode);
				}
				if (this.shear != null) {
					q = BcrQuads.sheared(q, this.shear);
				}
				out.add(q);
			}
			return out;
		}

		@Override
		public boolean useAmbientOcclusion() {
			return this.inner.useAmbientOcclusion();
		}

		@Override
		public Material.Baked particleMaterial() {
			return this.inner.particleMaterial();
		}

		@Override
		public int materialFlags() {
			return this.inner.materialFlags();
		}
	}
}
