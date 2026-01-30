package com.seamless.security.sandbox.docker.pool;

import java.time.Duration;
import java.time.Instant;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.seamless.security.sandbox.core.SandboxPool;
import com.seamless.security.sandbox.core.exception.SandboxException;
import com.seamless.security.sandbox.core.util.Assert;
import com.seamless.security.sandbox.core.util.StringUtils;
import com.seamless.security.sandbox.docker.DockerSandbox;
import com.seamless.security.sandbox.docker.handle.PooledSandboxHandle;
import com.seamless.security.sandbox.docker.instance.ContainerInstance;
import com.seamless.security.sandbox.docker.instance.factory.DockerContainerFactory;
import com.seamless.security.sandbox.docker.spec.DockerPoolSpec;
import com.seamless.security.sandbox.docker.spec.DockerSandboxSpec;

/**
 * Docker Sandbox Pool
 * <p>
 * 1. 管理 DockerSandbox 生命周期（创建 / 复用 / 销毁） 2. 基于 Semaphore 控制最大并发活跃实例 3. 支持 idle 回收、健康检查、预热
 * </p>
 *
 * @author William Qin
 **/
public class DockerSandboxPool implements SandboxPool<DockerSandbox> {

	// ---------------- Constants ------------------

	private static final Logger logger = LoggerFactory.getLogger(DockerSandboxPool.class);

	private static final Supplier<ScheduledExecutorService> DEFAULT_SCHEDULER = () -> {
		ThreadFactory tf = r -> {
			Thread t = new Thread(r);
			t.setName("docker-pool-" + UUID.randomUUID().toString().substring(0, 6) + "-" + t.getId());
			return t;
		};
		return Executors.newScheduledThreadPool(2, tf);
	};

	private static final String[] DEFAULT_HEALTH_COMMAND = { "sh", "-c", "echo ok" };

	// ---------------- Pool Configuration ------------------

	private final String name;

	private final DockerSandboxSpec spec;

	private final DockerContainerFactory factory;

	private final int minIdle;

	private final int maxActive;

	private final Duration idleTimeout;

	private final Duration healthCheckInterval;

	private final boolean preWarm;

	// ---------------- Runtime ------------------

	/**
	 * 空闲实例队列（可复用）
	 */
	private final BlockingQueue<PooledInstance> idleQueue;

	/**
	 * 已借出实例
	 */
	private final ConcurrentMap<String, PooledInstance> activeMap = new ConcurrentHashMap<>();

	/**
	 * 并发控制：限制同时活跃实例数
	 */
	private final Semaphore activePermits;

	/**
	 * 定时任务调度器
	 */
	private final ScheduledExecutorService scheduler;

	// ---------------- Stats ------------------

	private final AtomicInteger totalCreated = new AtomicInteger();

	private final AtomicInteger totalDestroyed = new AtomicInteger();

	// ---------------- Constructors ------------------

	public DockerSandboxPool(String name, DockerSandboxSpec spec, DockerContainerFactory factory) {
		this(name, spec, factory, DEFAULT_SCHEDULER.get(), true);
	}

	public DockerSandboxPool(String name, DockerSandboxSpec spec, DockerContainerFactory factory,
			ScheduledExecutorService scheduler, boolean enableMaintenance) {

		Assert.notNull(spec, "DockerSandboxSpec must not be null");
		Assert.notNull(spec.getPool(), "PoolSpec must not be null");
		Assert.notNull(factory, "DockerContainerFactory must not be null");

		this.name = StringUtils.hasText(name) ? name
				: spec.getImage() + "-" + UUID.randomUUID().toString().substring(0, 6);

		this.spec = spec;
		this.factory = factory;
		this.scheduler = scheduler != null ? scheduler : DEFAULT_SCHEDULER.get();

		DockerPoolSpec pool = spec.getPool();
		this.minIdle = pool.minIdle();
		this.maxActive = pool.maxActive();
		this.idleTimeout = pool.idleTimeout();
		this.healthCheckInterval = pool.healthCheckInterval();
		this.preWarm = pool.preWarm();

		this.idleQueue = new LinkedBlockingQueue<>(maxActive);
		this.activePermits = new Semaphore(maxActive);

		if (preWarm) {
			preWarmInternal();
		}
		if (enableMaintenance) {
			startMaintenanceTasks();
		}
	}

