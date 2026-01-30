package com.seamless.security.audit.event;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import com.seamless.security.audit.model.AuditChatResponse;
import com.seamless.security.audit.model.AuditPrompt;

/**
 * 语言模型审计事件
 *
 * @author William Qin
 **/
@SuperBuilder
@Getter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AuditChatModelEvent extends AuditModelEvent<AuditPrompt, AuditChatResponse> {

	private static final long serialVersionUID = 9155780293296533222L;

	/**
	 * 请求提示词
	 */
	private AuditPrompt request;

	/**
	 * 生成响应
	 */
	private AuditChatResponse response;

}
