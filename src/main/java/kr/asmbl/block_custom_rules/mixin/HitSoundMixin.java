package kr.asmbl.block_custom_rules.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import kr.asmbl.block_custom_rules.sound.SoundHub;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 내가 블록을 때리는 소리(D17) — 이 소리만 `ClientLevel.playSound` 를 안 거치고 소리 관리자로 바로 가서 여기서 갈아끼운다.
 * 26.4 는 이 소리가 `MultiPlayerGameMode.continueDestroyBlock` 에서 `ClientLevel.playBreakingSound` 의 람다(`hitSound().ifPresent`)로 옮겨졌다.
 * 난독화가 없어 람다 이름이 판 사이에 고정이지만, 이름이 바뀌면 이 믹스인만 조용히 빠진다(defaultRequire 0) — 판을 올릴 때 확인한다.
 */
@Mixin(ClientLevel.class)
public abstract class HitSoundMixin {
	@WrapOperation(method = "lambda$playBreakingSound$0", at = @At(value = "NEW",
			target = "(Lnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FFLnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/client/resources/sounds/SimpleSoundInstance;"))
	private SimpleSoundInstance bcr$hit(Holder<SoundEvent> sound, SoundSource source, float volume, float pitch, RandomSource random, BlockPos pos,
			Operation<SimpleSoundInstance> original) {
		Minecraft mc = Minecraft.getInstance();
		SoundHub.Replacement r = mc.level == null ? null : SoundHub.onHeld(mc.level.getBlockState(pos), sound.value(), source, volume, pitch,
				pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5);
		if (r == null) {
			return original.call(sound, source, volume, pitch, random, pos);
		}
		if (r == SoundHub.CANCEL) {
			// 겹 소리로 이미 틀었다 — 원래 자리는 무음으로
			return original.call(sound, source, 0.0F, pitch, random, pos);
		}
		return original.call(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(r.event()), source, r.volume(), r.pitch(), random, pos);
	}
}
