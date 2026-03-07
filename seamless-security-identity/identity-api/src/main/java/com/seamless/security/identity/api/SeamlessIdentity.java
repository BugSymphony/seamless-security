package com.seamless.security.identity.api;

/**
 * 委托运行时身份模型。
 *
 * <p>
 * SeamlessIdentity 表示在委托场景下的运行时身份上下文， 适用于 AI Agent、自动化流程、系统代理执行等场景。
 * </p>
 *
 * @author William Qin
 **/
public interface SeamlessIdentity extends Identity {

	/**
	 * 实际执行主体。
	 *
	 * <p>
	 * 表示当前真正执行操作的身份。 在 AI Agent 场景中，通常为 Agent、Robot 或 Service。
	 * </p>
	 *
	 * <p>
	 * 授权判断通常基于该主体的能力集合。
	 * </p>
	 * @return 实际执行主体
	 */
	Identity executor();

	/**
	 * 责任主体。
	 *
	 * <p>
	 * 表示本次执行行为的最终责任归属者。 通常为用户或上层调用方。
	 * </p>
	 *
	 * <p>
	 * 审计日志、责任追踪应基于该主体。
	 * </p>
	 * @return 责任主体
	 */
	Identity principal();

	/**
	 * 完整委托链。
	 * @return 完整委托链
	 */
	DelegationChain delegationChain();

	/**
	 * 基于当前身份继续委托给下一个执行者
	 * @param nextExecutor 下一个执行者
	 * @return 新的委托身份实例
	 */
	SeamlessIdentity delegate(Identity nextExecutor);

	/**
	 * 委托身份类型固定为 DELEGATED。
	 * @return 身份类型
	 */
	@Override
	default IdentityType type() {
		return IdentityType.DELEGATED;
	}

}
