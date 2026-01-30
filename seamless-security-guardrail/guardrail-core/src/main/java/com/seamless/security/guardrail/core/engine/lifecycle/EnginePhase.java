package com.seamless.security.guardrail.core.engine.lifecycle;

/**
 * 引擎执行阶段枚举
 *
 * <p>
 * 执行阶段标记 - Trace - Lifecycle 回调上下文
 * </p>
 *
 * @author William Qin
 **/
public enum EnginePhase {

	INIT,

	NORMALIZE,

	DETECT,

	AGGREGATE,

	ADJUDICATE,

	TRANSFORM,

	COMPLETE,

	ERROR

}
