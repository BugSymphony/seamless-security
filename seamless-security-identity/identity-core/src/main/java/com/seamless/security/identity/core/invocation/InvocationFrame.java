package com.seamless.security.identity.core.invocation;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import com.seamless.security.identity.api.Identity;
import com.seamless.security.identity.core.domain.DefaultSeamlessIdentity;

/**
 * 运行时调用帧
 *
 * @author William Qin
 **/
public class InvocationFrame {

	/**
	 * 运行时调用帧ID
	 */
	private final String id;

	/**
	 * 调用标识
	 */
	private final String invocationId;

	/**
	 * 运行时身份
	 */
	private final Identity identity;

	/**
	 * 扩展属性
	 */
	private final Map<String, Object> attributes;

	public InvocationFrame(String invocationId, Identity identity, Map<String, Object> attributes) {
		this(UUID.randomUUID().toString(), invocationId, identity, attributes);
	}

	private InvocationFrame(String id, String invocationId, Identity identity, Map<String, Object> attributes) {
		this.id = Objects.requireNonNull(id, "id must not be null");
		this.invocationId = Objects.requireNonNull(invocationId, "invocationId must not be null");
		this.identity = Objects.requireNonNull(identity, "identity must not be null");
		this.attributes = attributes == null ? Map.of() : Map.copyOf(attributes);
	}

	/**
	 * 创建新的运行时帧
	 * @param invocationId 调用标识
	 * @param identity 运行时身份
	 * @param attributes 扩展属性
	 * @return 新的运行时帧
	 */
	public static InvocationFrame of(String invocationId, Identity identity, Map<String, Object> attributes) {
		return new InvocationFrame(invocationId, identity, attributes);
	}

	/**
	 * 派生新的运行时帧
	 *
	 * <p>
	 * TODO 当前开发阶段，仅 nextExecutor 作为参数
	 * </p>
	 * @param nextExecutor 下一个执行者
	 * @return 新的运行时帧
	 */
	public InvocationFrame derive(Identity nextExecutor) {

		if (!(identity instanceof DefaultSeamlessIdentity seamless)) {
			throw new IllegalStateException("Current identity must support delegation (SeamlessIdentity required)");
		}

		Identity delegated = seamless.delegate(nextExecutor);

		// 复用 invocationId，保证同一调用链
		return new InvocationFrame(this.invocationId, delegated, this.attributes);
	}

	/**
	 * 添加属性
	 * @param key 属性键
	 * @param value 属性值
	 * @return 新的运行时帧
	 */
	public InvocationFrame withAttribute(String key, Object value) {

		Map<String, Object> newAttributes = new HashMap<>(this.attributes);
		newAttributes.put(key, value);

		return new InvocationFrame(this.invocationId, this.identity, newAttributes);
	}

	public String getId() {
		return id;
	}

	public String getInvocationId() {
		return invocationId;
	}

	public Identity getIdentity() {
		return identity;
	}

	public Map<String, Object> getAttributes() {
		return attributes;
	}

}
