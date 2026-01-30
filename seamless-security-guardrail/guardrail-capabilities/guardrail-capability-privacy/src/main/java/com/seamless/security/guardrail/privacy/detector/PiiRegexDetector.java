package com.seamless.security.guardrail.privacy.detector;

import java.util.List;

import com.seamless.security.guardrail.api.prohibited.ProhibitedEntry;
import com.seamless.security.guardrail.api.prohibited.ProhibitedLibrary;
import com.seamless.security.guardrail.core.util.CollectionUtils;
import com.seamless.security.guardrail.privacy.pii.PIIType;
import com.seamless.security.guardrail.text.detector.RegexDetector;

/**
 * PII正则表达式检测器
 *
 * @author William Qin
 **/
public class PiiRegexDetector extends RegexDetector {

	/**
	 * 启用PII类型列表
	 */
	private List<String> enabledTypes = List.of();

	public PiiRegexDetector(String id, ProhibitedLibrary library, boolean ignoreCase, int chunkSize, int overlapSize) {
		super(id, library, ignoreCase, chunkSize, overlapSize);
	}

	public PiiRegexDetector(String id, boolean ignoreCase, int chunkSize, int overlapSize, List<String> enabledTypes) {
		this(id, PIIType.getProhibitedLibrary(), ignoreCase, chunkSize, overlapSize);
		this.enabledTypes = enabledTypes;
		if (library != null) {
			compileRules(library);
		}
	}

	@Override
	protected boolean enabledEntry(ProhibitedEntry entry) {
		return CollectionUtils.isNotEmpty(enabledTypes)
				&& enabledTypes.stream().anyMatch(type -> type.equalsIgnoreCase(entry.id()));
	}

}
