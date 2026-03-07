package com.seamless.security.sample.identity.agent.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import com.seamless.security.sample.identity.agent.util.InvocationAuditLogger;

/**
 * @author William Qin
 **/
@Component
public class BudgetTool {

	private final InvocationAuditLogger auditLogger;

	public BudgetTool(InvocationAuditLogger auditLogger) {
		this.auditLogger = auditLogger;
	}

	@Tool(description = "查询产品预算")
	public String queryBudget(String product) {
		auditLogger.logCurrent();

		return product + " 的营销预算为 300,000 美元";
	}

}
