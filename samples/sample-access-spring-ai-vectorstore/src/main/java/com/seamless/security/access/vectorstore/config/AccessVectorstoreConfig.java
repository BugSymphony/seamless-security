package com.seamless.security.access.vectorstore.config;

import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.deepseek.DeepSeekChatModel;
import org.springframework.ai.document.Document;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.userdetails.UserDetailsService;

import com.seamless.security.access.core.policy.context.impl.ExpressionPolicyContext;
import com.seamless.security.access.core.policy.context.provider.PolicyContextProvider;
import com.seamless.security.access.core.policy.domain.Policy;
import com.seamless.security.access.core.policy.service.InMemoryPolicyDetailsService;
import com.seamless.security.access.core.spec.column.Field;
import com.seamless.security.access.core.spec.condition.AtomicCondition;
import com.seamless.security.access.core.spec.operator.CriteriaOperator;
import com.seamless.security.access.core.spec.value.ColumnValue;
import com.seamless.security.access.core.spec.value.SingleValue;
import com.seamless.security.identity.core.context.SeamlessRequestContext;
import com.seamless.security.identity.core.domain.user.StandardUser;
import com.seamless.security.identity.core.service.auth.impl.InMemoryUserDetailsManager;

/**
 * @author William Qin
 **/
@Configuration
public class AccessVectorstoreConfig {

	@Bean
	@Primary
	public ChatModel primaryChatModel(DeepSeekChatModel model) {
		return model;
	}

	@Bean
	public ChatClient chatClient(ChatClient.Builder builder) {
		return builder
			.defaultSystem("你将作为一名企业级产品文档解读专家。\n" + "\n" + "系统会为你提供经过访问控制和策略过滤后的产品文档片段。\n" + "你的职责是：\n" + "- 理解文档内容\n"
					+ "- 精准回答用户问题\n" + "- 不得超出文档内容进行推测或发挥\n" + "\n" + "如果问题超出当前文档覆盖范围，请直接说明无法从现有文档中获得答案。")
			.build();
	}

	@Bean
	public VectorStore vectorStore(EmbeddingModel embeddingModel) {
		SimpleVectorStore simpleVectorStore = SimpleVectorStore.builder(embeddingModel).build();
		List<Document> documents = List.of(
				doc("系统安装指南\n" + "本系统支持 Linux 和 Windows 平台。\n" + "安装前请确保已正确配置 Java 运行环境。\n" + "安装步骤包括：下载、解压、配置、启动。",
						Map.of("tenant_id", "t-1001", "doc_id", "it-manual-001", "doc_type", "it_manual", "domain",
								"it", "security_level", 1, "visibility", "internal")),
				doc("系统常见问题\n" + "如果系统无法启动，请检查端口是否被占用。\n" + "日志文件位于 logs 目录下，可用于问题排查。",
						Map.of("tenant_id", "t-1001", "doc_id", "it-manual-001", "doc_type", "it_manual", "domain",
								"it", "security_level", 1, "visibility", "internal")),
				doc("财务报销制度\n" + "公司员工因公产生的费用可以按照规定进行报销。\n" + "报销需提供合法有效的发票。",
						Map.of("tenant_id", "t-1002", "doc_id", "finance-policy-001", "doc_type", "finance_policy",
								"domain", "finance", "security_level", 4, "visibility", "restricted")),
				doc("财务审批流程\n" + "所有报销单据需经过直属主管和财务部门审批。\n" + "金额较大的报销需高级管理人员确认。",
						Map.of("tenant_id", "t-1002", "doc_id", "finance-policy-001", "doc_type", "finance_policy",
								"domain", "finance", "security_level", 4, "visibility", "restricted")),
				doc("员工入职指南\n" + "新员工入职需完成合同签署和资料登记。\n" + "公司将提供必要的培训。",
						Map.of("tenant_id", "t-1001", "doc_id", "hr-handbook-001", "doc_type", "hr_handbook", "domain",
								"hr", "security_level", 2, "visibility", "internal")),
				doc("市场推广方案概述\n" + "本方案旨在提升品牌知名度。\n" + "通过线上和线下渠道进行推广。",
						Map.of("tenant_id", "t-1003", "doc_id", "marketing-plan-001", "doc_type", "marketing_plan",
								"domain", "marketing", "security_level", 0, "visibility", "public")));
		simpleVectorStore.add(documents);

		return simpleVectorStore;
	}

	@Bean
	public InMemoryPolicyDetailsService policyDetailsService() {
		InMemoryPolicyDetailsService service = new InMemoryPolicyDetailsService();
		// 策略 1：租户隔离
		Policy tenantPolicy = new Policy();
		tenantPolicy.setCode("tenant-isolation");
		tenantPolicy.setName("租户隔离策略");
		tenantPolicy.setCondition(new AtomicCondition(new Field("tenant_id", "租户ID"), CriteriaOperator.EQ,
				new ColumnValue(new Field("#subject.attributes['tenantId']"))));
		service.createPolicy(tenantPolicy);

		return service;
	}

	// ------------------------- 用户 -------------------------

	@Bean
	public UserDetailsService inMemoryUserDetailsManager() {
		return new InMemoryUserDetailsManager(
				StandardUser.withUsername("admin")
					.password("{noop}123456")
					.addAttribute("city", "上海")
					.addAttribute("school", "上海大学")
					.addAttribute("tenantId", "t-1001")
					.build(),
				StandardUser.withUsername("user01")
					.password("{noop}123456")
					.addAttribute("city", "北京")
					.addAttribute("school", "上海大学")
					.addAttribute("tenantId", "t-1002")
					.build(),
				StandardUser.withUsername("user02")
					.password("{noop}123456")
					.addAttribute("city", "上海")
					.addAttribute("school", "复旦大学")
					.addAttribute("tenantId", "t-1003")
					.build());
	}

	@Bean
	public PolicyContextProvider policyContextProvider() {
		return () -> ExpressionPolicyContext.simpleBuilder()
			.subject(SeamlessRequestContext.current().getUser())
			.build();
	}

	private static Document doc(String text, Map<String, Object> metadata) {
		return new Document(text, metadata);
	}

}
