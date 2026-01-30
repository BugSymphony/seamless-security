package com.seamless.security.audit.event;

import java.util.Map;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import com.seamless.security.audit.model.AuditChatResponse;
import com.seamless.security.audit.model.AuditPrompt;

/**
 * 语言模型客户端审计事件
 *
 * @author William Qin
 **/
@SuperBuilder
@Getter
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class AuditChatClientEvent extends AuditModelEvent<AuditPrompt, AuditChatResponse> {

	/**
	 * 聊天客户端请求信息
	 */
	private final AuditPrompt request;

	/**
	 * 聊天客户端响应信息
	 */
	private final AuditChatResponse response;

	/**
	 * 聊天客户端上下文信息
	 */
	private final Map<String, Object> clientContext;

}
