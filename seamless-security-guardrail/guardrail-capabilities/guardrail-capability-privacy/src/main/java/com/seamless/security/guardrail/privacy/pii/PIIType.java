package com.seamless.security.guardrail.privacy.pii;

import java.util.LinkedList;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;

import com.seamless.security.guardrail.api.model.Severity;
import com.seamless.security.guardrail.api.prohibited.ProhibitedEntry;
import com.seamless.security.guardrail.api.prohibited.ProhibitedLibrary;
import com.seamless.security.guardrail.api.prohibited.ProhibitedSource;
import com.seamless.security.guardrail.api.prohibited.ProhibitedType;
import com.seamless.security.guardrail.core.util.StringUtils;
import com.seamless.security.guardrail.text.prohibited.DefaultProhibitedLibrary;

/**
 * 常见的PII类型及其对应的正则表达式
 *
 * @author William Qin
 */
@AllArgsConstructor
@Getter
public enum PIIType {

	// 直接标识符
	ID_CARD("身份证号", "\\b[1-9]\\d{5}(19|20)\\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\\d|3[01])\\d{3}[0-9Xx]\\b"),
	PASSPORT("护照号", "\\b[GgEeDdSsPp][0-9]{7,9}\\b"), PHONE("手机号", "\\b1[3-9]\\d{9}\\b"),
	TELEPHONE("固定电话", "\\b(0\\d{2,3}-)?[1-9]\\d{6,7}\\b"),
	EMAIL("邮箱地址", "\\b[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}\\b"), BANK_CARD("银行卡号", "\\b[1-9]\\d{9,20}\\b"),

	// 间接标识符
	CHINESE_NAME("中文姓名", "[\\u4e00-\\u9fa5]{2,4}"), ID_NUMBER("身份证号码", "\\b\\d{17}[0-9Xx]\\b|\\b\\d{15}\\b"),
	ADDRESS("地址信息", "[\\u4e00-\\u9fa5]{5,}(省|市|区|县|街道|路|号)"),
	BIRTHDAY("生日", "(19|20)\\d{2}[-/.年](0[1-9]|1[0-2])[-/.月](0[1-9]|[12]\\d|3[01])[日]?"),
	CAR_LICENSE("车牌号", "[京津沪渝冀豫云辽黑湘皖鲁新苏浙赣鄂桂甘晋蒙陕吉闽贵粤青藏川宁琼][A-Z][A-Z0-9]{5}"),

	// 其他敏感信息
	IP_ADDRESS("IP地址", "\\b(?:\\d{1,3}\\.){3}\\d{1,3}\\b"),
	SOCIAL_ACCOUNT("社交账号", "\\b(?:微信|QQ|微博|twitter|weibo)[:：]?\\s*[a-zA-Z0-9_\\-\\u4e00-\\u9fa5]{4,20}\\b");

	private final String description;

	private final String pattern;

	/**
	 * 获取特定PII类型的正则表达式
	 * @param name PII类型名称
	 * @return PII类型
	 */
	public static PIIType fromName(String name) {
		if (StringUtils.hasText(name)) {
			for (PIIType type : values()) {
				if (type.name().equalsIgnoreCase(name)) {
					return type;
				}
			}
		}
		return null;
	}

	/**
	 * 获取PII类型对应的ProhibitedLibrary
	 * @return PII类型对应的ProhibitedLibrary
	 */
	public static ProhibitedLibrary getProhibitedLibrary() {
		return DefaultProhibitedLibrary.of("PII", ProhibitedSource.BUILTIN, getAllProhibitedEntries());
	}

	/**
	 * 获取所有PII类型的ProhibitedEntry
	 * @return 所有PII类型的ProhibitedEntry
	 */
	public static List<ProhibitedEntry> getAllProhibitedEntries() {
		List<ProhibitedEntry> entries = new LinkedList<>();
		for (PIIType type : values()) {
			ProhibitedEntry entry = ProhibitedEntry.of(type.name(), ProhibitedType.REGEX, Severity.LOW,
					type.getPattern(), List.of(type.name()));
			entries.add(entry);
		}
		return entries;
	}

}