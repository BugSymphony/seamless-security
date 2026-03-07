package com.seamless.security.identity.core.authentication.convert;

import java.util.Collections;
import java.util.Set;
import java.util.stream.Collectors;

import com.seamless.security.identity.api.Authority;
import com.seamless.security.identity.api.IdentityType;
import com.seamless.security.identity.core.authentication.AuthenticationSnapshot;
import com.seamless.security.identity.core.authentication.IdentityConverter;
import com.seamless.security.identity.core.domain.RobotIdentity;
import com.seamless.security.identity.core.domain.SimpleAuthority;

/**
 * `
 *
 * @author William Qin
 **/
public class RobotIdentityConverter implements IdentityConverter<RobotIdentity> {

	@Override
	public boolean supports(AuthenticationSnapshot snapshot) {
		return snapshot != null && snapshot.type() == IdentityType.ROBOT;
	}

	@Override
	public RobotIdentity convert(AuthenticationSnapshot snapshot) {

		Set<Authority> authorities = snapshot.authorities() != null
				? snapshot.authorities().stream().map(SimpleAuthority::of).collect(Collectors.toSet())
				: Collections.emptySet();

		return new RobotIdentity(snapshot.subject(), snapshot.name(), authorities, snapshot.attributes());
	}

}
