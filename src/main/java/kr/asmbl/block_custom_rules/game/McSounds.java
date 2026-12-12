package kr.asmbl.block_custom_rules.game;

import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 블록 소리 묶음 창 — 26.4 는 1.21.8 `SoundType` 이 데이터 레지스트리 `BlockSoundSet` 으로 바뀌었다.
 * 묶음 이름은 블록 상태가 들고(`getSounds()`) · 실제 소리는 월드 레지스트리에서 찾는다(`getSounds(LevelReader)` — 없으면 `EMPTY`).
 * 다섯 소리는 저마다 비어 있을 수 있다(1.21.8 은 늘 소리가 있었다 · 빈 것은 `intentionally_empty`).
 */
public final class McSounds {
	private McSounds() {
	}

	/** 소리 묶음이 없나 — 1.21.8 `SoundType.EMPTY`(물 · 용암 · 거품 기둥 · 26.4 `noSound`)와 같은 블록. 레지스트리가 없어도 된다. */
	public static boolean silent(BlockState s) {
		return s.getSounds().isEmpty();
	}

	/** 묶음을 가르는 이름 — 같은 묶음을 쓰는 블록끼리 같다(1.21.8 의 «같은 `SoundType` 객체» 자리) · 없으면 null. */
	public static String setId(BlockState s) {
		return s.getSounds().map(k -> k.identifier().toString()).orElse(null);
	}

	/** 실제 소리 묶음 · 레지스트리에 없으면 `EMPTY`(다섯 소리 다 빔 · 음량 · 높낮이 1). */
	public static BlockSoundSet of(LevelReader level, BlockState s) {
		return level == null ? BlockSoundSet.EMPTY : s.getSounds(level);
	}

	/** 비었으면 null. */
	public static SoundEvent event(Optional<Holder<SoundEvent>> h) {
		return h.map(Holder::value).orElse(null);
	}

	/** 소리 이름 · 비었으면 null. */
	public static String id(Optional<Holder<SoundEvent>> h) {
		SoundEvent e = event(h);
		return e == null ? null : e.location().toString();
	}
}
