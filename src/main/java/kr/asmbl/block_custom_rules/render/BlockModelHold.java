package kr.asmbl.block_custom_rules.render;

import kr.asmbl.block_custom_rules.config.Render;

/** 엔티티로 그리는 블록 — `BlockModelResolver.update` 동안 그 블록의 규칙 층(믹스인끼리는 서로를 부를 수 없어 보통 클래스에 둔다). */
public final class BlockModelHold {
	public static final ThreadLocal<Render> MODE = new ThreadLocal<>();

	private BlockModelHold() {
	}
}
