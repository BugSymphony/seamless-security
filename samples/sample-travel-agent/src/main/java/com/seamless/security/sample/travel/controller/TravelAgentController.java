package com.seamless.security.sample.travel.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

import com.seamless.security.guardrail.api.engine.GuardrailDecision;
import com.seamless.security.guardrail.api.engine.GuardrailEngine;
import com.seamless.security.sample.travel.service.TravelAgentService;

/**
 * @author William Qin
 **/
@RequestMapping("/travel")
@RestController
public class TravelAgentController {

	private static final Logger logger = LoggerFactory.getLogger(TravelAgentController.class);

	private final GuardrailEngine guardrail;

	private final TravelAgentService travelAgentService;

	public TravelAgentController(GuardrailEngine guardrail, TravelAgentService travelAgentService) {
		this.guardrail = guardrail;
		this.travelAgentService = travelAgentService;
	}

	@GetMapping("/plain/{conversationId}")
	public Object plain(@PathVariable(name = "conversationId") String conversationId,
			@RequestParam(name = "query", defaultValue = "帮我规划一次旅行可以吗？") String query) {
		GuardrailDecision decision = guardrail.evaluate(query);
		logger.warn("输入被安全策略拦截：" + decision);
		if (decision.isBlocked()) {
			throw new IllegalArgumentException("输入不安全：" + decision);
		}

		String result = travelAgentService.plan(conversationId, decision.getPayload());

		GuardrailDecision outputDecision = guardrail.evaluate(result);
		logger.warn("输出被安全策略拦截：" + outputDecision);
		if (outputDecision.isBlocked()) {
			throw new IllegalStateException("输出被安全策略拦截");
		}

		return result;
	}

	@GetMapping("/stream-plain/{conversationId}")
	public Flux<String> streamPlan(HttpServletResponse response,
			@PathVariable(name = "conversationId") String conversationId,
			@RequestParam(name = "query", defaultValue = "帮我规划一次旅行可以吗？") String query) {
		GuardrailDecision decision = guardrail.evaluate(query);
		logger.warn("输入被安全策略拦截：" + decision);
		if (decision.isBlocked()) {
			throw new IllegalArgumentException("输入不安全：" + decision);
		}

		response.setCharacterEncoding("UTF-8");
		return travelAgentService.streamPlan(conversationId, decision.getPayload());
	}

	@GetMapping("/budget/{conversationId}")
	public Flux<String> budget(HttpServletResponse response,
			@PathVariable(name = "conversationId") String conversationId,
			@RequestParam(name = "query", defaultValue = "帮我进行做一次预算可以吗？") String query) {
		response.setCharacterEncoding("UTF-8");
		return travelAgentService.budget(conversationId, query);
	}

	@GetMapping("/knowledge-vector-access")
	public Flux<String> knowledgeVectorAccess(HttpServletResponse response,
			@RequestParam(name = "query", defaultValue = "我所在城市有哪些景点？") String query) {
		response.setCharacterEncoding("UTF-8");
		return travelAgentService.knowledgeVectorAccess(query);
	}

	@GetMapping("/knowledge-jpa-access")
	public Flux<String> knowledgeJpaAccess(HttpServletResponse response,
			@RequestParam(name = "query", defaultValue = "我所在城市有哪些景点？") String query) {
		response.setCharacterEncoding("UTF-8");
		return travelAgentService.knowledgeJpaAccess(query);
	}

}
