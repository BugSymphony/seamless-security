package com.seamless.security.identity.api;

import java.util.List;

/**
 * 委托链
 *
 * <pre>
 * 记录完整的委托路径：
 * User -> Agent -> Tool -> SubAgent
 * 顺序为调用顺序。
 * </pre>
 *
 * @author William Qin
 **/
public interface DelegationChain {

	/**
	 * 返回完整委托路径。
	 * <p>
	 * 按调用顺序排列。
	 * </p>
	 * @return 完整委托路径
	 */
	List<Identity> path();

	/**
	 * 原始发起身份。
	 * @return 原始发起身份
	 */
	Identity root();

	/**
	 * 当前执行身份。
	 * @return 当前执行身份
	 */
	Identity current();

	/**
	 * 添加一个执行者。
	 * @param identity 新的执行者
	 * @return 新的委托链
	 */
	DelegationChain extend(Identity identity);

	/**
	 * 委托层级深度。
	 * @return 层级深度
	 */
	default int depth() {
		return path() != null ? path().size() : 0;
	}

}
