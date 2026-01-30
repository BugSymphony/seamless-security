package com.seamless.security.sample.travel.tool;

import java.time.LocalDateTime;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import com.seamless.security.sample.travel.model.BudgetInput;
import com.seamless.security.sample.travel.model.BudgetResult;
import com.seamless.security.sample.travel.service.BudgetService;

/**
 * @author William Qin
 **/
@Component
public class TravelTool {

	private final BudgetService sandboxService;

	public TravelTool(BudgetService sandboxService) {
		this.sandboxService = sandboxService;
	}

	@Tool(description = "Get the current date and time in the user's timezone.")
	public String getCurrentDateTime() {
		return LocalDateTime.now().atZone(LocaleContextHolder.getTimeZone().toZoneId()).toString();
	}

	@Tool(name = "travel_budget_calculator", description = "计算旅行总预算与人均费用")
	public BudgetResult calculate(@ToolParam BudgetInput input) throws Exception {
		return sandboxService.calculateBudget(input);
	}

}
