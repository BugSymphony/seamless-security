package com.seamless.security.guardrail.api.prohibited;

/**
 * 违规数据源
 *
 * @author William Qin
 **/
public enum ProhibitedSource {

	/**
	 * 内置数据源，比如通过配置文件定义的违规条目
	 */
	BUILTIN,

	/**
	 * 本地文件数据源
	 */
	LOCAL_FILE,

	/**
	 * 数据库数据源
	 */
	DATABASE,

	/**
	 * 远程数据源
	 */
	REMOTE

}
