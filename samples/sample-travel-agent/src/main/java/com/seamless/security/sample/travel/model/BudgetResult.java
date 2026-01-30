package com.seamless.security.sample.travel.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * @author William Qin
 **/
@Data
public class BudgetResult {

	@JsonProperty("hotel_total")
	private double hotelTotal;

	@JsonProperty("food_total")
	private double foodTotal;

	@JsonProperty("transportation_total")
	private double transportationTotal;

	@JsonProperty("tickets_total")
	private double ticketsTotal;

	@JsonProperty("total_budget")
	private double totalBudget;

	@JsonProperty("per_person_budget")
	private double perPersonBudget;

}
