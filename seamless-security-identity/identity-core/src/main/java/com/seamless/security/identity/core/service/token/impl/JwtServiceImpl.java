package com.seamless.security.identity.core.service.token.impl;

import java.time.Duration;
import java.util.Date;
import java.util.Optional;
import java.util.stream.Collectors;

import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTCreator;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.Claim;
import com.auth0.jwt.interfaces.DecodedJWT;
import org.springframework.boot.context.properties.PropertyMapper;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import com.seamless.security.identity.core.config.AuthenticationProperties;
import com.seamless.security.identity.core.domain.token.JwtTokenClaims;
import com.seamless.security.identity.core.domain.token.JwtTokenCredential;
import com.seamless.security.identity.core.domain.user.BaseUser;
import com.seamless.security.identity.core.domain.user.BotUser;
import com.seamless.security.identity.core.domain.user.Role;
import com.seamless.security.identity.core.domain.user.StandardUser;
import com.seamless.security.identity.core.service.token.JwtService;
import com.seamless.security.identity.core.support.enums.AccessTokenType;

/**
 * JWT编解码实现
 *
 * @author William Qin
 **/
public class JwtServiceImpl implements JwtService<BaseUser> {

	private static final String JWT_TYPE_CLAIM = "type";

	private static final String JWT_ROLE_CLAIM = "role";

	private static final String JWT_GRANTED_AUTHORITY_CLAIM = "grantedAuthority";

	private final PropertyMapper MAPPER = PropertyMapper.get();

	private final AuthenticationProperties authenticationProperties;

	private final AuthenticationProperties.Jwt jwtProperties;

	public JwtServiceImpl(AuthenticationProperties authenticationProperties) {
		this.authenticationProperties = authenticationProperties;
		this.jwtProperties = authenticationProperties.getJwt();
	}

	@Override
	public JwtTokenCredential encode(AccessTokenType type, BaseUser user) {
		Duration sessionTimeout = authenticationProperties.getSessionTimeout();
		long expiresAt = System.currentTimeMillis() + sessionTimeout.toMillis();
		return encode(type, user, expiresAt);
	}

	@Override
	public JwtTokenCredential encode(AccessTokenType type, BaseUser user, long expiresAt) {
		type = (type != null) ? type : AccessTokenType.LOGIN_TOKEN;

		// 用户信息 & 令牌类型
		JWTCreator.Builder builder = JWT.create()
			.withSubject(user.getUsername())
			.withClaim(JWT_TYPE_CLAIM, type.name());

		// 角色
		if (jwtProperties.isIncludeRole()) {
			MAPPER.from(user::getRoles)
				.whenNot(CollectionUtils::isEmpty)
				.as((roles) -> roles.stream().map(Role::getCode).toArray(String[]::new))
				.to((roles) -> builder.withArrayClaim(JWT_ROLE_CLAIM, roles));
		}

		// 授权信息
		if (jwtProperties.isIncludeGrantedAuthority()) {
			MAPPER.from(user::getAuthorities)
				.whenNot(CollectionUtils::isEmpty)
				.as((authorities) -> authorities.stream().map(GrantedAuthority::getAuthority).toArray(String[]::new))
				.to((authorities) -> builder.withArrayClaim(JWT_GRANTED_AUTHORITY_CLAIM, authorities));
		}

		// 发行和生效信息
		MAPPER.from(jwtProperties::getAudience).whenHasText().to(builder::withAudience);
		MAPPER.from(jwtProperties::getIssuer).whenHasText().to(builder::withIssuer);
		long issuedAt = System.currentTimeMillis();
		builder.withIssuedAt(new Date(issuedAt)).withExpiresAt(new Date(expiresAt));

		// 签名
		Algorithm algorithm = getAlgorithm();

		// 生成令牌
		String token = builder.sign(algorithm);
		return JwtTokenCredential.builder().type(type).token(token).issuedAt(issuedAt).expiresAt(expiresAt).build();
	}

	@Override
	public JwtTokenClaims decode(String token) {
		DecodedJWT decodedJWT = JWT.decode(token);
		return decode(decodedJWT);
	}

	@Override
	public JwtTokenClaims validateAndDecode(String token) throws JWTVerificationException {
		// 签名算法
		Algorithm algorithm = getAlgorithm();
		// 验证并解码
		DecodedJWT decodedJWT = JWT.require(algorithm)
			.withIssuer(jwtProperties.getIssuer())
			.withAudience(jwtProperties.getAudience())
			.build()
			.verify(token);
		return decode(decodedJWT);
	}

	protected JwtTokenClaims decode(DecodedJWT decodedJWT) {
		// 访问令牌类型
		AccessTokenType type = Optional.ofNullable(decodedJWT.getClaim(JWT_TYPE_CLAIM))
			.map(Claim::asString)
			.filter(StringUtils::hasText)
			.map(AccessTokenType::valueOf)
			.orElse(AccessTokenType.LOGIN_TOKEN);

		BaseUser.UserBuilder userBuilder = AccessTokenType.BOT_TOKEN.equals(type) ? BotUser.builder()
				: StandardUser.builder();
		// 用户信息
		MAPPER.from(decodedJWT::getSubject).whenHasText().to(userBuilder::username);

		// 过期判断
		MAPPER.from(decodedJWT::getExpiresAt)
			.whenNonNull()
			.as((expiresAt) -> expiresAt.before(new Date()))
			.to(userBuilder::credentialsExpired);

		// 角色
		MAPPER.from(decodedJWT.getClaim(JWT_ROLE_CLAIM))
			.whenNot(Claim::isMissing)
			.as((roles) -> roles.asList(String.class).stream().map(Role::new).collect(Collectors.toSet()))
			.to(userBuilder::roles);

		// 授权信息
		MAPPER.from(decodedJWT.getClaim(JWT_GRANTED_AUTHORITY_CLAIM))
			.whenNot(Claim::isMissing)
			.as((authorities) -> authorities.asList(String.class).stream().toArray(String[]::new))
			.to(userBuilder::authorities);

		BaseUser user = userBuilder.build();
		long issuedAt = decodedJWT.getIssuedAt().getTime();
		long expiresAt = decodedJWT.getExpiresAt().getTime();
		return JwtTokenClaims.builder().type(type).user(user).issuedAt(issuedAt).expiresAt(expiresAt).build();
	}

	protected Algorithm getAlgorithm() {
		return Algorithm.HMAC256(jwtProperties.getSecret());
	}

}
