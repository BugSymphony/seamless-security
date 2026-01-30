package com.seamless.security.access.vectorstore.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.seamless.security.access.core.filter.engine.DataFilterEngine;
import com.seamless.security.access.core.filter.provider.DataFilterType;
import com.seamless.security.access.core.policy.context.PolicyContext;
import com.seamless.security.access.core.policy.context.impl.ExpressionPolicyContext;

/**
 * @author William Qin
 **/
@RequestMapping("/rag/simple")
// @RestController
public class SimpleRagController {

	private final ChatClient chatClient;

	private final VectorStore vectorStore;

	private final DataFilterEngine dataFilterEngine;

	public SimpleRagController(ChatClient chatClient, VectorStore vectorStore, DataFilterEngine dataFilterEngine) {
		this.chatClient = chatClient;
		this.vectorStore = vectorStore;
		this.dataFilterEngine = dataFilterEngine;
	}

	@GetMapping("/generate")
	public String generate(@RequestParam(name = "input", defaultValue = "财务报效相关注意点") String input) {
		Filter.Expression expression = dataFilterEngine.doFilter(DataFilterType.SPRING_AI_VECTORSTORE,
				"tenant-isolation");
		Advisor advisor = QuestionAnswerAdvisor.builder(vectorStore)
			.searchRequest(SearchRequest.builder().filterExpression(expression).build())
			.build();
		return chatClient.prompt(input).advisors(advisor).call().content();
	}

}
