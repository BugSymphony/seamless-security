package com.seamless.security.sample.identity.agent.config;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.seamless.security.identity.api.IdentityProvider;
import com.seamless.security.identity.api.AuthorizationResolver;
import com.seamless.security.identity.api.Authority;
import com.seamless.security.identity.api.Identity;
import com.seamless.security.identity.core.domain.RobotIdentity;
import com.seamless.security.identity.core.domain.UserIdentity;

/**
 * @author William Qin
 **/
@Configuration
public class IdentityConfig {

	@Bean
	public IdentityProvider<Identity> userProvider() {
		return () -> new UserIdentity("1", "user_1", List.of(), null);
	}

	@Bean
	public IdentityProvider<Identity> planRobotProvider() {
		return () -> new RobotIdentity("2", "robot_planner", List.of(), null);
	}

	@Bean
	public IdentityProvider<Identity> copyRobotProvider() {
		return () -> new RobotIdentity("3", "robot_copy", List.of(), null);
	}

	@Bean
	public IdentityProvider<Identity> riskRobotProvider() {
		return () -> new RobotIdentity("4", "robot_risk", List.of(), null);
	}

	@Bean
	public IdentityProvider<Identity> analystRobotProvider() {
		return () -> new RobotIdentity("5", "robot_analyst", List.of(), null);
	}

	@Bean
	public AuthorizationResolver<Identity, Identity, Authority> defaultAuthorizationResolver() {
		return (executor, principal) -> {

			Set<String> principalAuth = principal == null ? Set.of()
					: principal.authorities().stream().map(Authority::authority).collect(Collectors.toSet());

			return principal == null ? Set.of()
					: executor.authorities().stream().filter(a -> principalAuth.contains(a.authority())).toList();
		};
	}

}
