package com.seamless.security.guardrail.core.engine.lifecycle;

import com.seamless.security.guardrail.core.context.GuardrailContext;

/**
 * 引擎生命周期接口
 *
 * @author William Qin
 **/
public interface EngineLifecycle {

	/**
	 * 引擎开始一次 evaluate
	 */
	default void onStart(GuardrailContext context) {
	}

	/**
	 * 引擎成功完成一次 evaluate
	 */
	default void onComplete(GuardrailContext context) {
	}

	/**
	 * 引擎执行过程中发生异常
	 */
	default void onError(Throwable error, GuardrailContext context) {
	}

}
