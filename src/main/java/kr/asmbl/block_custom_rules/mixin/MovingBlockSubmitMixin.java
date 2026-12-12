package kr.asmbl.block_custom_rules.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import kr.asmbl.block_custom_rules.config.Render;
import kr.asmbl.block_custom_rules.render.BcrQuads;
import net.minecraft.client.renderer.SubmitNodeCollection;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 움직이는 블록(피스톤 · 떨어지는 블록)을 낼 때 — 26.4 는 모델에 반투명 사각면이 하나라도 있으면(`hasMaterialFlag(1)`)
 * 블록 전체를 `forceTranslucent` 로 반투명 단계에 보낸다. 그러면 사각면 층을 규칙대로 바꿔도({@link MovingBlockMixin}) 반투명으로 그려진다.
 * 규칙이 있는 블록은 이 판정을 규칙 층으로 갈음한다.
 */
@Mixin(SubmitNodeCollection.class)
public abstract class MovingBlockSubmitMixin {
	@WrapOperation(method = "submitMovingBlock", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/block/dispatch/BlockStateModel;hasMaterialFlag(I)Z"))
	private boolean bcr$translucent(BlockStateModel model, int flag, Operation<Boolean> original,
			@Local(argsOnly = true) MovingBlockRenderState state) {
		Render mode = flag == 1 && state.blockState != null ? BcrQuads.mode(state.blockState) : null;
		return mode == null ? original.call(model, flag) : mode == Render.TRANSLUCENT;
	}
}
