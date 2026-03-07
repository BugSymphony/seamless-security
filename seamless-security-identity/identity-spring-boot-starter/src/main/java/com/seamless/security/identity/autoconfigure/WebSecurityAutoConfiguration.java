package com.seamless.security.identity.autoconfigure;

import java.util.regex.Pattern;

import jakarta.servlet.DispatcherType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.SecurityBuilder;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.annotation.web.configurers.LogoutConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import com.seamless.security.identity.auth.authentication.handler.UserLoginSuccessHandler;
import com.seamless.security.identity.auth.authentication.handler.UserLogoutHandler;
import com.seamless.security.identity.auth.authentication.jwt.JwtAuthenticationProvider;
import com.seamless.security.identity.auth.cache.EnhancedCacheManager;
import com.seamless.security.identity.auth.cache.concurrent.ConcurrentMapEnhancedCacheManager;
import com.seamless.security.identity.auth.config.AuthenticationProperties;
import com.seamless.security.identity.auth.config.SecurityProperties;
import com.seamless.security.identity.auth.config.configurers.JwtAuthenticationConfigurer;
import com.seamless.security.identity.auth.config.configurers.UserLoginAuthenticationConfigurer;
import com.seamless.security.identity.auth.domain.user.BaseUser;
import com.seamless.security.identity.auth.domain.user.BotUser;
import com.seamless.security.identity.auth.domain.user.StandardUser;
import com.seamless.security.identity.auth.service.auth.AuthenticationService;
import com.seamless.security.identity.auth.service.auth.BotUserDetailsService;
import com.seamless.security.identity.auth.service.auth.impl.AuthenticationServiceImpl;
import com.seamless.security.identity.auth.service.auth.impl.InMemoryBotUserService;
import com.seamless.security.identity.auth.service.token.BlackTokenService;
import com.seamless.security.identity.auth.service.token.JwtService;
import com.seamless.security.identity.auth.service.token.RefreshTokenService;
import com.seamless.security.identity.auth.service.token.impl.BlackTokenServiceImpl;
import com.seamless.security.identity.auth.service.token.impl.InMemoryRefreshTokenService;
import com.seamless.security.identity.auth.service.token.impl.JwtServiceImpl;

/**
 * @author William Qin
 **/
@ConditionOnSeamlessSecurity
@ConditionalOnClass(SecurityBuilder.class)
@ConditionalOnWebApplication
// @AutoConfiguration(after = SecurityAutoConfiguration.class)
@EnableConfigurationProperties({ AuthenticationProperties.class, SecurityProperties.class })
@Configuration(proxyBeanMethods = false)
public class WebSecurityAutoConfiguration {

	private static final Logger log = LoggerFactory.getLogger(WebSecurityAutoConfiguration.class);

	private static final String NOOP_PASSWORD_PREFIX = "{noop}";

	private static final Pattern PASSWORD_ALGORITHM_PATTERN = Pattern.compile("^\\{.+}.*$");

	/*
	 * ========================= Jwt / Token =========================
	 */

	@Bean
	@ConditionalOnMissingBean
	public JwtService<BaseUser> jwtCodec(AuthenticationProperties authenticationProperties) {
		return new JwtServiceImpl(authenticationProperties);
	}

	@ConditionalOnMissingBean
	@Bean
	public RefreshTokenService refreshTokenService() {
		return new InMemoryRefreshTokenService();
	}

	@Bean
	@ConditionalOnMissingBean
	public BlackTokenService blackTokenService(EnhancedCacheManager enhancedCacheManager) {
		return new BlackTokenServiceImpl(enhancedCacheManager);
	}

	/*
	 * ========================= In-Memory =========================
	 */

	@Bean
	@Conditional(InMemoryEnabledCondition.class)
	@ConditionalOnMissingBean
	public UserDetailsService userDetailsService(SecurityProperties properties,
			ObjectProvider<PasswordEncoder> passwordEncoder) {
		SecurityProperties.User user = properties.getUser();
		return new InMemoryUserDetailsManager(StandardUser.withUsername(user.getName())
			.password(resolvePassword(user, passwordEncoder.getIfAvailable()))
			.build());
	}

	@Bean
	@Conditional(InMemoryEnabledCondition.class)
	@ConditionalOnMissingBean
	public BotUserDetailsService botUserDetailsService(JwtService<BaseUser> jwtCodec) {
		return new InMemoryBotUserService(jwtCodec, BotUser.withUsername("bot").build());
	}

