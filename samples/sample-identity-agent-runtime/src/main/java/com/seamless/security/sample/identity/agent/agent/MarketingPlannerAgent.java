package com.seamless.security.sample.identity.agent.agent;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.seamless.security.audit.method.Audit;

/**
 * @author William Qin
 **/
@Service
public class MarketingPlannerAgent {

	private final ChatClient plannerClient;

	public MarketingPlannerAgent(@Qualifier("plannerClient") ChatClient plannerClient) {
		this.plannerClient = plannerClient;
	}

	@Audit("plan")
	public String plan(String product) {

		String prompt = """
				你是一名市场战略专家。

				请：
				1. 调用 queryBudget 获取预算
				2. 调用 writeCopy 生成营销内容
				3. 调用 riskReview 进行风险审核
				4. 输出最终营销方案

				产品名称：%s
				""".formatted(product);

		return plannerClient.prompt().user(prompt).call().content();
	}

}
