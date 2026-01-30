package com.seamless.security.identity.core.support.enums;

/**
 * 条件操作符枚举
 *
 * @author William Qin
 **/
public enum CriteriaOperator {

	EQ("等于"), NOT_EQ("不等于"), LIKE("模糊匹配"), NOT_LIKE("不等于模糊匹配"), GT("大于"), LT("小于"), GE("大于等于"), LE("小于等于"), IN("包含"),
	NOT_IN("不包含"), BETWEEN("区间"), NULL("为空"), NOT_NULL("不为空"), MATCH("正则匹配"), EQ_IGNORE_CASE("忽略大小写"),
	CONTAINS_IGNORE_CASE("模糊包含（忽略大小写）"), STARTS_WITH_IGNORE_CASE("前缀匹配"), ENDS_WITH_IGNORE_CASE("后缀匹配");

	private String desc;

	CriteriaOperator(String desc) {
		this.desc = desc;
	}

}
