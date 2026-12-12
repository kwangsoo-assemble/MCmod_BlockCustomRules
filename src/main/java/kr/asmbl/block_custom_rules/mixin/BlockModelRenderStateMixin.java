package kr.asmbl.block_custom_rules.mixin;

import kr.asmbl.block_custom_rules.config.Render;
import kr.asmbl.block_custom_rules.render.BlockModelHold;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** 엔티티로 그리는 블록의 시트 고르기 — 둘째 인자가 «반투명 시트» 다. 규칙이 있으면 규칙대로(26.4 엔 solid 시트가 없어 solid 는 잘라내기). */
@Mixin(BlockModelRenderState.class)
public abstract class BlockModelRenderStateMixin {
	@ModifyVariable(method = "setupModel", at = @At("HEAD"), argsOnly = true)
	private boolean bcr$sheet(boolean translucent) {
		Render mode = BlockModelHold.MODE.get();
		return mode == null ? translucent : mode == Render.TRANSLUCENT;
	}
}