	// -------------------------------------------------------------------------
	// SandboxPool API
	// -------------------------------------------------------------------------

	@Override
	public DockerSandbox acquire() throws SandboxException, InterruptedException {
		try {
			return acquire(Duration.ZERO);
		}
		catch (TimeoutException e) {
			throw new SandboxException(e);
		}
	}

	@Override
	public DockerSandbox acquire(Duration timeout) throws SandboxException, TimeoutException, InterruptedException {

		ContainerInstance instance = borrowInternal(timeout.toMillis());
		return new DockerSandbox(spec, instance, new PooledSandboxHandle(this, instance));
	}

	@Override
	public void release(DockerSandbox sandbox) {
		Assert.notNull(sandbox, "Sandbox must not be null");
		Assert.notNull(sandbox.getInstance(), "Instance must not be null");
		releaseInternal(sandbox.getInstance().getId());
	}

	@Override
	public void destroy(DockerSandbox sandbox) {
		Assert.notNull(sandbox, "Sandbox must not be null");
		Assert.notNull(sandbox.getInstance(), "Instance must not be null");
		destroyInternal(sandbox.getInstance().getId());
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public void close() {
		shutdown();
	}

	// -------------------------------------------------------------------------
	// Borrow / Return Core Logic
	// -------------------------------------------------------------------------

	/**
	 * 借用实例
	 * <p>
	 * 流程： 1. 获取并发许可 2. 尝试复用 idle 3. 尝试创建新实例 4. 等待 idle（超时）
	 * @param timeoutMs 超时时间
	 * @return 实例
	 * @throws InterruptedException 中断异常
	 * @throws TimeoutException 超时异常
	 */
	public ContainerInstance borrowInternal(long timeoutMs) throws InterruptedException, TimeoutException {

		long deadline = timeoutMs > 0 ? System.currentTimeMillis() + timeoutMs : Long.MAX_VALUE;

		if (!tryAcquirePermit(deadline)) {
			throw new TimeoutException("Timeout acquiring permit for pool " + name);
		}

		try {
			PooledInstance inst = pollIdle();
			if (inst != null) {
				return activate(inst);
			}

			PooledInstance created = tryCreate();
			if (created != null) {
				return activate(created);
			}

			long remain = deadline - System.currentTimeMillis();
			if (remain <= 0) {
				throw new TimeoutException("Timeout borrowing instance from pool " + name);
			}

			PooledInstance waited = idleQueue.poll(remain, TimeUnit.MILLISECONDS);
			if (waited == null) {
				throw new TimeoutException("Timeout borrowing instance from pool " + name);
			}

			return activate(waited);
		}
		catch (Exception e) {
			activePermits.release();
			throw e;
		}
	}

	public void releaseInternal(String id) {

		Assert.notNull(id, "id must not be null");

		PooledInstance inst = activeMap.remove(id);
		if (inst == null) {
			return;
		}
		try {
			inst.markReturned();

			// 归还时如果实例已经被标记销毁或校验失败，则销毁并补充空闲
			if (inst.isDestroyed() || !isHealthy(inst)) {
				destroyAsync(inst);
				ensureMinIdleAsync();
				return;
			}

			if (!idleQueue.offer(inst)) {
				destroyAsync(inst);
			}
		}
		finally {
			activePermits.release();
		}
	}

	// -------------------------------------------------------------------------
	// Instance Lifecycle
	// -------------------------------------------------------------------------

	private ContainerInstance activate(PooledInstance inst) {
		activeMap.put(inst.getId(), inst);
		inst.markBorrowed();
		return inst.getDelegate();
	}

	private PooledInstance pollIdle() {
		PooledInstance inst = idleQueue.poll();
		if (inst != null && !isHealthy(inst)) {
			destroyAsync(inst);
			return null;
		}
		return inst;
	}

	private PooledInstance tryCreate() {
		try {
			PooledInstance inst = createInstance();
			return inst;
		}
		catch (Exception e) {
			logger.warn("[{}] create instance failed: {}", name, e.toString());
			return null;
		}
	}

	private PooledInstance createInstance() throws Exception {
		ContainerInstance inst = factory.createInstance(spec);
		totalCreated.incrementAndGet();
		return new PooledInstance(inst);
	}

	// -------------------------------------------------------------------------
	// Maintenance
	// -------------------------------------------------------------------------

	private void startMaintenanceTasks() {
		// 健康检测
		scheduler.scheduleAtFixedRate(this::healthCheckTask, healthCheckInterval.toMillis(),
				healthCheckInterval.toMillis(), TimeUnit.MILLISECONDS);
		// 闲置检测
		scheduler.scheduleAtFixedRate(this::evictIdleTask, idleTimeout.toMillis(), idleTimeout.toMillis(),
				TimeUnit.MILLISECONDS);
	}

	private void preWarmInternal() {
		int need = Math.min(minIdle, maxActive);
		for (int i = 0; i < need; i++) {
			try {
				idleQueue.offer(createInstance());
			}
			catch (Exception e) {
				logger.warn("[{}] preWarm failed: {}", name, e.toString());
			}
		}
	}

	/**
	 * 闲置检测，空闲回收
	 * <p>
	 * 如果 idle 超过 minIdle，并且 lastUsed 超过 idleTimeout，则回收。
	 * </p>
	 */
	private void evictIdleTask() {
		int excess = idleQueue.size() - minIdle;
		if (excess <= 0) {
			return;
		}

		Instant now = Instant.now();
		for (Iterator<PooledInstance> it = idleQueue.iterator(); it.hasNext() && excess > 0;) {

			PooledInstance inst = it.next();
			if (Duration.between(inst.getLastUsed(), now).compareTo(idleTimeout) > 0) {
				it.remove();
				destroyAsync(inst);
				excess--;
			}
		}
	}

	/**
	 * 健康检测，销毁
	 * <p>
	 * 如果实例被标记销毁或校验失败，则销毁。
	 * </p>
	 */
	private void healthCheckTask() {
		for (PooledInstance inst : idleQueue) {
			if (!isHealthy(inst)) {
				idleQueue.remove(inst);
				destroyAsync(inst);
			}
		}
		ensureMinIdleAsync();
	}

	/**
	 * 确保最小闲置数，异步补足
	 */
	private void ensureMinIdleAsync() {
		scheduler.execute(() -> {
			int need = minIdle - idleQueue.size();
			for (int i = 0; i < need; i++) {
				try {
					idleQueue.offer(createInstance());
				}
				catch (Exception ignored) {
				}
			}
		});
	}

	// -------------------------------------------------------------------------
	// Destroy
	// -------------------------------------------------------------------------

	public void destroyInternal(String id) {
		PooledInstance inst = activeMap.remove(id);
		if (inst != null) {
			destroyAsync(inst);
		}
	}

	private void destroyAsync(PooledInstance inst) {
		scheduler.execute(() -> destroy(inst));
	}

	private void destroy(PooledInstance inst) {
		if (inst == null) {
			return;
		}
		inst.destroy();
		totalDestroyed.incrementAndGet();
	}

	// -------------------------------------------------------------------------
	// Helpers
	// -------------------------------------------------------------------------

	private boolean tryAcquirePermit(long deadline) throws InterruptedException {
		if (deadline == Long.MAX_VALUE) {
			return activePermits.tryAcquire();
		}
		long wait = deadline - System.currentTimeMillis();
		return wait > 0 && activePermits.tryAcquire(wait, TimeUnit.MILLISECONDS);
	}

	private boolean isHealthy(PooledInstance inst) {
		try {
			return inst.simpleHealthCheck(DEFAULT_HEALTH_COMMAND);
		}
		catch (Exception e) {
			return false;
		}
	}

	// -------------------------------------------------------------------------
	// Stats / Shutdown
	// -------------------------------------------------------------------------

	public int totalActive() {
		return activeMap.size();
	}

	public int totalIdle() {
		return idleQueue.size();
	}

	public int total() {
		return Math.max(0, totalCreated.get() - totalDestroyed.get());
	}

	public Map<String, Integer> status() {
		return Map.of("active", totalActive(), "idle", totalIdle(), "total", total());
	}

	public void shutdown() {
		activeMap.values().forEach(this::destroy);
		idleQueue.forEach(this::destroy);
		scheduler.shutdownNow();
	}

}
