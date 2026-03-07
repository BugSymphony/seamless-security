package com.seamless.security.identity.core.authentication;

import com.seamless.security.identity.api.Identity;
import com.seamless.security.identity.core.credential.Credential;
import com.seamless.security.identity.core.exception.AuthenticationException;

/**
 * 身份认证器接口。
 *
 * <p>
 * IdentityAuthenticator 是认证体系的核心，用于根据指定的 Credential 对象完成身份认证， 并返回运行时 Identity。
 * </p>
 *
 * <p>
 * 设计目标：
 * </p>
 *
 * <ul>
 * <li>支持多种认证方式（密码、Token、API Key、OAuth 等）</li>
 * <li>支持 AI Agent 认证模型</li>
 * <li>支持插件式扩展</li>
 * <li>与认证中心解耦</li>
 * </ul>
 *
 * @author William Qin
 **/
public interface IdentityAuthenticator {

	/**
	 * 执行认证逻辑
	 * @param request 认证请求
	 * @return 认证成功后的 Identity
	 * @throws AuthenticationException 认证失败
	 */
	Identity authenticate(AuthenticationRequest<? extends Credential> request) throws AuthenticationException;

}
