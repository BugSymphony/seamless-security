package com.seamless.security.identity.core.context;

import org.springframework.security.core.userdetails.UserDetails;

/**
 * 请求上下文
 *
 * @author William Qin
 **/
public class SeamlessRequestContext {

	private static final ThreadLocal<SeamlessRequestContext> REQUEST_CONTEXT_HOLDER = new ThreadLocal<>();

	private static final ThreadLocal<SeamlessRequestContext> INHERITABLE_REQUEST_CONTEXT_HOLDER = ThreadLocal
		.withInitial(SeamlessRequestContext::new);

	private UserDetails user;

	private SeamlessRequestContext() {
	}

	public static void init() {
		// 默认子线程不继承
		setRequestContextHolder(new SeamlessRequestContext(), false);
	}

	public static SeamlessRequestContext current() {
		SeamlessRequestContext context = REQUEST_CONTEXT_HOLDER.get();
		if (context == null) {
			context = INHERITABLE_REQUEST_CONTEXT_HOLDER.get();
		}
		return context;
	}

	public static void reset() {
		REQUEST_CONTEXT_HOLDER.remove();
		INHERITABLE_REQUEST_CONTEXT_HOLDER.remove();
	}

	public static void setRequestContextHolder(SeamlessRequestContext context, boolean inheritable) {
		if (context == null) {
			reset();
		}
		else if (inheritable) {
			INHERITABLE_REQUEST_CONTEXT_HOLDER.set(context);
			REQUEST_CONTEXT_HOLDER.remove();
		}
		else {
			REQUEST_CONTEXT_HOLDER.set(context);
			INHERITABLE_REQUEST_CONTEXT_HOLDER.remove();
		}
	}

	public <T extends UserDetails> T getUser() {
		return (T) user;
	}

	public <T extends UserDetails> void setUser(T user) {
		this.user = user;
	}

}
