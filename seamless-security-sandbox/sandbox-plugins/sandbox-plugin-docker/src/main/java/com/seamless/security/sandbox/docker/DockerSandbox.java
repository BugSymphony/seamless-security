package com.seamless.security.sandbox.docker;

import java.nio.file.Path;
import java.util.Optional;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.seamless.security.sandbox.core.ExecutionResult;
import com.seamless.security.sandbox.core.Sandbox;
import com.seamless.security.sandbox.core.SandboxHandle;
import com.seamless.security.sandbox.core.interceptor.ExecutionInterceptable;
import com.seamless.security.sandbox.core.interceptor.ExecutionInterceptor;
import com.seamless.security.sandbox.core.util.Assert;
import com.seamless.security.sandbox.core.util.StringUtils;
import com.seamless.security.sandbox.docker.instance.ContainerInstance;
import com.seamless.security.sandbox.docker.spec.DockerSandboxSpec;

/**
 * Docker 沙箱实现
 *
 * @author William Qin
 **/
public class DockerSandbox implements Sandbox, ExecutionInterceptable {

	private static final Logger logger = LoggerFactory.getLogger(DockerSandbox.class);

	private final DockerSandboxSpec spec;

	private final ContainerInstance instance;

	private final SandboxHandle handle;

	private ExecutionInterceptor interceptor;

	/**
	 * Sandbox 生命周期状态（与 container 运行状态区分）
	 */
	private volatile boolean started;

	/**
	 * 当前 Sandbox 的工作空间路径（容器内部）
	 */
	private String workdir;

	public DockerSandbox(DockerSandboxSpec spec, ContainerInstance instance, SandboxHandle handle) {
		this(spec, instance, handle, null);
	}

	public DockerSandbox(DockerSandboxSpec spec, ContainerInstance instance, SandboxHandle handle,
			ExecutionInterceptor interceptor) {

		Assert.notNull(spec, "spec must not be null");
		Assert.notNull(instance, "container instance must not be null");
		Assert.notNull(handle, "sandbox handle must not be null");

		this.spec = spec;
		this.instance = instance;
		this.handle = handle;
		this.interceptor = interceptor;
	}

	// --------------------------------------------------------------------
	// Sandbox lifecycle
	// --------------------------------------------------------------------

	@Override
	public synchronized void start() throws Exception {
		if (started) {
			return;
		}

		if (!instance.isRunning()) {
			logger.info("Starting container [{}]", instance.getId());
			instance.start();
		}

		// 延迟创建 workspace
		if (workdir == null) {
			createWorkspaceInternal();
		}

		started = true;
		handle.onStart();
	}

	@Override
	public synchronized void stop() {
		if (!started) {
			return;
		}
		try {
			handle.onStop();
		}
		finally {
			started = false;
			workdir = null;
		}
	}

	@Override
	public void close() {
		stop();
	}

	@Override
	public boolean isRunning() {
		return started && instance != null && instance.isRunning();
	}

	// --------------------------------------------------------------------
	// Command execution
	// --------------------------------------------------------------------

	@Override
	public ExecutionResult execute(String... command) throws Exception {
		ensureStarted();

		// 执行前拦截
		if (interceptor != null) {
			interceptor.beforeExecute(command);
		}

		try {
			return instance.execute(command);
		}
		catch (Exception e) {
			handle.onError(e);
			throw e;
		}
	}

	@Override
	public void copyToSandbox(Path hostPath, String containerPath) throws Exception {
		ensureStarted();
		validatePaths(hostPath, containerPath);
		instance.copyToContainer(hostPath, containerPath);
	}

	@Override
	public void copyFromSandbox(String containerPath, Path hostTargetPath) throws Exception {
		ensureStarted();
		validatePaths(hostTargetPath, containerPath);
		instance.copyFromContainer(containerPath, hostTargetPath);
	}

	@Override
	public String createWorkspace() throws Exception {
		ensureStarted();

		if (workdir != null) {
			return workdir;
		}
		return createWorkspaceInternal();
	}

	@Override
	public void clearWorkspace() throws Exception {
		if (workdir == null) {
			logger.debug("clearWorkspace() invoked but no workspace exists — ignoring.");
			return;
		}
		ensureStarted();

		logger.info("Clearing workspace [{}] in container [{}]", workdir, instance.getId());

		execShell("rm -rf " + workdir);
		workdir = null;
	}

	private String createWorkspaceInternal() throws Exception {
		// 容器内部根目录：优先使用 spec.workspace
		String root = Optional.ofNullable(spec.getWorkspace()).filter(StringUtils::hasText).orElse("/sandbox");

		this.workdir = root + "/user-" + UUID.randomUUID().toString().replace("-", "");

		logger.info("Creating workspace inside container [{}]: {}", instance.getId(), workdir);

		execShell("mkdir -p " + workdir);
		return workdir;
	}

	// --------------------------------------------------------------------
	// helps
	// --------------------------------------------------------------------

	protected void ensureStarted() throws Exception {
		if (!started) {
			start();
		}
		if (!isRunning()) {
			throw new IllegalStateException("Docker sandbox is not running");
		}
	}

	protected void validatePaths(Path host, String containerPath) {
		if (host == null) {
			throw new IllegalArgumentException("Host path must not be null");
		}
		if (!StringUtils.hasText(containerPath)) {
			throw new IllegalArgumentException("Container path must not be null or empty");
		}
	}

	protected void execShell(String cmd) throws Exception {
		ExecutionResult result = instance.execute("sh", "-c", cmd);
		if (result.exitCode() != 0) {
			throw new IllegalStateException("Shell command failed: " + cmd + "\n" + result.stderr());
		}
	}

	// --------------------------------------------------------------------
	// setters & getters
	// --------------------------------------------------------------------

	public ContainerInstance getInstance() {
		return instance;
	}

	@Override
	public void setExecutionInterceptor(ExecutionInterceptor interceptor) {
		this.interceptor = interceptor;
	}

}
