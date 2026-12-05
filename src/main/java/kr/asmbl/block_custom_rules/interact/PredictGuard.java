package kr.asmbl.block_custom_rules.interact;

import com.mojang.logging.LogUtils;
import java.util.function.Supplier;
import kr.asmbl.block_custom_rules.config.Rules;
import kr.asmbl.block_custom_rules.game.McWorldProbe;
import kr.asmbl.block_custom_rules.rules.InteractRules;
import kr.asmbl.block_custom_rules.rules.StateView;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.slf4j.Logger;

/**
 * 우클릭 미리 그리기 막기(M76) — 클라가 블록 사용(`useItemOn` · `useWithoutItem`)을 먼저 돌리는 동안 깃발을 세운다.
 * 깃발이 서 있으면 클라 월드의 블록 바꾸기 · 소리 · 파티클 · 레벨 이벤트를 버린다(믹스인이 {@link #swallow} 를 묻는다).
 * 돌려주는 결과는 바닐라 그대로라 서버로 가는 패킷 · 팔 휘두르기 · 뒤따르는 아이템 사용이 바뀌지 않는다.
 */
public final class PredictGuard {
	private static final Logger LOG = LogUtils.getLogger();

	/** 버린 것의 갈래 — 로그 한 줄의 수. */
	public enum Kind {
		BLOCK, SOUND, PARTICLE, EVENT
	}

	private static Thread owner;
	private static int depth;
	private static final int[] swallowed = new int[Kind.values().length];

	private PredictGuard() {
	}

	/** 블록 사용 한 번을 감싼다 — 규칙이 `predict: false` 면 그동안 깃발을 세운다. */
	public static InteractionResult around(Level level, BlockHitResult hit, Supplier<InteractionResult> call) {
		if (depth > 0 || !(level instanceof ClientLevel cl)) {
			return call.get();
		}
		InteractRules rules = Rules.snapshot().interact;
		if (rules.isEmpty()) {
			return call.get();
		}
		BlockPos pos = hit.getBlockPos();
		McWorldProbe probe = new McWorldProbe(cl);
		StateView state = probe.block(pos.getX(), pos.getY(), pos.getZ());
		InteractRules.Line won = state == null ? null : rules.decide(state, probe, pos.getX(), pos.getY(), pos.getZ());
		if (won == null || won.predict()) {
			return call.get();
		}
		owner = Thread.currentThread();
		depth++;
		java.util.Arrays.fill(swallowed, 0);
		try {
			return call.get();
		} finally {
			depth--;
			owner = null;
			if (swallowed[0] + swallowed[1] + swallowed[2] + swallowed[3] > 0) {
				LOG.info("[block_custom_rules] 우클릭 미리 그리기 막음 {} @ {} {} {} — 블록 {} · 소리 {} · 파티클 {} · 이벤트 {} ({} {})", state.block(), pos.getX(),
						pos.getY(), pos.getZ(), swallowed[0], swallowed[1], swallowed[2], swallowed[3], won.origin().describe(), won.path());
			}
		}
	}

	/** 지금 버릴 차례인가 — 깃발을 세운 스레드에서만 참 · 참이면 그 갈래 수를 센다. */
	public static boolean swallow(Kind kind) {
		if (depth == 0 || Thread.currentThread() != owner) {
			return false;
		}
		swallowed[kind.ordinal()]++;
		return true;
	}
}
