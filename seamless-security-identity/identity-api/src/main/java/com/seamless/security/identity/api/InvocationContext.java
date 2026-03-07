package com.seamless.security.identity.api;

import java.util.Map;
import java.util.Optional;

/**
 * 运行时调用上下文。
 *
 * <p>
 * InvocationContext 表示当前执行环境的运行时上下文， 用于在调用链中传播身份信息与扩展属性。
 * </p>
 *
 * @author William Qin
 **/
public interface InvocationContext {

	/**
	 * 返回当前调用上下文的唯一标识。
	 *
	 * <p>
	 * 同一条调用链中的所有调用帧共享同一个上下文 ID。 该标识通常用于日志追踪或审计。
	 * </p>
	 * @return 上下文 ID
	 */
	String id();

	/**
	 * 返回当前运行时身份。
	 *
	 * <p>
	 * 如果当前存在活动调用帧，则返回当前身份。 如果没有活动调用，则返回 {@link Optional#empty()}。
	 * </p>
	 * @return 当前运行时身份
	 */
	Optional<Identity> identity();

	/**
	 * 返回当前上下文属性。
	 *
	 * <p>
	 * 属性用于在调用链中传播扩展信息， 例如 traceId、请求元数据或工具上下文等。
	 * </p>
	 *
	 * <p>
	 * 返回的 Map 应为只读视图。
	 * </p>
	 * @return 当前上下文属性
	 */
	Optional<Map<String, Object>> attributes();

	/**
	 * 判断当前上下文是否处于空状态。
	 *
	 * <p>
	 * 当没有任何活动调用帧时返回 {@code true}。
	 * </p>
	 * @return 是否为空上下文
	 */
	boolean isEmpty();

}
