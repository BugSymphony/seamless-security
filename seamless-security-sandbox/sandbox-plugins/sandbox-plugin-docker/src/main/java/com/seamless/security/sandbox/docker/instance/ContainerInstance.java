package com.seamless.security.sandbox.docker.instance;

import java.nio.file.Path;

import com.seamless.security.sandbox.core.ExecutionResult;

/**
 * 容器实例
 *
 * @author William Qin
 **/
public interface ContainerInstance {

	// -------------------------------------------------------------
	// 容器信息
	// -------------------------------------------------------------

	/*
	 * 获取容器实例ID
	 *
	 * @return 容器实例ID
	 */
	String getId();

	/**
	 * 获取容器镜像名称
	 * @return 容器镜像名称
	 */
	String getImage();

	// -------------------------------------------------------------
	// 受管理的资源（生命周期）
	// -------------------------------------------------------------

	/**
	 * 启动
	 * @throws Exception 启动异常
	 */
	void start() throws Exception;

	/**
	 * 停止
	 * @throws Exception 停止异常
	 */
	void stop() throws Exception;

	/**
	 * 是否正在运行
	 * @return true 正在运行
	 */
	boolean isRunning();

	// -------------------------------------------------------------
	// 沙箱能力
	// -------------------------------------------------------------

	/**
	 * 在沙盒内执行命令。
	 * @param command 命令行 e.g. {"bash","-c","ls -la"}
	 */
	ExecutionResult execute(String... command) throws Exception;

	/**
	 * 将文件或目录从主机复制到容器中
	 * @param hostPath 绝对路径
	 * @param containerPath 容器内目标路径
	 * @throws Exception 抛出异常
	 */
	void copyToContainer(Path hostPath, String containerPath) throws Exception;

	/**
	 * 把容器里的文件或目录复制到主机。
	 * @param containerPath 容器中的绝对路径
	 * @param hostTargetPath 主机的目标路径
	 * @throws Exception 抛出异常
	 */
	void copyFromContainer(String containerPath, Path hostTargetPath) throws Exception;

}
