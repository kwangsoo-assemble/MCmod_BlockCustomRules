package kr.asmbl.block_custom_rules.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import kr.asmbl.block_custom_rules.render.BcrQuads;
import kr.asmbl.block_custom_rules.render.RuleModel;
import kr.asmbl.block_custom_rules.sway.SwayEngine;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 바닐라 청크 짓기 — 블록 하나를 그리는 동안 모델을 감싸({@link RuleModel}) 규칙 층(`render`)과 휘기 기울임을 사각면에 입힌다.
 * 26.4 는 층을 사각면 재질에서 읽고(`materialInfo().layer()`) 그리기에 포즈가 없어, 사각면 사본으로 바꿔 넘긴다.
 * 지형 메시에 남으므로 셰이더팩의 흔들림 · 그림자가 그 위에 더해진다.
 * Sodium 이 깔리면 이 자리를 안 거친다 — {@link SodiumBlockRendererMixin} 이 같은 일을 한다.
 */
@Mixin(SectionCompiler.class)
public abstract class SectionCompilerMixin {
	@WrapOperation(method = "compile", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/block/ModelBlockRenderer;tesselateBlock(Lnet/minecraft/client/renderer/block/BlockQuadOutput;FFFLnet/minecraft/client/renderer/block/BlockAndTintGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/client/renderer/block/dispatch/BlockStateModel;J)V"))
	private void bcr$rules(ModelBlockRenderer renderer, BlockQuadOutput out, float x, float y, float z, BlockAndTintGetter level, BlockPos pos, BlockState state, BlockStateModel model, long seed, Operation<Void> original) {
		original.call(renderer, out, x, y, z, level, pos, state, RuleModel.wrap(model, BcrQuads.mode(state), SwayEngine.shear(pos)), seed);
	}
}
