package com.seamless.security.sample.sandbox.service;

import org.springframework.stereotype.Service;

import com.seamless.security.sandbox.core.ExecutionResult;
import com.seamless.security.sandbox.core.Sandbox;
import com.seamless.security.sandbox.spring.annotation.SandboxResource;
import com.seamless.security.sandbox.spring.annotation.Sandboxed;

/**
 * @author William Qin
 **/
@Service
public class HelloService {

	@SandboxResource(pool = "test")
	private Sandbox sandbox;

	@Sandboxed
	public ExecutionResult run() throws Exception {
		return sandbox.execute("echo", "hello world");
	}

}