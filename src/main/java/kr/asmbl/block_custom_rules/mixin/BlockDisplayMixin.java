package kr.asmbl.block_custom_rules.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import kr.asmbl.block_custom_rules.config.Render;
import kr.asmbl.block_custom_rules.render.BcrQuads;
import kr.asmbl.block_custom_rules.render.BlockModelHold;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;

/**
 * 블록 디스플레이 · 액자 같은 «엔티티로 그리는 블록» — 26.4 는 모델 하나를 그리기 종류 하나(반투명 / 잘라내기 시트)로 그린다.
 * 블록 상태를 아는 `BlockModelResolver.update` 동안만 규칙을 잡아 두고, 모델이 시트를 고르는 `setupModel` 이 읽는다({@link BlockModelRenderStateMixin}).
 */
@Mixin(BlockModelResolver.class)
public abstract class BlockDisplayMixin {
	@WrapMethod(method = "update")
	private void bcr$hold(BlockModelRenderState renderState, BlockState state, BlockDisplayContext context, Operation<Void> original) {
		Render mode = BcrQuads.mode(state);
		Render prev = BlockModelHold.MODE.get();
		BlockModelHold.MODE.set(mode);
		try {
			original.call(renderState, state, context);
		} finally {
			BlockModelHold.MODE.set(prev);
		}
	}
}
