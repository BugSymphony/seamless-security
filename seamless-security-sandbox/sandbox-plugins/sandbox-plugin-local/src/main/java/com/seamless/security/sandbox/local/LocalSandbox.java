package com.seamless.security.sandbox.local;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import lombok.Getter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.seamless.security.sandbox.core.ExecutionResult;
import com.seamless.security.sandbox.core.Sandbox;
import com.seamless.security.sandbox.core.exception.SandboxException;
import com.seamless.security.sandbox.core.interceptor.ExecutionInterceptable;
import com.seamless.security.sandbox.core.interceptor.ExecutionInterceptor;
import com.seamless.security.sandbox.core.util.Assert;
import com.seamless.security.sandbox.core.util.StringUtils;

/**
 * @author William Qin
 **/
@Getter
@ToString(callSuper = true)
@SuperBuilder
public class LocalSandbox implements Sandbox, ExecutionInterceptable {

	private static final Logger LOG = LoggerFactory.getLogger(LocalSandbox.class);

	private ExecutionInterceptor interceptor;

	private final LocalSandboxSpec spec;

	private volatile Path workspace;

	private volatile boolean running = false;

	private final Set<Process> processes = Collections.synchronizedSet(new HashSet<>());

	private final ExecutorService ioPool;

	public LocalSandbox(LocalSandboxSpec spec) throws IOException {
		this.spec = Objects.requireNonNull(spec, "spec");
		this.ioPool = Executors.newFixedThreadPool(Math.max(2, spec.getIoThreads()), r -> {
			Thread t = new Thread(r, "sandbox-io-" + UUID.randomUUID());
			t.setDaemon(true);
			return t;
		});
	}

	@Override
	public synchronized void start() throws Exception {
		if (running)
			return;
		if (workspace == null)
			createWorkspace();
		running = true;
	}

	@Override
	public synchronized void stop() throws Exception {
		synchronized (processes) {
			for (Process p : List.copyOf(processes)) {
				try {
					p.destroyForcibly();
				}
				catch (Throwable ex) {
					LOG.info("failed to destroy process {}", ex);
				}
			}
			processes.clear();
		}
		running = false;
	}

	@Override
	public boolean isRunning() {
		return running;
	}

	@Override
	public synchronized String createWorkspace() throws Exception {
		if (workspace != null && Files.exists(workspace))
			return workspace.toString();
		this.workspace = createRandomSubdir(spec.getWorkspace());
		LOG.info("Workspace created: " + workspace);
		return workspace.toString();
	}

	@Override
	public synchronized void clearWorkspace() throws Exception {
		if (workspace == null)
			return;
		try {
			if (Files.exists(workspace)) {
				try (var walk = Files.walk(workspace)) {
					walk.sorted(Comparator.reverseOrder()).forEach(p -> {
						try {
							Files.deleteIfExists(p);
						}
						catch (IOException e) {
							LOG.warn("delete failed", e);

						}
					});
				}
			}
		}
		finally {
			LOG.info("Workspace cleared: " + workspace);
			workspace = null;
		}
	}

	@Override
	public void copyToSandbox(Path hostPath, String sandboxRelativePath) throws Exception {
		Objects.requireNonNull(hostPath, "hostPath");
		Objects.requireNonNull(sandboxRelativePath, "sandboxRelativePath");
		ensureWorkspace();
		Path dest = workspace.resolve(sandboxRelativePath).normalize();
		if (!dest.startsWith(workspace))
			throw new IllegalArgumentException("Target escapes workspace");
		Files.createDirectories(dest.getParent());
		if (Files.isDirectory(hostPath)) {
			try (var walk = Files.walk(hostPath)) {
				for (Path p : walk.collect(Collectors.toList())) {
					Path rel = hostPath.relativize(p);
					Path t = dest.resolve(rel);
					if (Files.isDirectory(p))
						Files.createDirectories(t);
					else
						Files.copy(p, t, StandardCopyOption.REPLACE_EXISTING);
				}
			}
		}
		else {
			Files.copy(hostPath, dest, StandardCopyOption.REPLACE_EXISTING);
		}
	}

