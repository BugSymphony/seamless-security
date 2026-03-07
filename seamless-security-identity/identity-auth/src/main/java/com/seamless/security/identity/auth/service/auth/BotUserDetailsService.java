package com.seamless.security.identity.auth.service.auth;

import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.seamless.security.identity.auth.domain.user.BotUser;

/**
 * @author William Qin
 **/
public interface BotUserDetailsService {

	BotUser loadBotByUsername(String username) throws UsernameNotFoundException;

}
