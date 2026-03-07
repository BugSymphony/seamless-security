package com.seamless.security.identity.core.authentication;

import java.time.Instant;
import java.util.Map;
import java.util.Set;

import com.seamless.security.identity.api.Identity;
import com.seamless.security.identity.api.IdentityType;

/**
 * 认证身份数据快照接口。
 *
 * <p>
 * 表示认证中心返回的“已认证身份数据”， 是一种不可变的认证结果模型， 但尚未转换为系统运行时 {@link Identity}。
 * </p>
 *
 * @author William Qin
 */
public interface AuthenticationSnapshot {

	/**
	 * 认证主体唯一标识
	 */
	String subject();

	/**
	 * 认证主体名称
	 */
	String name();

	/**
	 * 主体类型（USER / ROBOT / SERVICE_ACCOUNT 等
	 */
	IdentityType type();

	/**
	 * 权限声明集合
	 */
	Set<String> authorities();

	/**
	 * 签发时间
	 */
	Instant issuedAt();

	/**
	 * 过期时间
	 */
	Instant expiresAt();

	/**
	 * 扩展声明
	 */
	Map<String, Object> attributes();

	/**
	 * 判断是否已过期
	 */
	default boolean isExpired() {
		return expiresAt() != null && Instant.now().isAfter(expiresAt());
	}

	/**
	 * 判断是否包含指定权限
	 */
	default boolean hasAuthority(String authority) {
		return authority != null && authorities().contains(authority);
	}

}