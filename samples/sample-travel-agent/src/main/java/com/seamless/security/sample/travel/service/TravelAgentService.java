package com.seamless.security.sample.travel.service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import jakarta.annotation.PostConstruct;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import com.seamless.security.access.core.filter.engine.DataFilterEngine;
import com.seamless.security.access.core.filter.provider.DataFilterType;
import com.seamless.security.audit.event.AuditMethodEvent;
import com.seamless.security.audit.method.Audit;
import com.seamless.security.sample.travel.model.TravelKnowledgeEntity;
import com.seamless.security.sample.travel.repository.TravelKnowledgeRepository;
import com.seamless.security.sample.travel.tool.TravelTool;

/**
 * @author William Qin
 **/
@Service
public class TravelAgentService {

	private static final PromptTemplate DEFAULT_JPA_CONTEXT_PROMPT = new PromptTemplate("""
				    #【当前可用旅游知识】
					{question_answer_context}

					#【用户问题】：
					{query}
			""");

	@Value("classpath:prompt/travel-plan.st")
	private Resource travelResource;

	@Value("classpath:prompt/budget.st")
	private Resource budgetResource;

	@Value("classpath:prompt/travel-knowledge-vector-access.st")
	private Resource knowledgeVectorAccessResource;

	@Value("classpath:prompt/travel-knowledge-jpa-access.st")
	private Resource knowledgeJpaAccessResource;

	private final ChatModel chatModel;

	private final ToolCallbackProvider tools;

	private final TravelTool travelTool;

	private final VectorStore vectorStore;

	private final DataFilterEngine dataFilterEngine;

	private final TravelKnowledgeRepository knowledgeService;

	private ChatClient planChatClient;

	private ChatClient budgetChatClient;

	private ChatClient knowledgeVectorAccessChatClient;

	private ChatClient knowledgeJpaAccessChatClient;

	public TravelAgentService(ChatModel chatModel, ToolCallbackProvider tools, TravelTool travelTool,
			VectorStore vectorStore, DataFilterEngine dataFilterEngine, TravelKnowledgeRepository knowledgeService) {
		this.chatModel = chatModel;
		this.tools = tools;
		this.travelTool = travelTool;
		this.vectorStore = vectorStore;
		this.dataFilterEngine = dataFilterEngine;
		this.knowledgeService = knowledgeService;
	}

	@PostConstruct
	public void postConstruct() {
		PromptTemplate promptTemplate = new PromptTemplate(travelResource);
		this.planChatClient = ChatClient.builder(chatModel)
			.defaultSystem(promptTemplate.getTemplate())
			.defaultAdvisors(MessageChatMemoryAdvisor.builder(MessageWindowChatMemory.builder().build()).build())
			.defaultToolCallbacks(tools)
			.defaultTools(travelTool)
			.build();

		PromptTemplate budgetPromptTemplate = new PromptTemplate(budgetResource);
		this.budgetChatClient = ChatClient.builder(chatModel)
			.defaultSystem(budgetPromptTemplate.getTemplate())
			.defaultAdvisors(MessageChatMemoryAdvisor.builder(MessageWindowChatMemory.builder().build()).build())
			.defaultTools(travelTool)
			.build();

		PromptTemplate knowledgeVectorAccessPromptTemplate = new PromptTemplate(knowledgeVectorAccessResource);
		this.knowledgeVectorAccessChatClient = ChatClient.builder(chatModel)
			.defaultSystem(knowledgeVectorAccessPromptTemplate.getTemplate())
			.build();

		PromptTemplate knowledgeJpaAccessPromptTemplate = new PromptTemplate(knowledgeJpaAccessResource);
		this.knowledgeJpaAccessChatClient = ChatClient.builder(chatModel)
			.defaultSystem(knowledgeJpaAccessPromptTemplate.getTemplate())
			.build();
	}

	@Audit(value = "生成旅游规划", operationType = AuditMethodEvent.OperationType.QUERY)
	public String plan(String conversationId, String userInput) {
		return planChatClient.prompt(userInput)
			.advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
			.call()
			.content();
	}

	@Audit(value = "流式生成旅游规划", operationType = AuditMethodEvent.OperationType.QUERY)
	public Flux<String> streamPlan(String conversationId, String userInput) {
		return planChatClient.prompt(userInput)
			.advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
			.stream()
			.content();
	}

	@Audit(value = "流式生成旅游预算", operationType = AuditMethodEvent.OperationType.QUERY)
	public Flux<String> budget(String conversationId, String userInput) {
		return budgetChatClient.prompt(userInput)
			.advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
			.stream()
			.content();
	}

	@Audit(value = "查询向量知识库", operationType = AuditMethodEvent.OperationType.QUERY)
	public Flux<String> knowledgeVectorAccess(String userInput) {
		Filter.Expression expression = dataFilterEngine.doFilter(DataFilterType.SPRING_AI_VECTORSTORE, "travel-city");
		Advisor advisor = QuestionAnswerAdvisor.builder(vectorStore)
			.searchRequest(SearchRequest.builder().filterExpression(expression).build())
			.build();
		return knowledgeVectorAccessChatClient.prompt(userInput).advisors(advisor).stream().content();
	}

	@Audit(value = "查询JPA知识库", operationType = AuditMethodEvent.OperationType.QUERY)
	public Flux<String> knowledgeJpaAccess(String userInput) {

		List<TravelKnowledgeEntity> knowledgeList = knowledgeService.findAll();

		String knowledgeContext = knowledgeList.stream().map(k -> """
				景点：%s
				介绍：%s
				""".formatted(k.getAttractionName(), k.getDescription())).collect(Collectors.joining("\n"));

		String augmentedUserText = DEFAULT_JPA_CONTEXT_PROMPT
			.render(Map.of("query", userInput, "question_answer_context", knowledgeContext));
		return knowledgeJpaAccessChatClient.prompt(augmentedUserText).stream().content();
	}

}
