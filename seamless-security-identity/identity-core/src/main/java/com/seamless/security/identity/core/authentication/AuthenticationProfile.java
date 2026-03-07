package com.seamless.security.identity.core.authentication;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;

import com.seamless.security.identity.core.credential.CredentialType;

/**
 * 认证中心配置
 *
 * <p>
 * AuthenticationProfile 表示“本次认证应当使用的认证策略与中心配置”。
 * </p>
 *
 * @author William Qin
 **/
public record AuthenticationProfile(

		/**
		 * 认证配置 ID
		 */
		String id,

		/**
		 * 支持的凭证类型
		 */
		CredentialType credentialType,

		/**
		 * 认证中心签发者
		 *
		 * <p>
		 * 认证中心签发者，用于标识认证中心。
		 * </p>
		 */
		String issuer,

		/**
		 * 认证接口地址
		 *
		 * <p>
		 * <li>在远程认证场景中用于指定认证中心 URL</li>
		 * <li>对于本地 JWT 验签场景可以为空。</li>
		 * </p>
		 */
		String endpoint,

		/**
		 * 扩展属性
		 */
		Map<String, Object> properties

) {

	public AuthenticationProfile {
		Objects.requireNonNull(id, "profileId cannot be null");
		Objects.requireNonNull(credentialType, "credentialType cannot be null");

		properties = properties == null ? Collections.emptyMap() : Collections.unmodifiableMap(properties);
	}

	public static AuthenticationProfile of(String profileId, CredentialType credentialType, String issuer,
			String endpoint, Map<String, Object> properties) {
		return new AuthenticationProfile(profileId, credentialType, issuer, endpoint, properties);
	}
}