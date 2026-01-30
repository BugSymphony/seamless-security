package com.seamless.security.guardrail.api.prohibited;

/**
 * 违规条目类型
 *
 * @author William Qin
 **/
public enum ProhibitedType {

	/**
	 * 基于词表的直接匹配
	 * <p>
	 * - 敏感词 - 黑名单词
	 * </p>
	 */
	LEXICAL,

	/**
	 * 基于短语或句子的模式匹配
	 * <p>
	 * - 固定句 - Prompt 模板
	 * </p>
	 */
	PHRASE,

	/**
	 * 基于正则表达式的匹配
	 */
	REGEX,

	/**
	 * 基于上下文或语法结构
	 */
	STRUCTURAL

}
