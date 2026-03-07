package com.seamless.security.identity.auth.config;

import java.time.Duration;
import java.time.temporal.ChronoUnit;
import java.util.List;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.convert.DurationUnit;

/**
 * 认证配置
 *
 * @author William Qin
 **/
@Data
@ConfigurationProperties(prefix = "seamless.security.authentication")
public class AuthenticationProperties {

	/**
	 * JWT配置
	 */
	private Jwt jwt;

	/**
	 * JWT过滤时获取最新用户状态
	 */
	private boolean fetchLatestUserStatus = true;

	/**
	 * 认证忽略的端点
	 */
	private List<String> excludedEndpoints = List.of("/refresh-token");

	/**
	 * 会话有效期
	 */
	@DurationUnit(ChronoUnit.MINUTES)
	private Duration sessionTimeout = Duration.ofMinutes(30);

	/**
	 * 刷新超时，默认为sessionTimeout的3倍
	 */
	@DurationUnit(ChronoUnit.SECONDS)
	private Duration refreshTimeout = Duration.ofSeconds(sessionTimeout.getSeconds() * 3);

	/**
	 * 个人访问令牌有效期
	 */
	@DurationUnit(ChronoUnit.DAYS)
	private Duration personAccessTokenTimeout = Duration.ofDays(7);

	/**
	 * 机器人访问令牌有效期
	 */
	@DurationUnit(ChronoUnit.DAYS)
	private Duration botAccessTokenTimeout = Duration.ofDays(7);

	/**
	 * 最大刷新次数
	 */
	private int maxRefreshCount = 3;

	public AuthenticationProperties() {
		this.jwt = new Jwt();
	}

	/**
	 * JWT配置
	 */
	@Data
	public static class Jwt {

		/**
		 * 签发者
		 */
		private String issuer = "seamless";

		/**
		 * 接收者
		 */
		private String audience = "seamless";

		/**
		 * 令牌中是否包含角色信息
		 */
		private boolean includeRole;

		/**
		 * 令牌中是否包含授权信息
		 */
		private boolean includeGrantedAuthority;

		/**
		 * 密钥
		 */
		private String secret = "##v4m35r*&";

	}

}
