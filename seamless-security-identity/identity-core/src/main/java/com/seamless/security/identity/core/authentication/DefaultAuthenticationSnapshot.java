package com.seamless.security.identity.core.authentication;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import com.seamless.security.identity.api.IdentityType;

/**
 * 默认认证身份数据快照
 *
 * @author William Qin
 **/
public record DefaultAuthenticationSnapshot(
		/** 认证主体唯一标识 */
		String subject,
		/** 认证主体名称 */
		String name,
		/** 主体类型 */
		IdentityType type,
		/** 授权集合 */
		Set<String> authorities,
		/** 签发时间 */
		Instant issuedAt,
		/** 过期时间 */
		Instant expiresAt, /** 扩展声明 */
		Map<String, Object> attributes) implements AuthenticationSnapshot {

	public DefaultAuthenticationSnapshot {
		Objects.requireNonNull(subject, "subject cannot be null");
		Objects.requireNonNull(type, "type cannot be null");
		authorities = authorities == null ? Collections.emptySet() : Collections.unmodifiableSet(authorities);
		attributes = attributes == null ? Collections.emptyMap() : Collections.unmodifiableMap(attributes);
	}

}
