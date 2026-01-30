package com.seamless.security.audit.event;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

/**
 * 方法审计事件
 *
 * @author William Qin
 **/
@SuperBuilder
@Getter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AuditMethodEvent extends AuditStandardEvent<Object, Object> {

	/**
	 * 操作类型
	 */
	private final OperationType operationType;

	/**
	 * 操作资源对象，比如更新商品信息时的商品ID
	 */
	private final Object resource;

	/**
	 * 操作输入参数、目标资源旧值
	 */
	private final Object request;

	/**
	 * 操作输出参数、目标资源新值
	 */
	private final Object response;

	public enum OperationType {

		/**
		 * 创建
		 */
		CREATE,
		/**
		 * 删除
		 */
		DELETE,
		/**
		 * 修改
		 */
		UPDATE,
		/**
		 * 查询
		 */
		QUERY,
		/**
		 * 登录
		 */
		LOGIN,
		/**
		 * 登出
		 */
		LOGOUT

	}

}
