package com.seamless.security.identity.core.invocation;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import com.seamless.security.identity.api.Identity;

/**
 * 运行时调用上下文
 *
 * <p>
 * InvocationContext 是轻量级调用栈模型， 类似 JVM 方法栈，但用于 Agent 运行时，当前主要身份委托管理。
 * </p>
 *
 * @author William Qin
 **/
public class DefaultInvocationContext implements MutableInvocationContext {

	private static final int DEFAULT_MAX_DEPTH = 36;

	private final String id;

	private final Deque<InvocationFrame> stack = new ArrayDeque<>();

	private final int maxDepth;

	public DefaultInvocationContext() {
		this(UUID.randomUUID().toString(), DEFAULT_MAX_DEPTH);
	}

	public DefaultInvocationContext(String id, int maxDepth) {
		this.id = Objects.requireNonNull(id, "id must not be null");
		this.maxDepth = Math.max(maxDepth, 1);
	}

	/**
	 * 压入新的调用帧
	 * @param frame 调用帧
	 */
	@Override
	public void push(InvocationFrame frame) {

		Objects.requireNonNull(frame, "frame must not be null");

		if (stack.size() >= maxDepth) {
			throw new IllegalStateException("Invocation stack is full");
		}

		stack.push(frame);
	}

	/**
	 * 压入新的调用帧
	 * @param identity 运行时身份
	 * @param attributes 扩展属性
	 */
	@Override
	public void push(Identity identity, Map<String, Object> attributes) {
		Objects.requireNonNull(identity, "identity must not be null");
		push(InvocationFrame.of(id, identity, attributes));
	}

	/**
	 * 弹出当前调用帧
	 * @return 弹出的调用帧
	 */
	@Override
	public InvocationFrame pop() {

		if (stack.isEmpty()) {
			throw new IllegalStateException("Invocation stack is empty");
		}

		return stack.pop();
	}

	@Override
	public Optional<InvocationFrame> current() {
		return Optional.ofNullable(stack.peek());
	}

	@Override
	public void clear() {
		stack.clear();
	}

	/**
	 * 获取当前调用帧（栈顶）
	 * @return 调用帧
	 */
	private InvocationFrame requireCurrentFrame() {

		return current().orElseThrow(() -> new IllegalStateException("No active invocation frame"));
	}

	/**
	 * 获取当前调用帧的运行时身份
	 * @return 运行时身份
	 */
	@Override
	public String id() {
		return id;
	}

	/**
	 * 获取当前调用帧的运行时身份
	 * @return 运行时身份
	 */
	@Override
	public Optional<Identity> identity() {
		return current().map(InvocationFrame::getIdentity);
	}

	/**
	 * 获取当前调用帧的扩展属性
	 * @return 扩展属性
	 */
	@Override
	public Optional<Map<String, Object>> attributes() {
		return current().map(InvocationFrame::getAttributes);
	}

	/**
	 * 是否为空栈
	 * @return 是否为空栈
	 */
	public boolean isEmpty() {
		return stack.isEmpty();
	}

}
