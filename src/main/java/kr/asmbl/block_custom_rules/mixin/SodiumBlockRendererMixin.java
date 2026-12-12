package kr.asmbl.block_custom_rules.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import kr.asmbl.block_custom_rules.config.Render;
import kr.asmbl.block_custom_rules.render.BcrQuads;
import kr.asmbl.block_custom_rules.sway.SwayEngine;
import net.caffeinemc.mods.sodium.client.render.model.MutableQuadViewImpl;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Sodium 청크 짓기 — 블록을 시작할 때 규칙 층 · 비틀기 값을 잡아 두고, 사각면마다(조명 · 버퍼 쓰기 전) 정점을 비틀고 층을 고른다.
 * 층은 `processQuad` 가 사각면 층을 읽는 호출을 감싸서 바꾼다 — Iris 가 같은 메서드 머리에서 셰이더팩 `layer.*` 로 사각면 층을 바꾸는데,
 * 읽는 호출은 그 뒤라 순서에 기대지 않고 이 모드 규칙이 이긴다(1.21.8 Plan D4 와 같은 결과).
 * BlockRenderer 는 청크 짓는 스레드마다 하나라 인스턴스 칸에 들어도 섞이지 않는다.
 * ⚠ Sodium 내부 구조에 기댄다(공개 API 아님 · 0.9.4+mc26.4 `BlockRenderer.renderModel` · `processQuad(MutableQuadViewImpl)`).
 * Sodium 판을 올리면 대상 이름 · 인자를 다시 본다. Sodium 이 없으면 @Pseudo 라 조용히 빠진다.
 */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer", remap = false)
public abstract class SodiumBlockRendererMixin {
	@Unique
	private float[] bcr$shear;
	@Unique
	private Render bcr$mode;

	@Inject(method = "renderModel", at = @At("HEAD"), remap = false)
	private void bcr$begin(BlockStateModel model, BlockState state, BlockPos pos, BlockPos origin, CallbackInfo ci) {
		this.bcr$shear = SwayEngine.shear(pos);
		this.bcr$mode = BcrQuads.mode(state);
	}

	@Inject(method = "processQuad", at = @At("HEAD"), remap = false)
	private void bcr$tilt(MutableQuadViewImpl quad, CallbackInfo ci) {
		float[] s = this.bcr$shear;
		if (s == null) {
			return;
		}
		for (int i = 0; i < 4; i++) {
			float x = quad.posByIndex(i, 0);
			float y = quad.posByIndex(i, 1);
			float z = quad.posByIndex(i, 2);
			float h = y + s[2]; // 기둥 위 칸은 아래 칸 바닥에서 잰 높이
			quad.setPos(i, x + s[0] * h, y, z + s[1] * h);
		}
	}

	@WrapOperation(method = "processQuad", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/sodium/client/render/model/MutableQuadViewImpl;getRenderType()Lnet/minecraft/client/renderer/chunk/ChunkSectionLayer;"), remap = false)
	private ChunkSectionLayer bcr$layer(MutableQuadViewImpl quad, Operation<ChunkSectionLayer> original) {
		Render mode = this.bcr$mode;
		return mode == null ? original.call(quad) : BcrQuads.layer(mode);
	}
}
