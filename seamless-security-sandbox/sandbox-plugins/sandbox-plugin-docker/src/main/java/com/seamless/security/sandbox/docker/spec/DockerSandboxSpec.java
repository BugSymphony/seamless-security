package com.seamless.security.sandbox.docker.spec;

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
 * Docker 沙箱 Spec
 *
 * <p>
 * 包含容器启动参数、资源限制、网络策略、卷映射等信息。
 * </p>
 *
 * @author William Qin
 **/
@Setter
@Getter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DockerSandboxSpec implements SandboxSpec {

	// -------------------------------------------------
	// 基础配置
	// -------------------------------------------------

	/**
	 * 沙箱名称。
	 *
	 * <p>
	 *
	 * </p>
	 */
	private String name;

	/**
	 * 是否启用命令执行拦截器。
	 *
	 * <p>
	 * 当为 true 时，Sandbox 将在命令执行时调用拦截器， 可用于执行命令前的预处理、日志记录、权限控制等。
	 * </p>
	 *
	 * <p>
	 * 当为 false 或未设置时，Sandbox 不会调用拦截器。
	 * </p>
	 */
	private boolean enableExecutionInterceptor = false;

	// -------------------------------------------------
	// 容器配置
	// -------------------------------------------------

	/**
	 * Docker 镜像名称。
	 *
	 * <p>
	 * 用于创建 Sandbox 容器的基础镜像， 可以是本地镜像或远程仓库镜像（如 registry）。
	 * </p>
	 */
	private String image;

	/**
	 * Sandbox 的工作空间目录。
	 *
	 * <p>
	 * 表示 Sandbox 内部用于执行任务、存放中间结果与运行时数据的根目录。
	 * </p>
	 */
	private String workspace;

	/**
	 * 容器启动命令。
	 *
	 * <p>
	 * 基础运行信息 该命令将覆盖 Dockerfile 中定义的 CMD， 用于指定 Sandbox 容器的初始启动行为。
	 * </p>
	 */
	private String[] cmd;

	/**
	 * 容器启动时注入的环境变量。
	 *
	 * <p>
	 * 这些变量在容器生命周期内保持不变， 适用于运行时依赖配置（如语言环境、路径等）。
	 * </p>
	 */
	private Map<String, String> env;

	/**
	 * 执行命令时使用的环境变量。
	 *
	 * <p>
	 * 该环境仅在 {@code execute(...)} 调用期间生效， 通常用于注入请求级、任务级的动态变量。
	 * </p>
	 */
	private Map<String, String> execEnv;

	/**
	 * 是否复用容器实例。
	 *
	 * <p>
	 * 当为 {@code true} 时，Sandbox 可能在多次任务执行间复用， 通常配合容器池或长生命周期 Sandbox 使用。
	 * </p>
	 *
	 * <p>
	 * 当为 {@code false} 或未设置时，容器通常在一次任务完成后销毁。
	 * </p>
	 */
	private Boolean reuse;

	/**
	 * 资源限制配置（CPU / 内存等）。
	 *
	 * <p>
	 * 用于约束 Sandbox 的资源使用边界， 防止单个任务影响宿主机稳定性。
	 * </p>
	 */
	@Builder.Default
	private ResourceSpec resource = ResourceSpec.none();

	/**
	 * 网络访问策略。
	 *
	 * <p>
	 * 用于控制 Sandbox 是否允许访问外部网络、 网络隔离方式以及安全边界。
	 * </p>
	 */
	@Builder.Default
	private NetworkSpec network = NetworkSpec.defaultNetwork();

	/**
	 * 容器卷（Volume）配置。
	 *
	 * <p>
	 * 用于定义主机与 Sandbox 之间的文件映射关系， 通常用于代码、数据或缓存共享。
	 * </p>
	 */
	@Builder.Default
	private VolumeSpec volume = VolumeSpec.empty();

	// -------------------------------------------------
	// 池化配置（生命周期与复用策略）
	// -------------------------------------------------

	/**
	 * Docker Sandbox 的池化配置。
	 *
	 * <p>
	 * 若配置存在，则该 Sandbox 支持实例池化与复用
	 * </p>
	 *
	 * <p>
	 * 若为 null，表示该 Sandbox 为一次性实例。
	 * </p>
	 */
	private DockerPoolSpec pool;

	@Override
	public SandboxType type() {
		return SandboxType.DOCKER;
	}

	@Override
	public String name() {
		return name;
	}

	@Override
	public String workspace() {
		return workspace;
	}

	@Override
	public boolean enableExecutionInterceptor() {
		return SandboxSpec.super.enableExecutionInterceptor();
	}

	@Override
	public Optional<SandboxPoolSpec> pool() {
		return Optional.ofNullable(pool);
	}

}
