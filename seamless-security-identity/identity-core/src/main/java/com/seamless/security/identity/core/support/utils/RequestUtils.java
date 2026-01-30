package com.seamless.security.identity.core.support.utils;

import java.io.IOException;
import java.nio.charset.Charset;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.util.StreamUtils;
import org.springframework.util.StringUtils;

import com.seamless.security.identity.core.support.exception.IllegalArgumentAuthenticationException;
import com.seamless.security.identity.core.support.exception.SecurityErrorCode;

/**
 * @author William Qin
 **/
public class RequestUtils {

	private static final Logger logger = LoggerFactory.getLogger(RequestUtils.class);

	/**
	 * 认证阶段获取请求体并转换为字符串
	 * @param request 请求
	 * @param checkEmpty 是否检查请求体是否为空
	 * @return 请求体
	 */
	public static String getRequestBody(HttpServletRequest request, boolean checkEmpty) {
		String body = null;
		try {
			body = StreamUtils.copyToString(request.getInputStream(), Charset.forName("UTF-8"));
		}
		catch (IOException e) {
			throw new InternalAuthenticationServiceException(e.getMessage(), e);
		}

		if (!StringUtils.hasText(body) && checkEmpty) {
			String message = SecurityErrorCode.REQUEST_USER_EMPTY.getMessage();
			if (logger.isDebugEnabled()) {
				logger.error(message);
			}
			throw new IllegalArgumentAuthenticationException(message);
		}
		return body;
	}

	public static <T> T getRequestBody(HttpServletRequest request, Class<T> clazz, boolean checkEmpty) {
		String body = getRequestBody(request, checkEmpty);
		return JsonUtils.toObject(body, clazz);
	}

}
