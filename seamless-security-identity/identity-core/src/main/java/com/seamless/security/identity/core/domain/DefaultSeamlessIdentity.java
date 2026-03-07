package com.seamless.security.identity.core.domain;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import com.seamless.security.identity.api.AuthorizationResolver;
import com.seamless.security.identity.api.Authority;
import com.seamless.security.identity.api.DelegationChain;
import com.seamless.security.identity.api.Identity;
import com.seamless.security.identity.api.IdentityType;
import com.seamless.security.identity.api.SeamlessIdentity;

/**
 * 默认的委托运行时身份实现。
 *
 * @author William Qin
 **/
public class DefaultSeamlessIdentity implements SeamlessIdentity {

	private final String id;

	private final Identity executor;

	private final Identity principal;

	private final DelegationChain delegationChain;

	private final AuthorizationResolver<Identity, Identity, Authority> resolver;

	private volatile Collection<? extends Authority> effectiveAuthorities;

	private DefaultSeamlessIdentity(String id, Identity executor, Identity principal, DelegationChain delegationChain,
			AuthorizationResolver<Identity, Identity, Authority> resolver) {
		this.id = Objects.requireNonNull(id, "id must not be null");
		this.executor = Objects.requireNonNull(executor, "executor must not be null");
		this.principal = Objects.requireNonNull(principal, "principal must not be null");
		this.resolver = Objects.requireNonNull(resolver, "authorizationResolver must not be null");
		this.delegationChain = Objects.requireNonNull(delegationChain, "delegationChain must not be null");

		validate();
	}

	public static DefaultSeamlessIdentity of(Identity executor, Identity principal, DelegationChain parentChain,
			AuthorizationResolver<Identity, Identity, Authority> resolver) {
		return new DefaultSeamlessIdentity(UUID.randomUUID().toString(), executor, principal, parentChain, resolver);
	}

	public static DefaultSeamlessIdentity of(String id, Identity executor, Identity principal,
			DelegationChain parentChain, AuthorizationResolver<Identity, Identity, Authority> resolver) {
		return new DefaultSeamlessIdentity(id, executor, principal, parentChain, resolver);
	}

	/**
	 * 基于调用方身份创建新的运行时委托身份。
	 *
	 * <p>
	 * - 如果 caller 是普通 Identity，则表示首次委托 - 如果 caller 是 SeamlessIdentity，则表示链式委托
	 * <p>
	 * 委托规则： - principal 一旦确定，将沿调用链保持不变 - executor 始终为当前 Agent（nextExecutor） -
	 * DelegationChain 自动构建或扩展
	 * </p>
	 * @param caller 调用方 (基于调用方身份创建新的运行时委托身份)
	 * @param nextExecutor 下一个执行者
	 * @param resolver 权限解析器
	 * @return 新的委托身份实例
	 */
	public static DefaultSeamlessIdentity delegate(Identity caller, Identity nextExecutor,
			AuthorizationResolver<Identity, Identity, Authority> resolver) {

		Objects.requireNonNull(caller, "caller must not be null");
		Objects.requireNonNull(nextExecutor, "nextExecutor must not be null");
		Objects.requireNonNull(resolver, "resolver must not be null");

		// 链式委托
		if (caller instanceof DefaultSeamlessIdentity parent) {
			return parent.delegate(nextExecutor);
		}

		// 首次委托
		DelegationChain chain = DefaultDelegationChain.initial(caller, nextExecutor);
		return of(nextExecutor, caller, chain, resolver);
	}

	/**
	 * 基于当前身份继续委托给下一个执行者
	 * @param nextExecutor 执行者
	 * @return 新的委托身份实例
	 */
	@Override
	public DefaultSeamlessIdentity delegate(Identity nextExecutor) {

		Objects.requireNonNull(nextExecutor, "nextExecutor must not be null");

		// 幂等（如果执行者未发生变化，不创建新实例)
		if (this.executor.id().equals(nextExecutor.id())) {
			return this;
		}

		DelegationChain chain = this.delegationChain.extend(nextExecutor);

		return of(nextExecutor, principal, chain, resolver);
	}

	/**
	 * 基础安全校验。
	 */
	private void validate() {

		// 责任主体必须为 USER
		if (principal.type() != IdentityType.USER) {
			throw new IllegalArgumentException("Principal must be USER type.");
		}

		if (!delegationChain.current().id().equals(executor.id())) {
			throw new IllegalStateException("DelegationChain current must equal executor.");
		}

		if (!delegationChain.root().id().equals(principal.id())) {
			throw new IllegalStateException("DelegationChain root must equal principal.");
		}
	}

	// ============================================================
	// Identity 基础信息
	// ============================================================

	@Override
	public String id() {
		return id;
	}

	@Override
	public String name() {
		return "[" + id + "](" + principal.name() + "->" + executor.name() + ")";
	}

	@Override
	public IdentityType type() {
		return IdentityType.DELEGATED;
	}

	/**
	 * 返回最终生效权限。
	 *
	 * <p>
	 * 权限由 AuthorizationResolver 决定。
	 * </p>
	 */
	@Override
	public Collection<? extends Authority> authorities() {

		Collection<? extends Authority> local = effectiveAuthorities;

		if (local == null) {
			synchronized (this) {
				if (effectiveAuthorities == null) {
					effectiveAuthorities = List.copyOf(resolver.resolveEffectiveAuthorization(executor, principal));
				}
				local = effectiveAuthorities;
			}
		}

		return local;
	}

	@Override
	public Map<String, Object> attributes() {

		Map<String, Object> merged = new HashMap<>();
		merged.putAll(principal.attributes());
		merged.putAll(executor.attributes());

		return Map.copyOf(merged);
	}

	@Override
	public Identity executor() {
		return executor;
	}

	@Override
	public Identity principal() {
		return principal;
	}

	@Override
	public DelegationChain delegationChain() {
		return delegationChain;
	}

	@Override
	public String toString() {
		return "SeamlessIdentity{" + "principal=" + principal.id() + ", executor=" + executor.id() + ", depth="
				+ delegationChain.depth() + '}';
	}

}
