package com.seamless.security.guardrail.api.prohibited;

import java.util.Collection;

/**
 * 违规库运行时视图
 *
 * @author William Qin
 **/
public interface ProhibitedLibrary {

	/**
	 * 违规库名称
	 * @return 违规库名称
	 */
	String name();

	/**
	 * 来源类型
	 * @return 来源类型
	 */
	ProhibitedSource source();

	/**
	 * 查询违规条目
	 * @param key 条目键
	 * @return 违规条目
	 */
	ProhibitedEntry get(String key);

	/**
	 * 全量条目
	 * @return 全量条目
	 */
	Collection<ProhibitedEntry> entries();

	/**
	 * 按条件查询违规条目
	 * @param query 条件
	 * @return 违规条目
	 */
	Collection<ProhibitedEntry> query(ProhibitedQuery query);

	/**
	 * 条目数量
	 * @return 条目数量
	 */
	default int size() {
		return entries().size();
	}

}
