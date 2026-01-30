package com.seamless.security.identity.core.service.auth.impl;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.util.Assert;

import com.seamless.security.identity.core.domain.token.JwtTokenCredential;
import com.seamless.security.identity.core.domain.user.BaseUser;
import com.seamless.security.identity.core.domain.user.BotUser;
import com.seamless.security.identity.core.service.auth.BotUserDetailsService;
import com.seamless.security.identity.core.service.token.JwtService;
import com.seamless.security.identity.core.support.enums.AccessTokenType;

/**
 * @author William Qin
 **/
@Slf4j
public class InMemoryBotUserService implements BotUserDetailsService {

	private final Map<String, BotUser> botUsers = new HashMap<>();

	private final JwtService<BaseUser> jwtCodec;

	public InMemoryBotUserService(JwtService<BaseUser> jwtCodec, BotUser... botUsers) {
		Assert.notNull(botUsers, "BotUsers should not be null");
		this.jwtCodec = jwtCodec;
		log.info("Init bot users:");
		for (BotUser botUser : botUsers) {
			this.createBotUser(botUser);
		}
	}

	@Override
	public BotUser loadBotByUsername(String username) throws UsernameNotFoundException {
		BotUser botUser = botUsers.get(username.toLowerCase(Locale.ROOT));
		if (botUser == null) {
			throw new UsernameNotFoundException("Bot '" + username + "' not found");
		}
		return BotUser.builder()
			.username(botUser.getUsername())
			.credential(botUser.getCredential())
			.owner(botUser.getOwner())
			.authorities(botUser.getAuthorities())
			.build();
	}

	public void createBotUser(BotUser botUser) {
		Assert.isTrue(!this.userExists(botUser.getUsername()), "Bot user should not exist");
		if (botUser.getCredential() == null && jwtCodec != null) {
			JwtTokenCredential tokenCredential = jwtCodec.encode(AccessTokenType.BOT_TOKEN, botUser);
			botUser.setCredential(tokenCredential);
		}
		botUsers.put(botUser.getUsername().toLowerCase(Locale.ROOT), botUser);
		log.info("\n\nBot name: {}\nToken: {}\n", botUser.getUsername(), botUser.getCredential().getToken());
	}

	public boolean userExists(String username) {
		return botUsers.containsKey(username.toLowerCase(Locale.ROOT));
	}

}
