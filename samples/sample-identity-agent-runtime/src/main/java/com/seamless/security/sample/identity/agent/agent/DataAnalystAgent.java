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
public class DataAnalystAgent {

	private final ChatClient analystClient;

	private final InvocationAuditLogger auditLogger;

	public DataAnalystAgent(@Qualifier("analystClient") ChatClient analystClient, InvocationAuditLogger auditLogger) {
		this.analystClient = analystClient;
		this.auditLogger = auditLogger;
	}

	@Tool(description = "分析预算信息，计算ROI预估和投放收益，返回JSON格式的分析结果")
	public String analyzeData(String budgetInfo) {

		auditLogger.logCurrent();

		String prompt = """
				你是一名高级数据分析师。

				请完成：
				1. 计算预算ROI预估
				2. 分析投放收益
				3. 输出JSON格式

				预算信息：
				%s
				""".formatted(budgetInfo);

		return analystClient.prompt().user(prompt).call().content();
	}

}