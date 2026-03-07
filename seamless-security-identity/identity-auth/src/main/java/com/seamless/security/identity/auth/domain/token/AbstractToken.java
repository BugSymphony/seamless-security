package com.seamless.security.identity.auth.domain.token;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

/**
 * 用户令牌
 *
 * @author William Qin
 **/
@SuperBuilder
@Getter
@Setter
@ToString
@EqualsAndHashCode
public class AbstractToken {

	protected String token;

	protected String username;

	protected long expireTime;

}
