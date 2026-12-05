package kr.asmbl.block_custom_rules.mixin;

import kr.asmbl.block_custom_rules.interact.PredictGuard;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 우클릭 미리 그리기(M76) — {@link PredictGuard} 깃발이 서 있는 동안 클라 월드의 블록 바꾸기 · 파티클 · 레벨 이벤트를 버린다.
 * 소리는 {@link ClientLevelSoundMixin} 의 한 자리에서 버린다.
 */
@Mixin(ClientLevel.class)
public abstract class ClientLevelPredictMixin {
	@Inject(method = "setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At("HEAD"), cancellable = true, require = 1)
	private void bcr$noBlock(BlockPos pos, BlockState state, int flags, int recursion, CallbackInfoReturnable<Boolean> cir) {
		if (PredictGuard.swallow(PredictGuard.Kind.BLOCK)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "levelEvent(Lnet/minecraft/world/entity/Entity;ILnet/minecraft/core/BlockPos;I)V", at = @At("HEAD"), cancellable = true, require = 1)
	private void bcr$noEvent(Entity source, int type, BlockPos pos, int data, CallbackInfo ci) {
		if (PredictGuard.swallow(PredictGuard.Kind.EVENT)) {
			ci.cancel();
		}
	}

	@Inject(method = {
			"addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V",
			"addParticle(Lnet/minecraft/core/particles/ParticleOptions;ZZDDDDDD)V",
			"addAlwaysVisibleParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V",
			"addAlwaysVisibleParticle(Lnet/minecraft/core/particles/ParticleOptions;ZDDDDDD)V" }, at = @At("HEAD"), cancellable = true, require = 4)
	private void bcr$noParticle(CallbackInfo ci) {
		if (PredictGuard.swallow(PredictGuard.Kind.PARTICLE)) {
			ci.cancel();
		}
	}
}
