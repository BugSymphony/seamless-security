package com.seamless.security.sample.travel.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import com.seamless.security.access.core.policy.annotation.FilterPolicy;

/**
 * @author William Qin
 **/
@FilterPolicy(value = "travel-city-filter")
@Entity
@Table(name = "travel_knowledge")
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class TravelKnowledgeEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/**
	 * 所属城市
	 */
	private String city;

	/**
	 * 景点名称
	 */
	private String attractionName;

	/**
	 * 景点介绍
	 */
	@Column(columnDefinition = "TEXT")
	private String description;

	/**
	 * 标签
	 */
	private String tags;

	/**
	 * 安全等级
	 */
	private Integer securityLevel;

	/**
	 * 可见性
	 */
	private String visibility;

}
