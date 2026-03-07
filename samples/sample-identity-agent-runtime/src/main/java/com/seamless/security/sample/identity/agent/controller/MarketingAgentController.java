package com.seamless.security.sample.identity.agent.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.seamless.security.sample.identity.agent.agent.MarketingPlannerAgent;

/**
 * @author William Qin
 **/
@RequestMapping("/api/marketing")
@RestController
public class MarketingAgentController {

	private final MarketingPlannerAgent planner;

	public MarketingAgentController(MarketingPlannerAgent planner) {
		this.planner = planner;
	}

	@RequestMapping("/plan")
	public String generate(@RequestParam(name = "product", defaultValue = "瑞幸咖啡") String product) {
		return planner.plan(product);
	}

}
