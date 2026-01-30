package com.seamless.security.sample.identity.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author William Qin
 **/
@RestController("/api")
public class HelloController {

	@GetMapping("/hello")
	public String hello() {
		return "hello world";
	}

}
