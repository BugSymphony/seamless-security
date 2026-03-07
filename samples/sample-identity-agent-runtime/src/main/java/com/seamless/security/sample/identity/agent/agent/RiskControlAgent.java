package com.seamless.security.sample.identity.agent.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.seamless.security.sample.identity.agent.util.InvocationAuditLogger;

/**
 * @author William Qin
 **/
@Service
public class RiskControlAgent {

	private final ChatClient riskClient;

	private final InvocationAuditLogger auditLogger;

	public RiskControlAgent(@Qualifier("riskClient") ChatClient riskClient, InvocationAuditLogger auditLogger) {
		this.riskClient = riskClient;
		this.auditLogger = auditLogger;
	}

	@Tool(description = "审核营销方案是否存在法律风险，给出修改建议和风险等级")
	public String riskReview(String plan) {

		auditLogger.logCurrent();

		String prompt = """
				你是一名合规与风控专家。

				请：
				1. 审核营销方案是否存在法律风险
				2. 给出修改建议
				3. 输出风险等级

				营销方案：
				%s
				""".formatted(plan);

		return riskClient.prompt().user(prompt).call().content();
	}

}
