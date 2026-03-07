package com.seamless.security.identity.core.domain;

import java.util.Collection;
import java.util.Collections;
import java.util.Map;
import java.util.Objects;

import com.seamless.security.identity.api.Authority;
import com.seamless.security.identity.api.Identity;
import com.seamless.security.identity.api.IdentityType;

/**
 * 机器人 / AI Agent 运行时身份模型。
 *
 * <p>
 * 适用场景：
 * </p>
 * <ul>
 * <li>AI Agent 执行任务</li>
 * <li>自动化流程机器人</li>
 * <li>内部智能服务</li>
 * </ul>
 *
 * @author William Qin
 */
public record RobotIdentity(

		/**
		 * 机器人唯一标识
		 */
		String id,

		/**
		 * 机器人名称
		 */
		String name,

		/**
		 * 机器人能力声明集合
		 */
		Collection<? extends Authority> authorities,

		/**
		 * 扩展属性集合
		 */
		Map<String, Object> attributes

) implements Identity {

	public RobotIdentity {
		Objects.requireNonNull(id, "id cannot be null");

		authorities = authorities == null ? Collections.emptyList() : Collections.unmodifiableCollection(authorities);

		attributes = attributes == null ? Collections.emptyMap() : Collections.unmodifiableMap(attributes);
	}

	/**
	 * 身份类型固定为 ROBOT。
	 */
	@Override
	public IdentityType type() {
		return IdentityType.ROBOT;
	}

}