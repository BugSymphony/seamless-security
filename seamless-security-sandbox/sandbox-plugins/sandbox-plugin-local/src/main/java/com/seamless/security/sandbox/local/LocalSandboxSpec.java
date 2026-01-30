package com.seamless.security.sandbox.local;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import com.seamless.security.sandbox.core.SandboxType;
import com.seamless.security.sandbox.core.spec.SandboxPoolSpec;
import com.seamless.security.sandbox.core.spec.SandboxSpec;

/**
 * @author William Qin
 **/
@Setter
@Getter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LocalSandboxSpec implements SandboxSpec {

	private Duration defaultTimeout;

	private Map<String, String> environment;

	private int ioThreads;

	/**
	 * Sandbox 的工作空间目录。
	 *
	 * <p>
	 * 表示 Sandbox 内部用于执行任务、存放中间结果与运行时数据的根目录。
	 * </p>
	 */
	private String workspace;

	/**
	 * 是否启用命令执行拦截器。
	 *
	 * <p>
	 * 当为 {@code true} 时，Sandbox 将在命令执行时调用拦截器， 可用于执行命令前的预处理、日志记录、权限控制等。
	 * </p>
	 *
	 * <p>
	 * 当为 {@code false} 或未设置时，Sandbox 不会调用拦截器。
	 * </p>
	 */
	private boolean enableExecutionInterceptor = false;

	@Override
	public SandboxType type() {
		return SandboxType.LOCAL;
	}

	@Override
	public String workspace() {
		return workspace;
	}

	@Override
	public Optional<SandboxPoolSpec> pool() {
		return Optional.empty();
	}

}
