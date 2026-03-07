package com.seamless.security.identity.core.authentication;

import com.seamless.security.identity.core.credential.Credential;
import com.seamless.security.identity.core.exception.AuthenticationException;

/**
 * 认证中心客户端抽象。
 *
 * <p>
 * AuthenticationClient 是 Seamless Security 与外部认证系统之间的唯一边界接口
 * </p>
 *
 * <p>
 * 设计原则：
 * </p>
 * <ul>
 * <li>不绑定具体协议（OAuth2 / JWT / Session / API Key 等）</li>
 * <li>不关心凭证来源（HTTP / RPC / 内部调用）</li>
 * <li>只做“认证”，不做“授权”</li>
 * </ul>
 *
 * @param <C> 支持的凭证类型
 * @author William Qin
 */
public interface AuthenticationClient<C extends Credential> {

	/**
	 * 判断当前认证中心是否支持指定凭证。
	 * @param request 本次认证请求
	 * @return true 认证中心支持
	 */
	boolean supports(AuthenticationRequest request);

	/**
	 * 使用指定请求向认证中心请求认证信息。
	 * @param request 本次认证请求
	 * @return 已认证的身份快照
	 * @throws AuthenticationException 当凭证无效、已过期、被吊销或认证中心不可用时抛出
	 */
	AuthenticationSnapshot authenticate(AuthenticationRequest<C> request) throws AuthenticationException;

}