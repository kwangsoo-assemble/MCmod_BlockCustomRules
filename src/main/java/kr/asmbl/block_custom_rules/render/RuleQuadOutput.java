package kr.asmbl.block_custom_rules.render;

import com.mojang.blaze3d.vertex.QuadInstance;
import kr.asmbl.block_custom_rules.config.Render;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.resources.model.geometry.BakedQuad;

/**
 * 바닐라 블록 그리기(`ModelBlockRenderer.tesselateBlock`)의 출력 감싸개 — 블록 하나 동안만 쓴다.
 * 받는 쪽(청크 짓기 · 움직이는 블록)은 사각면 재질의 층으로 버퍼를 고르니, 층 · 기울임을 입힌 사본을 넘기면 된다.
 */
public final class RuleQuadOutput implements BlockQuadOutput {
	private final BlockQuadOutput out;
	private final Render mode; // null = 층 그대로
	private final float[] shear; // null = 안 기울임

	private RuleQuadOutput(BlockQuadOutput out, Render mode, float[] shear) {
		this.out = out;
		this.mode = mode;
		this.shear = shear;
	}

	/** 바꿀 것이 없으면 받은 출력을 그대로 돌려준다(규칙 없는 블록은 사본을 만들지 않는다). */
	public static BlockQuadOutput wrap(BlockQuadOutput out, Render mode, float[] shear) {
		return mode == null && shear == null ? out : new RuleQuadOutput(out, mode, shear);
	}

	@Override
	public void put(float x, float y, float z, BakedQuad quad, QuadInstance instance) {
		BakedQuad q = quad;
		if (this.mode != null) {
			q = BcrQuads.withMode(q, this.mode);
		}
		if (this.shear != null) {
			q = BcrQuads.sheared(q, this.shear);
		}
		this.out.put(x, y, z, q, instance);
	}
}
