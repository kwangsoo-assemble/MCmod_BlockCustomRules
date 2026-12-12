package kr.asmbl.block_custom_rules.mixin;

import kr.asmbl.block_custom_rules.config.Render;
import kr.asmbl.block_custom_rules.render.BlockModelHold;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 엔티티로 그리는 블록의 시트 고르기 — 둘째 인자가 «반투명 시트» 다. 규칙이 있으면 규칙대로(26.4 엔 solid 시트가 없어 solid 는 잘라내기).
 * Fabric 렌더러 API 가 있으면 `BlockStateModelWrapper.update` 가 바닐라 `setupModel` 대신 Fabric 이 더한 `setupMesh` 를 부른다(같은 꼴 · 같은 뜻).
 * 그래서 둘 다 건다 — `setupMesh` 는 Fabric 믹스인이 넣은 메서드라 그 뒤에 걸리도록 priority 를 높인다. Fabric API 가 없으면 `setupMesh` 만 조용히 빠진다.
 */
@Mixin(value = BlockModelRenderState.class, priority = 1500)
public abstract class BlockModelRenderStateMixin {
	@ModifyVariable(method = { "setupModel", "setupMesh" }, at = @At("HEAD"), argsOnly = true)
	private boolean bcr$sheet(boolean translucent) {
		Render mode = BlockModelHold.MODE.get();
		return mode == null ? translucent : mode == Render.TRANSLUCENT;
	}
}
