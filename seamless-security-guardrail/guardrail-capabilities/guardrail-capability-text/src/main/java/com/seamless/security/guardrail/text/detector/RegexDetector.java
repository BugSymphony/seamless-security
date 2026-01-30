package com.seamless.security.guardrail.text.detector;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.seamless.security.guardrail.api.detector.DetectorContext;
import com.seamless.security.guardrail.api.detector.Hit;
import com.seamless.security.guardrail.api.prohibited.ProhibitedEntry;
import com.seamless.security.guardrail.api.prohibited.ProhibitedLibrary;
import com.seamless.security.guardrail.core.detector.ProhibitedEntryDetector;

/**
 * 正则表达式检测器
 *
 * @author William Qin
 **/
public class RegexDetector extends ProhibitedEntryDetector {

	/**
	 * 单段最大扫描长度（防止超长文本 regex 退化）
	 */
	private static final int DEFAULT_CHUNK_SIZE = 8_192;

	/**
	 * 防止命中被截断的回退长度
	 */
	private static final int OVERLAP_SIZE = 32;

	/**
	 * 预编译的正则规则
	 */
	private volatile List<CompiledRule> compiledRules = Collections.emptyList();

	/**
	 * 单段扫描窗口大小
	 */
	private final int chunkSize;

	/**
	 * 单段扫描窗口重叠大小 -> 回退距离
	 */
	private final int overlapSize;

	public RegexDetector(String id, ProhibitedLibrary library, boolean ignoreCase) {
		this(id, library, ignoreCase, DEFAULT_CHUNK_SIZE, OVERLAP_SIZE);
	}

	public RegexDetector(String id, ProhibitedLibrary library, boolean ignoreCase, int chunkSize, int overlapSize) {
		super(id, library, ignoreCase);
		this.chunkSize = Math.max(1_024, chunkSize);
		this.overlapSize = Math.max(1, overlapSize);

		if (library != null) {
			compileRules(library);
		}
	}

	@Override
	public void setProhibitedLibrary(ProhibitedLibrary library) {
		super.setProhibitedLibrary(library);
		compileRules(library);
	}

	/**
	 * 编译正则规则
	 */
	protected void compileRules(ProhibitedLibrary library) {

		int flags = Pattern.MULTILINE;
		if (ignoreCase) {
			flags |= Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE;
		}

		List<CompiledRule> rules = new ArrayList<>(library.size());
		for (ProhibitedEntry entry : library.entries()) {
			// 启用条目判断
			if (enabledEntry(entry)) {
				Pattern pattern = Pattern.compile(entry.content(), flags);
				rules.add(new CompiledRule(entry, pattern));
			}
		}

		this.compiledRules = Collections.unmodifiableList(rules);
	}

	@Override
	protected List<Hit> doDetect(DetectorContext context) {

		String text = Objects.toString(context.getPayload(), "");
		if (compiledRules.isEmpty() || text.isEmpty()) {
			return Collections.emptyList();
		}

		// 短文本：直接正则扫描
		if (text.length() <= chunkSize) {
			return detectInChunk(text, 0);
		}

		// 长文本：分段扫描
		return detectByChunking(text);
	}

	/**
	 * 长文本分段扫描
	 * <p>
	 * 滑动窗口扫描，防止命中被截断 不同于 {@link StandardSimilarityDetector}，这儿是长文本扫描窗口，而不是分词窗口
	 * </p>
	 * @param text 待检测文本
	 * @return 命中结果
	 */
	private List<Hit> detectByChunking(String text) {

		List<Hit> hits = new ArrayList<>();

		int length = text.length();
		int offset = 0;

		while (offset < length) {

			int end = Math.min(offset + chunkSize, length);
			String chunk = text.substring(offset, end);

			List<Hit> chunkHits = detectInChunk(chunk, offset);
			hits.addAll(chunkHits);

			// 防止命中被截断：向前回退一小段
			offset = end - overlapSize;
			if (offset < 0) {
				offset = end;
			}
		}

		return hits;
	}

	/**
	 * 单段扫描
	 * @param text 文本
	 * @param baseOffset 文本起始偏移
	 * @return 命中结果
	 */
	private List<Hit> detectInChunk(String text, int baseOffset) {

		List<Hit> hits = new ArrayList<>();

		for (CompiledRule rule : compiledRules) {

			Matcher matcher = rule.pattern.matcher(text);

			while (matcher.find()) {

				int start = baseOffset + matcher.start();
				int end = baseOffset + matcher.end();

				Hit hit = Hit.of(matcher.group(), Hit.Location.of(start, end), rule.entry);
				hits.add(hit);
			}
		}

		return hits;
	}

	/**
	 * 启用条目判断
	 * @param entry 违规条目
	 * @return 是否启用
	 */
	protected boolean enabledEntry(ProhibitedEntry entry) {
		return true;
	}

	/**
	 * 内部编译规则
	 */
	private record CompiledRule(ProhibitedEntry entry, Pattern pattern) {

	}

}