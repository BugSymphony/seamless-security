package com.seamless.security.sample.audit.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.seamless.security.audit.method.Audit;

/**
 * @author William Qin
 **/
@Service
public class TestService {

	private Map<String, User> users = new HashMap<>();

	@Audit(value = "创建用户", resource = "#arg0.name", args = "#arg0")
	public User create(User user) {
		users.put(user.name(), user);
		return user;
	}

	public record User(String name, int age) {

	}

}
