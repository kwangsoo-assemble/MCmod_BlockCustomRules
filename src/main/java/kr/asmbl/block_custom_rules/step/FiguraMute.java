package kr.asmbl.block_custom_rules.step;

import java.lang.reflect.Field;
import java.util.Set;
import java.util.UUID;
import net.minecraft.world.entity.Entity;

/**
 * Figura 아바타가 끈 걸음 소리 — Figura(quadaFork 26.4 · 0.1.6.32 부터)의 `host:setStepSounds(false)` 는
 * `org.figuramc.figura.utils.HostBody.NO_STEP_SOUNDS`(아바타 주인 UUID 집합 · 보는 모든 클라에서 같다)에 든다.
 * 이 엔진이 바닐라 걸음을 대신 내므로 Figura 쪽 막기가 닿지 않는다 — 여기서 그 집합을 읽어 무음처럼 다룬다.
 * 컴파일 의존 없이 반사로 한 번만 찾는다. Figura 가 없거나 옛 판이면 늘 거짓이다.
 * Figura 패닉 키(`AvatarManager.panic`)가 켜지면 Figura 쪽처럼 무시한다.
 */
final class FiguraMute {
	private static boolean looked;
	private static Set<?> steps;
	private static Field panic;

	private FiguraMute() {
	}

	static boolean steps(Entity e) {
		if (!looked) {
			look();
		}
		Set<?> set = steps;
		if (set == null || set.isEmpty()) {
			return false;
		}
		try {
			if (panic != null && panic.getBoolean(null)) {
				return false;
			}
			UUID id = e.getUUID();
			return set.contains(id);
		} catch (ReflectiveOperationException | RuntimeException ex) {
			steps = null;
			return false;
		}
	}

	private static void look() {
		looked = true;
		ClassLoader cl = FiguraMute.class.getClassLoader();
		try {
			Field f = Class.forName("org.figuramc.figura.utils.HostBody", false, cl).getField("NO_STEP_SOUNDS");
			if (f.get(null) instanceof Set<?> s) {
				steps = s;
			}
		} catch (ReflectiveOperationException | LinkageError | RuntimeException ex) {
			steps = null;
			return;
		}
		try {
			panic = Class.forName("org.figuramc.figura.avatar.AvatarManager", false, cl).getField("panic");
		} catch (ReflectiveOperationException | LinkageError | RuntimeException ex) {
			panic = null;
		}
	}
}
