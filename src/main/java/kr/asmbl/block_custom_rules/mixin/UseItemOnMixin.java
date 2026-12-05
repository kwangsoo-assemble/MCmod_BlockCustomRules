package kr.asmbl.block_custom_rules.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import kr.asmbl.block_custom_rules.interact.PredictGuard;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 우클릭 미리 그리기(M76) — 클라가 서버에 클릭을 보내기 전에 돌리는 블록 사용 두 호출을 감싼다.
 * 결과는 손대지 않는다 — 막는 것은 그동안의 클라 월드 변화뿐이다({@link PredictGuard}).
 */
@Mixin(MultiPlayerGameMode.class)
public abstract class UseItemOnMixin {
	@WrapOperation(method = "performUseItemOn", require = 1, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/state/BlockState;useItemOn(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;"))
	private InteractionResult bcr$useItemOn(BlockState state, ItemStack stack, Level level, Player player, InteractionHand hand, BlockHitResult hit,
			Operation<InteractionResult> original) {
		return PredictGuard.around(level, hit, () -> original.call(state, stack, level, player, hand, hit));
	}

	@WrapOperation(method = "performUseItemOn", require = 1, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/block/state/BlockState;useWithoutItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;"))
	private InteractionResult bcr$useWithoutItem(BlockState state, Level level, Player player, BlockHitResult hit, Operation<InteractionResult> original) {
		return PredictGuard.around(level, hit, () -> original.call(state, level, player, hit));
	}
}
