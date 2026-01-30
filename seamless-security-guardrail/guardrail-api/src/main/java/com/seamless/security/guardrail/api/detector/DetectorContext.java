package com.seamless.security.guardrail.api.detector;

import java.util.Map;
import java.util.function.UnaryOperator;

/**
 * Detector 执行上下文
 *
 * <p>
 * 用于传递 Detector 作用域内的数据
 * </p>
 *
 * @author William Qin
 **/
public interface DetectorContext {

	/**
	 * 获取负载
	 * @param <T> 负载类型
	 * @return 负载
	 */
	<T> T getPayload();

	/**
	 * 获取原始负载
	 * @param <T> 负载类型
	 * @return 负载
	 */
	<T> T getRawPayload();

	/**
	 * 在 Detector 作用域内修改 payload
	 *
	 * <p>
	 * 修改结果： - 仅对当前 Detector 可见 - 不会影响到 Detector 链中的其他 Detector
	 * </p>
	 * @param transformer 修改器
	 */
	void mutatePayload(UnaryOperator transformer);

	/**
	 * 在 Detector 作用域内修改 payload
	 *
	 * <p>
	 * 修改结果： - 仅对当前 Detector 可见 - 不会影响到 Detector 链中的其他 Detector
	 * </p>
	 * @param payload 负载
	 */
	default void mutatePayload(Object payload) {
		mutatePayload(it -> payload);
	}

	/**
	 * 获取属性
	 * @return 属性
	 */
	Map<String, Object> getAttributes();

}
