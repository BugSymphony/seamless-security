package com.seamless.security.identity.core.domain;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

import com.seamless.security.identity.api.DelegationChain;
import com.seamless.security.identity.api.Identity;

/**
 * 默认委托链实现。
 * <p>
 * 委托链表示一次完整的身份传递路径： 用户A -> 机器人B -> 机器人C -> 机器人D 其核心语义： - 第一个节点是责任主体（principal） -
 * 最后一个节点是当前执行者（executor） - 中间节点表示逐级委托关系
 *
 * </p>
 *
 * @author William Qin
 **/
public class DefaultDelegationChain implements DelegationChain {

	/**
	 * 委托路径
	 */
	private final List<Identity> path;

	private DefaultDelegationChain(List<Identity> path) {

		if (path == null || path.isEmpty()) {
			throw new IllegalArgumentException("Delegation chain must not be empty.");
		}

		this.path = List.copyOf(path);
		validate(this.path);
	}

	public static DelegationChain initial(Identity principal, Identity executor) {

		Objects.requireNonNull(principal, "principal must not be null");
		Objects.requireNonNull(executor, "executor must not be null");

		if (principal.id().equals(executor.id())) {
			throw new IllegalArgumentException("Principal and executor must not be the same identity.");
		}

		return new DefaultDelegationChain(List.of(principal, executor));
	}

	/**
	 * 添加一个执行者。
	 * @param nextExecutor 下一个执行者
	 * @return 新的委托链
	 */
	@Override
	public DelegationChain extend(Identity nextExecutor) {

		Objects.requireNonNull(nextExecutor, "nextExecutor must not be null");

		Identity current = current();

		// 防止重复节点
		if (current.id().equals(nextExecutor.id())) {
			return this;
		}

		// 防止循环
		boolean exists = path.stream().anyMatch(i -> i.id().equals(nextExecutor.id()));

		if (exists) {
			throw new IllegalStateException(
					"Delegation cycle detected. Identity already exists in chain: " + nextExecutor.id());
		}

		List<Identity> newPath = new ArrayList<>(path);
		newPath.add(nextExecutor);

		return new DefaultDelegationChain(newPath);
	}

	@Override
	public Identity root() {
		return path.get(0);
	}

	@Override
	public Identity current() {
		return path.get(path.size() - 1);
	}

	@Override
	public List<Identity> path() {
		return path;
	}

	@Override
	public int depth() {
		return path.size();
	}

	private void validate(List<Identity> path) {

		Set<String> seen = new HashSet<>();

		for (Identity identity : path) {

			if (!seen.add(identity.id())) {
				throw new IllegalStateException("Duplicate identity in chain.");
			}
		}
	}

	@Override
	public String toString() {
		return path.stream().map(Identity::id).reduce((a, b) -> a + " -> " + b).orElse("");
	}

}
