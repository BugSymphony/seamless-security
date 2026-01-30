package com.seamless.security.sample.identity.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import com.seamless.security.access.core.policy.annotation.FilterPolicy;

/**
 * @author William Qin
 **/
@FilterPolicy("student")
@Table
@Entity
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class Student {

	@Id
	private String name;

	private Integer age;

	private String sex;

	private String city;

	private String school;

}
