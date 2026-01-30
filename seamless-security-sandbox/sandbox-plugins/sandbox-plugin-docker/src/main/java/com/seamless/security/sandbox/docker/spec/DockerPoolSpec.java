package com.seamless.security.sandbox.docker.spec;

import java.time.Duration;

import lombok.Builder;

import com.seamless.security.sandbox.core.spec.SandboxPoolSpec;

/**
 * Docker Sandbox 的池化配置规范
 *
 * <p>
 * 该配置用于指导 DockerSandboxPool 在运行期如何管理 Docker Sandbox 实例的创建、复用与淘汰。
 * </p>
 *
 * @author William Qin
 **/
@Builder
public record DockerPoolSpec(

		/**
		 * 最小保留的空闲 Sandbox 实例数。
		 *
		 * <p>
		 * 用于减少高频创建 / 销毁 Docker 容器带来的性能开销。 在系统空闲时，池会尽量维持不少于该数量的可用实例。
		 * </p>
		 */
		int minIdle,

		/**
		 * 最大可同时借出的 Sandbox 实例数。
		 *
		 * <p>
		 * 该值定义了 Docker Sandbox 的并发上限， 用于防止容器数量无限膨胀导致宿主机资源耗尽。
		 * </p>
		 */
		int maxActive,

		/**
		 * 空闲 Sandbox 实例的最大存活时间。
		 *
		 * <p>
		 * 该机制用于防止长期空闲容器导致的资源泄露。
		 * </p>
		 */
		Duration idleTimeout,

		/**
		 * Docker Sandbox 的健康检查间隔。
		 *
		 * <p>
		 * 池会周期性地对空闲或待借出的 Sandbox 执行轻量级健康检查（如进程存活、容器状态等）， 以避免将异常实例重新借出。
		 * </p>
		 */
		Duration healthCheckInterval,

		/**
		 * 是否在池初始化或扩容时进行预热。
		 *
		 * <p>
		 * 启用后，池会提前创建并启动一定数量的 Docker Sandbox 实例，使其处于可立即使用状态。
		 * </p>
		 */
		boolean preWarm

) implements SandboxPoolSpec {
	public DockerPoolSpec {
		if (minIdle <= 0)
			minIdle = 2;
		if (maxActive <= 0)
			maxActive = 5;
		if (idleTimeout == null)
			idleTimeout = Duration.ofMinutes(5);
		if (healthCheckInterval == null)
			healthCheckInterval = Duration.ofSeconds(30);
	}
}
