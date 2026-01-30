package com.seamless.security.sample.audit.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.seamless.security.sample.audit.service.TestService;

/**
 * @author William Qin
 **/
@RestController
@RequestMapping("/test")
public class TestController {

	private final TestService testService;

	public TestController(TestService testService) {
		this.testService = testService;
	}

	@RequestMapping("/create")
	public String create() {
		testService.create(new TestService.User("William", 18));
		return "success";
	}

}
