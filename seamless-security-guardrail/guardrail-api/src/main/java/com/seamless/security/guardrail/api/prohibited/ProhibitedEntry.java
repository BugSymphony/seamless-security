package com.seamless.security.guardrail.api.prohibited;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

import lombok.Builder;

import com.seamless.security.guardrail.api.model.Severity;

/**
 * 违规条目
 *
 * @author William Qin
 **/
@Builder
public record ProhibitedEntry(
		/**
		 * 违规ID
		 */
		String id,

		/**
		 * 违规类型
		 */
		ProhibitedType type,

		/**
		 * 严重级别
		 */
		Severity severity,

		/**
		 * 违规内容
		 */
		String content,

		/**
		 * 违规标签
		 */
		List<String> tags) implements Serializable {

	@Serial
	private static final long serialVersionUID = 3594124027111081868L;

	/**
	 * 创建一个 ProhibitedEntry 对象
	 * @param value 违规内容
	 * @return ProhibitedEntry 对象
	 */
	public static ProhibitedEntry of(String value) {
		return new ProhibitedEntry(null, null, null, value, null);
	}

	/**
	 * 创建一个 ProhibitedEntry 对象
	 * <p>
	 * col1 - 违规类型 col2 - 违规等级 col3 - 违规内容 col4 - 违规标签
	 * @param entry 违规条目数组
	 * @return ProhibitedEntry 对象
	 */
	public static ProhibitedEntry of(Object[] entry) {

		if (entry == null || entry.length == 0) {
			throw new IllegalArgumentException("Entry must not be empty!");
		}

		if (entry.length != 4) {
			throw new IllegalArgumentException("Entry must have 4 elements!");
		}

		if (!(entry[0] instanceof ProhibitedType)) {
			throw new IllegalArgumentException("Entry[0] must be of type ProhibitedType!");
		}

		if (!(entry[1] instanceof Severity)) {
			throw new IllegalArgumentException("Entry[1] must be of type Severity!");
		}

		if (!(entry[2] instanceof String)) {
			throw new IllegalArgumentException("Entry[2] must be of type String!");
		}

		if (!(entry[3] instanceof List)) {
			throw new IllegalArgumentException("Entry[3] must be of type List!");
		}

		return new ProhibitedEntry(null, (ProhibitedType) entry[0], (Severity) entry[1], (String) entry[2],
				(List<String>) entry[3]);
	}

	public static ProhibitedEntry of(String id, ProhibitedType type, Severity severity, String content,
			List<String> tags) {
		return new ProhibitedEntry(id, type, severity, content, tags);
	}
}
