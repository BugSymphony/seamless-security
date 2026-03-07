package com.seamless.security.identity.core.invocation;

import java.util.Map;
import java.util.Optional;

import com.seamless.security.identity.api.Identity;
import com.seamless.security.identity.api.InvocationContext;

/**
 * 可变的运行时调用上下文
 *
 * <p>
 * MutableInvocationContext 是 {@link InvocationContext} 的内部扩展接口， 提供对内部数据的操作方法。
 * </p>
 *
 * @author William Qin
 **/
public interface MutableInvocationContext extends InvocationContext {

	/**
	 * 压入新的调用帧。
	 *
	 * <p>
	 * 当进入新的调用作用域时，运行时会创建一个 {@link InvocationFrame} 并压入调用栈顶部。
	 * </p>
	 * @param frame 调用帧
	 */
	void push(InvocationFrame frame);

	/**
	 * 压入新的调用帧。
	 *
	 * <p>
	 * 当进入新的调用作用域时，运行时会创建一个 {@link InvocationFrame} 并压入调用栈顶部。
	 * </p>
	 * @param runtimeIdentity 运行时身份
	 * @param attributes 调用属性
	 */
	void push(Identity runtimeIdentity, Map<String, Object> attributes);

	/**
	 * 弹出当前调用帧。
	 *
	 * <p>
	 * 当调用作用域结束时，应调用此方法移除当前帧， 恢复到上一个调用上下文。
	 * </p>
	 * @return 弹出的调用帧
	 */
	InvocationFrame pop();

	/**
	 * 返回当前调用帧。
	 *
	 * <p>
	 * 如果调用栈为空，则返回 {@link Optional#empty()}。
	 * </p>
	 * @return 当前调用帧
	 */
	Optional<InvocationFrame> current();

	/**
	 * 清空调用上下文。
	 *
	 * <p>
	 * 该方法通常用于请求结束时， 以确保不会遗留历史调用状态。
	 * </p>
	 */
	void clear();

}
