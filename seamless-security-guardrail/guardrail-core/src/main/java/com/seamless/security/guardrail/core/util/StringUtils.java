package com.seamless.security.guardrail.core.util;

import java.util.Collection;

/**
 * @author William.Q
 **/
public class StringUtils {

	private static final String[] EMPTY_STRING_ARRAY = {};

	public static final String separator = String.valueOf((char) 29);

	public static boolean hasText(String str) {
		return (str != null && !str.isEmpty() && containsText(str));
	}

	private static boolean containsText(CharSequence str) {
		int strLen = str.length();
		for (int i = 0; i < strLen; i++) {
			if (!Character.isWhitespace(str.charAt(i))) {
				return true;
			}
		}
		return false;
	}

	public static boolean hasLength(CharSequence str) {
		return (str != null && str.length() > 0);
	}

	/**
	 * Check that the given {@code String} is neither {@code null} nor of length 0.
	 * <p>
	 * Note: this method returns {@code true} for a {@code String} that purely consists of
	 * whitespace.
	 * @param str the {@code String} to check (may be {@code null})
	 * @return {@code true} if the {@code String} is not {@code null} and has length
	 * @see #hasLength(CharSequence)
	 * @see #hasText(String)
	 */
	public static boolean hasLength(String str) {
		return (str != null && !str.isEmpty());
	}

	public static String capitalize(String str) {
		return changeFirstCharacterCase(str, true);
	}

	/**
	 * Uncapitalize a {@code String}, changing the first letter to lower case as per
	 * {@link Character#toLowerCase(char)}. No other letters are changed.
	 * @param str the {@code String} to uncapitalize
	 * @return the uncapitalized {@code String}
	 */
	public static String uncapitalize(String str) {
		return changeFirstCharacterCase(str, false);
	}

	private static String changeFirstCharacterCase(String str, boolean capitalize) {
		if (!hasLength(str)) {
			return str;
		}

		char baseChar = str.charAt(0);
		char updatedChar;
		if (capitalize) {
			updatedChar = Character.toUpperCase(baseChar);
		}
		else {
			updatedChar = Character.toLowerCase(baseChar);
		}
		if (baseChar == updatedChar) {
			return str;
		}

		char[] chars = str.toCharArray();
		chars[0] = updatedChar;
		return new String(chars);
	}

	public static String[] toStringArray(Collection<String> collection) {
		return (!CollectionUtils.isEmpty(collection) ? collection.toArray(EMPTY_STRING_ARRAY) : EMPTY_STRING_ARRAY);
	}

	/**
	 * 判断字符串是否非空
	 * @param str
	 * @return
	 */
	public static boolean isNotEmpty(String str) {
		return !isEmpty(str);
	}

	public static boolean isEmpty(CharSequence cs) {
		return cs == null || cs.length() == 0;
	}

	/**
	 * 星号等通配符匹配
	 * @param pattern
	 * @param text
	 * @return
	 */
	public static boolean wildCardMatch(String pattern, String text) {
		if (pattern == null || text == null) {
			return false;
		}

		int m = pattern.length();
		int n = text.length();

		boolean[][] dp = new boolean[m + 1][n + 1];
		dp[0][0] = true;

		for (int i = 1; i <= m; i++) {
			if (pattern.charAt(i - 1) == '*') {
				dp[i][0] = dp[i - 1][0];
			}
		}

		for (int i = 1; i <= m; i++) {
			for (int j = 1; j <= n; j++) {
				if (pattern.charAt(i - 1) == '*') {
					dp[i][j] = dp[i - 1][j] || dp[i][j - 1];
				}
				else if (pattern.charAt(i - 1) == '?' || pattern.charAt(i - 1) == text.charAt(j - 1)) {
					dp[i][j] = dp[i - 1][j - 1];
				}
			}
		}

		return dp[m][n];
	}

	public static void main(String[] args) {
		String pattern = "/a*/b";
		String text = "/aaab/b";
		System.out.println("匹配结果： " + wildCardMatch(pattern, text));
	}

}
