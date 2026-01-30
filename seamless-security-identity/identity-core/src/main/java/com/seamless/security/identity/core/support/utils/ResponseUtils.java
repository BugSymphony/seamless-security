package com.seamless.security.identity.core.support.utils;

import java.io.IOException;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;

/**
 * HTTP响应JSON工具类
 * <p>
 * 用于统一处理向客户端返回JSON格式数据的响应
 * </p>
 *
 * @author William Qin
 **/
public class ResponseUtils {

	/**
	 * 以JSON格式成功响应数据（默认状态码200）
	 * @param response HttpServletResponse对象
	 * @param data 要返回的数据对象
	 */
	public static void writeJsonResponse(HttpServletResponse response, Object data) throws IOException {
		writeJsonResponse(response, data, HttpServletResponse.SC_OK);
	}

	/**
	 * 响应JSON数据
	 * @param response 响应
	 * @param data 数据
	 * @param statusCode 状态码
	 * @throws IOException IO异常
	 */
	public static void writeJsonResponse(HttpServletResponse response, Object data, int statusCode) throws IOException {
		response.setStatus(statusCode);
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setCharacterEncoding("UTF-8");
		String jsonString = JsonUtils.toJson(data);
		response.getWriter().write(jsonString);
		response.getWriter().flush();
	}

}
