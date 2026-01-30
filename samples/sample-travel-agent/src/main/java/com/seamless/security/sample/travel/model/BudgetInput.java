package com.seamless.security.sample.travel.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * @author William Qin
 **/
@Data
public class BudgetInput {

	/**
	 * 出行天数
	 */
	@JsonProperty("days")
	private int days;

	/**
	 * 出行人数
	 */
	@JsonProperty("people")
	private int people;

	/**
	 * 酒店单晚价格
	 */
	@JsonProperty("hotel_per_night")
	private double hotelPerNight;

	/**
	 * 每人每天餐饮费用
	 */
	@JsonProperty("food_per_day_per_person")
	private double foodPerDayPerPerson;

	/**
	 * 交通总费用（往返）
	 */
	private double transportation;

	/**
	 * 门票列表
	 */
	private List<Ticket> tickets;

	@Data
	public static class Ticket {

		/**
		 * 门票名称
		 */
		private String name;

		/**
		 * 门票价格
		 */
		private double price;

	}

}
