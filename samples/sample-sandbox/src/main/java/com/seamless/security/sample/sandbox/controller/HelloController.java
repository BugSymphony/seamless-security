package com.seamless.security.sample.sandbox.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.seamless.security.sample.sandbox.service.HelloService;
import com.seamless.security.sandbox.core.ExecutionResult;
import com.seamless.security.sandbox.core.Sandbox;
import com.seamless.security.sandbox.core.SandboxPoolManager;

/**
 * @author William Qin
 **/
@RestController
public class HelloController {

	private final SandboxPoolManager manager;

	private final HelloService helloService;

	public HelloController(SandboxPoolManager manager, HelloService helloService) {
		this.manager = manager;
		this.helloService = helloService;
	}

	@GetMapping("/cmd")
	public ExecutionResult cmd() {
		try (Sandbox sandbox = manager.acquire("test")) {
			return sandbox.execute("echo", "hello world");
		}
		catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	@GetMapping("/hello")
	public ExecutionResult hello() throws Exception {
		return helloService.run();
	}

}
