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
public class CopyWriterAgent {

	private final ChatClient copyClient;

	private final InvocationAuditLogger auditLogger;

	public CopyWriterAgent(@Qualifier("copyClient") ChatClient copyClient, InvocationAuditLogger auditLogger) {
		this.copyClient = copyClient;
		this.auditLogger = auditLogger;
	}

	@Tool(description = "根据产品名称和预算信息，撰写一份专业的营销文案。这个工具内部会先分析预算再撰写文案。")
	public String writeCopy(String product, String budgetInfo) {

		auditLogger.logCurrent();

		String prompt = """
				你是一名营销文案专家。

				请执行：
				1. 先调用 analyzeData 工具分析预算
				2. 基于分析结果撰写营销文案
				3. 输出完整营销文案

				产品：%s
				预算信息：%s
				""".formatted(product, budgetInfo);

		return copyClient.prompt().user(prompt).call().content();
	}

}