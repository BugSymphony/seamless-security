package com.seamless.security.guardrail.core.detector;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

import com.seamless.security.guardrail.api.detector.DetectorContext;
import com.seamless.security.guardrail.api.detector.DetectorResult;
import com.seamless.security.guardrail.api.detector.Hit;
import com.seamless.security.guardrail.api.prohibited.ProhibitedLibrary;
import com.seamless.security.guardrail.core.util.Assert;
import com.seamless.security.guardrail.core.util.CollectionUtils;
import com.seamless.security.guardrail.core.util.StringUtils;

/**
 * 违规条目检测器
 *
 * @author William Qin
 **/
public abstract class ProhibitedEntryDetector extends AbstractDetector {

	/**
	 * 违规条目库
	 */
	protected ProhibitedLibrary library;

	/**
	 * 忽略大小写
	 */
	protected boolean ignoreCase;

	public ProhibitedEntryDetector(String id, boolean ignoreCase) {
		super(id);
		this.ignoreCase = ignoreCase;
	}

	public ProhibitedEntryDetector(String id, ProhibitedLibrary library, boolean ignoreCase) {
		super(id);
		this.library = Objects.requireNonNull(library, "library cannot be null");
		Assert.state(library.size() > 0, "library cannot be empty");
		this.ignoreCase = ignoreCase;
	}

	@Override
	public DetectorResult detect(DetectorContext context) {

		// 判断是否可检测
		if (!isDetectable(context, library)) {
			return DetectorResult.missed(getId());
		}

		String originalText = Objects.toString(context.getPayload(), "");

		// 预处理文本
		String text = preProcess(originalText);

		// 预处理后文本为空，直接返回未命中
		if (!StringUtils.hasText(text)) {
			return DetectorResult.missed(getId());
		}

		context.mutatePayload(text);

		// 执行检测
		List<Hit> rawHits = doDetect(context);

		// 未命中
		if (CollectionUtils.isEmpty(rawHits)) {
			return DetectorResult.missed(getId());
		}

		List<Hit> hits = mergeHits(rawHits);

		return DetectorResult.of(getId(), hits, text.length());
	}

	@Override
	public void setProhibitedLibrary(ProhibitedLibrary library) {
		this.library = Objects.requireNonNull(library, "library cannot be null");
		Assert.state(library.size() > 0, "library cannot be empty");
	}

	/**
	 * 执行检测
	 * @param context 检测上下文
	 * @return 检测结果
	 */
	protected abstract List<Hit> doDetect(DetectorContext context);

	protected List<Hit> mergeHits(List<Hit> rawHits) {

		if (CollectionUtils.isEmpty(rawHits)) {
			return Collections.emptyList();
		}

		// 1. 按 start 升序，end 降序，confidence 降序
		List<Hit> sorted = new ArrayList<>(rawHits);
		sorted.sort((a, b) -> {
			int c = Integer.compare(a.start(), b.start());
			if (c != 0)
				return c;
			c = Integer.compare(b.end(), a.end());
			if (c != 0)
				return c;
			return Double.compare(b.confidence(), a.confidence());
		});

		List<Hit> result = new ArrayList<>();

		for (Hit current : sorted) {

			boolean covered = false;

			for (int i = 0; i < result.size(); i++) {
				Hit kept = result.get(i);

				if (isHighlyOverlapped(current, kept)) {

					// 代表性选择
					if (current.confidence() > kept.confidence() || covers(current, kept)) {
						result.set(i, current);
					}

					covered = true;
					break;
				}
			}

			if (!covered) {
				result.add(current);
			}
		}

		return result;
	}

	private boolean covers(Hit a, Hit b) {
		return a.start() <= b.start() && a.end() >= b.end();
	}

	private boolean isHighlyOverlapped(Hit a, Hit b) {
		int intersection = Math.min(a.end(), b.end()) - Math.max(a.start(), b.start());

		if (intersection <= 0) {
			return false;
		}

		int union = Math.max(a.end(), b.end()) - Math.min(a.start(), b.start());

		double iou = (double) intersection / union;

		final double IOU_THRESHOLD = 0.5;
		return iou >= IOU_THRESHOLD; // 可配置
	}

	/**
	 * 预处理文本
	 * @param originalText 原始文本
	 * @return 预处理后的文本
	 */
	protected String preProcess(String originalText) {
		if (StringUtils.isEmpty(originalText)) {
			return originalText;
		}

		return ignoreCase ? originalText.toLowerCase(Locale.ROOT) : originalText;
	}

	/**
	 * 判断是否可检测
	 * @param context 检测上下文
	 * @param library 违规条目库
	 * @return 是否可检测
	 */
	protected boolean isDetectable(DetectorContext context, ProhibitedLibrary library) {
		return context != null && !StringUtils.isEmpty(context.getPayload()) && library != null && library.size() > 0;
	}

}
