package com.seamless.security.audit.util;

/**
 * 字符串工具类
 *
 * @author William Qin
 **/
public class StringUtil {

	/**
	 * 驼峰转下划线
	 * @param str 驼峰标准字符
	 * @return 下划线字符
	 */
	public static String camelToUnderline(String str) {
		if (isBlank(str)) {
			return str;
		}

		if (str.length() > 1) {
			str = str.substring(0, 1) + str.substring(1).replaceAll("([A-Z])", "_$1");
		}

		return str.toLowerCase();
	}

	/**
	 * 判断字符串是否为空
	 * @param str 字符串
	 * @return 是否为空
	 */
	public static boolean isBlank(String str) {
		return str == null || str.trim().length() == 0;
	}

}
