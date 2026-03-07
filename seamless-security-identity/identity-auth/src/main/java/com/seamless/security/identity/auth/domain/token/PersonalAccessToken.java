package com.seamless.security.identity.auth.domain.token;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author William Qin
 **/
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class PersonalAccessToken extends AbstractToken {

	private String tokenName;

	private String jwtToken;

	protected PersonalAccessToken(AbstractTokenBuilder<?, ?> b) {
		super(b);
	}

}