	@Override
	public void copyFromSandbox(String sandboxRelativePath, Path hostTargetPath) throws Exception {
		Objects.requireNonNull(sandboxRelativePath, "sandboxRelativePath");
		Objects.requireNonNull(hostTargetPath, "hostTargetPath");
		ensureWorkspace();
		Path src = workspace.resolve(sandboxRelativePath).normalize();
		if (!src.startsWith(workspace))
			throw new IllegalArgumentException("Source escapes workspace");
		if (!Files.exists(src))
			throw new FileNotFoundException("Source not found: " + src);
		Files.createDirectories(hostTargetPath.getParent());
		if (Files.isDirectory(src)) {
			try (var walk = Files.walk(src)) {
				for (Path p : walk.collect(Collectors.toList())) {
					Path rel = src.relativize(p);
					Path t = hostTargetPath.resolve(rel);
					if (Files.isDirectory(p))
						Files.createDirectories(t);
					else
						Files.copy(p, t, StandardCopyOption.REPLACE_EXISTING);
				}
			}
		}
		else {
			Files.copy(src, hostTargetPath, StandardCopyOption.REPLACE_EXISTING);
		}
	}

	@Override
	public ExecutionResult execute(String... command) throws Exception {
		Assert.notEmpty(command, "command must not be empty");
		if (interceptor != null) {
			interceptor.beforeExecute(command);
		}
		return execute(List.of(command), spec.getDefaultTimeout(), spec.getEnvironment());
	}

	public ExecutionResult execute(List<String> command, Duration timeout, Map<String, String> envOverrides)
			throws Exception {
		long startMillis = System.currentTimeMillis();
		try {
			ensureWorkspace();
			if (!running)
				throw new SandboxException("Sandbox is not running");
			ProcessBuilder pb = new ProcessBuilder(command);
			pb.directory(workspace.toFile());
			Map<String, String> env = pb.environment();
			if (envOverrides != null)
				env.putAll(envOverrides);
			if (timeout == null)
				timeout = spec.getDefaultTimeout();
			Process process = pb.start();
			processes.add(process);
			CompletableFuture<String> outF = drainStream(process.getInputStream());
			CompletableFuture<String> errF = drainStream(process.getErrorStream());
			boolean finished = false;
			try {
				finished = process.waitFor(timeout.toMillis(), TimeUnit.MILLISECONDS);
				if (!finished) {
					process.destroyForcibly();
				}
			}
			catch (InterruptedException ie) {
				process.destroyForcibly();
				Thread.currentThread().interrupt();
				throw new SandboxException("Interrupted while waiting for process", ie);
			}
			String out = "", err = "";
			try {
				out = outF.get(1, TimeUnit.SECONDS);
			}
			catch (Exception ex) {
				out = outF.isDone() ? outF.getNow("") : "";
			}
			try {
				err = errF.get(1, TimeUnit.SECONDS);
			}
			catch (Exception ex) {
				err = errF.isDone() ? errF.getNow("") : "";
			}
			int exit = process.isAlive() ? -1 : process.exitValue();
			processes.remove(process);
			return new ExecutionResult(exit, out, err);
		}
		catch (Exception e) {
			LOG.error("execution failed {}", e);
			throw e;
		}
		finally {
			long took = System.currentTimeMillis() - startMillis;
			LOG.trace("execute took {} ms", took);
		}
	}

	private CompletableFuture<String> drainStream(InputStream is) {
		return CompletableFuture.supplyAsync(() -> {
			try (BufferedInputStream bis = new BufferedInputStream(is);
					ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
				byte[] buf = new byte[4096];
				int r;
				while ((r = bis.read(buf)) != -1)
					baos.write(buf, 0, r);
				return baos.toString(StandardCharsets.UTF_8);
			}
			catch (IOException e) {
				LOG.warn("stream drain failed {}", e);
				return "";
			}
		}, ioPool);
	}

	@Override
	public synchronized void close() throws Exception {
		try {
			stop();
		}
		finally {
			try {
				clearWorkspace();
			}
			finally {
				ioPool.shutdownNow();
			}
		}
	}

	// ----------------------------------------------------------------------------------
	// helpers
	// ----------------------------------------------------------------------------------

	private static Path createRandomSubdir(String parent) throws IOException {
		parent = !StringUtils.hasText(parent) ? System.getProperty("java.io.tmpdir") : parent;
		Path workspacePath = Paths.get(parent).toAbsolutePath().normalize();
		Files.createDirectories(workspacePath);
		return Files.createTempDirectory(workspacePath, "sandbox-");
	}

	protected void ensureWorkspace() {
		if (workspace == null)
			throw new SandboxException("Workspace not created. Call createWorkspace() or start().");
		if (!Files.exists(workspace))
			throw new SandboxException("Workspace directory missing: " + workspace);
	}

	@Override
	public void setExecutionInterceptor(ExecutionInterceptor interceptor) {
		this.interceptor = interceptor;
	}

}