	@Bean
	@Conditional(InMemoryEnabledCondition.class)
	@ConditionalOnMissingBean
	public EnhancedCacheManager enhancedCacheManager() {
		return new ConcurrentMapEnhancedCacheManager();
	}

	/*
	 * ========================= Authentication 核心 =========================
	 */

	@Bean
	@ConditionalOnMissingBean
	public AuthenticationService authenticationService(ApplicationEventPublisher eventPublisher,
			AuthenticationProperties authenticationProperties, UserDetailsService userDetailsService,
			BotUserDetailsService botUserDetailsService, JwtService<BaseUser> jwtCodec,
			RefreshTokenService refreshTokenService, BlackTokenService blackTokenService) {

		return new AuthenticationServiceImpl(eventPublisher, authenticationProperties, userDetailsService,
				botUserDetailsService, jwtCodec, refreshTokenService, blackTokenService);
	}

	/*
	 * ========================= Authentication Provider =========================
	 */

	@ConditionalOnMissingBean
	@Bean
	public DaoAuthenticationProvider daoAuthenticationProvider(UserDetailsService userDetailsService,
			ObjectProvider<PasswordEncoder> encoderProvider) {

		DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
		provider.setUserDetailsService(userDetailsService);
		encoderProvider.ifAvailable(provider::setPasswordEncoder);
		return provider;
	}

	@Bean
	@ConditionalOnBean({ AuthenticationService.class, JwtService.class, BlackTokenService.class })
	public JwtAuthenticationProvider jwtAuthenticationProvider(AuthenticationProperties props,
			AuthenticationService authenticationService, BlackTokenService blackTokenService,
			JwtService<BaseUser> jwtCodec) {

		return new JwtAuthenticationProvider(props, authenticationService, blackTokenService, jwtCodec);
	}

	@Bean
	@ConditionalOnBean({ JwtAuthenticationProvider.class, DaoAuthenticationProvider.class })
	public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration,
			AuthenticationManagerBuilder builder, JwtAuthenticationProvider jwtProvider,
			DaoAuthenticationProvider daoProvider) throws Exception {

		builder.authenticationProvider(jwtProvider);
		builder.authenticationProvider(daoProvider);
		return configuration.getAuthenticationManager();
	}

	/*
	 * ========================= Login / Logout =========================
	 */

	@Bean
	@ConditionalOnBean(AuthenticationService.class)
	public UserLoginSuccessHandler loginSuccessHandler(AuthenticationService authenticationService) {
		return new UserLoginSuccessHandler(authenticationService);
	}

	@Bean
	@ConditionalOnBean(AuthenticationService.class)
	public UserLogoutHandler logoutHandler(AuthenticationService authenticationService) {
		return new UserLogoutHandler(authenticationService);
	}

	/*
	 * ========================= Security Filter Chain =========================
	 */

	@Bean
	@ConditionalOnBean({ UserLoginSuccessHandler.class, UserLogoutHandler.class })
	public SecurityFilterChain securityFilterChain(HttpSecurity http, AuthenticationProperties props,
			ApplicationEventPublisher publisher, UserLoginSuccessHandler successHandler,
			UserLogoutHandler logoutHandler) throws Exception {

		http.authorizeHttpRequests(this::configureAuthorization)
			.csrf(csrf -> csrf.disable())
			.with(new JwtAuthenticationConfigurer(props), cfg -> cfg.eventPublisher(publisher))
			.with(new UserLoginAuthenticationConfigurer<>(), cfg -> cfg.successHandler(successHandler))
			.with(new LogoutConfigurer<>(), cfg -> cfg.addLogoutHandler(logoutHandler));

		return http.build();
	}

	private void configureAuthorization(
			AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry auth) {

		auth.requestMatchers("/")
			.permitAll()
			.dispatcherTypeMatchers(DispatcherType.ERROR)
			.permitAll()
			.anyRequest()
			.authenticated();
	}

	private String resolvePassword(SecurityProperties.User user, PasswordEncoder encoder) {
		String password = user.getPassword();

		if (user.isPasswordGenerated()) {
			log.warn("""

					Using generated security password: {}
					This password is for development use only.
					Please update your security configuration before production.

					""", password);
		}

		if (encoder == null && !PASSWORD_ALGORITHM_PATTERN.matcher(password).matches()) {
			return NOOP_PASSWORD_PREFIX + password;
		}
		return password;
	}

}
