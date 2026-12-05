package kr.asmbl.block_custom_rules.rules;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 우클릭 미리 그리기(M76) — 맨 위 `interact` 목록. 줄마다 블록 조건 `target` · 위치 조건 `location`(발소리 `mix.when` 과 같은 꼴) · 값 `predict`.
 * `predict: false` 면 클라가 블록을 우클릭할 때 먼저 그리는 변화(블록 바꾸기 · 소리 · 파티클)를 버린다 — 클릭은 서버로 그대로 간다.
 * 목록 칸이다: 아래 층부터 · 파일 이름 순 · 파일 안은 차례대로 — 맞은 줄 가운데 나중 줄이 이긴다. 마인크래프트 클래스를 모른다.
 */
public final class InteractRules {
	/** 줄 하나 — env 가 null 이면 자리를 안 따진다. */
	public record Line(Cond<StateView> target, EnvCond env, boolean predict, Origin origin, String path) {
	}

	public static final InteractRules EMPTY = new InteractRules(List.of(), null);
	private static final Set<String> KEYS = Set.of("target", "location", "predict");

	private final List<Line> lines;
	private final TagView tags;

	private InteractRules(List<Line> lines, TagView tags) {
		this.lines = List.copyOf(lines);
		this.tags = tags;
	}

	public boolean isEmpty() {
		return this.lines.isEmpty();
	}

	public List<Line> lines() {
		return this.lines;
	}

	/**
	 * 그 블록을 그 자리에서 우클릭할 때 이긴 줄 — 없으면 null(바닐라대로).
	 *
	 * @param world 위치 조건을 볼 창 · null 이면 위치 조건 줄은 안 맞는다
	 */
	public Line decide(StateView state, WorldProbe world, int x, int y, int z) {
		TagView t = this.tags == null ? (r, k) -> null : this.tags;
		Line won = null;
		for (Line l : this.lines) {
			if (!l.target.test(state, t)) {
				continue;
			}
			if (l.env != null && (world == null || !l.env.test(world, t, x, y, z))) {
				continue;
			}
			won = l;
		}
		return won;
	}

	// ── 읽기 ──

	/** 파일들(아래 층부터)의 `interact` 칸 — 조건의 태그는 맨 위 층 창으로 본다. 틀린 줄만 버린다. */
	public static InteractRules read(List<RuleFile> files, Catalog cat, Problems p, TagView tags, List<TagRef> refs) {
		List<Line> out = new ArrayList<>();
		for (RuleFile f : files) {
			if (f.interact == null) {
				continue;
			}
			CondParser cp = new CondParser(f.origin, cat, p, refs);
			JsonArray a = f.interact;
			for (int i = 0; i < a.size(); i++) {
				Line l = line(f.origin, a.get(i), Problems.index("interact", i), cp, cat, p, refs);
				if (l != null) {
					out.add(l);
				}
			}
		}
		return out.isEmpty() ? new InteractRules(List.of(), tags) : new InteractRules(out, tags);
	}

	private static Line line(Origin o, JsonElement e, String path, CondParser cp, Catalog cat, Problems p, List<TagRef> refs) {
		if (!e.isJsonObject()) {
			p.error(o, path, "bcr.problem.not_object");
			return null;
		}
		JsonObject l = e.getAsJsonObject();
		for (Map.Entry<String, JsonElement> f : l.entrySet()) {
			if (!KEYS.contains(f.getKey())) {
				p.warn(o, Problems.child(path, f.getKey()), "bcr.problem.unknown_key", f.getKey());
			}
		}
		if (!l.has("target")) {
			p.error(o, path, "bcr.problem.missing_target");
			return null;
		}
		Cond<StateView> target = cp.block(l.get("target"), Problems.child(path, "target"));
		JsonElement pr = l.get("predict");
		if (pr == null) {
			p.warn(o, path, "bcr.problem.no_fields");
			return null;
		}
		if (!(pr.isJsonPrimitive() && pr.getAsJsonPrimitive().isBoolean())) {
			p.error(o, Problems.child(path, "predict"), "bcr.problem.bad_value.predict", pr.toString());
			return null;
		}
		EnvCond env = EnvCond.parse(l.get("location"), null, null, path, o, cat, p, refs);
		if (target == null || env == EnvCond.INVALID) {
			return null;
		}
		return new Line(target, env, pr.getAsBoolean(), o, path);
	}
}
