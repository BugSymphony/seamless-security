package com.seamless.security.sandbox.core;

import java.nio.file.Path;

/**
 * Sandbox 抽象接口
 *
 * <p>
 * Sandbox 表示一个受控、隔离的执行环境，用于在受限条件下 执行命令、处理文件以及管理运行时数据。
 * </p>
 *
 * @author William Qin
 **/
public interface Sandbox extends AutoCloseable {

	// -------------------------------------------------------------
	// 受管理的资源（生命周期）
	// -------------------------------------------------------------

	/**
	 * 启动 Sandbox。
	 *
	 * <p>
	 * 调用该方法后，Sandbox 应进入可用状态， 能够接受命令执行、文件操作等请求。
	 * </p>
	 * @throws Exception 启动异常
	 */
	void start() throws Exception;

	/**
	 * 停止 Sandbox。
	 *
	 * <p>
	 * 停止表示 Sandbox 不再对外提供执行能力， 但相关资源尚未完全释放，可用于受控关闭或回收。
	 * </p>
	 * @throws Exception 停止异常
	 */
	void stop() throws Exception;

	/**
	 * 关闭 Sandbox 并释放其占用的所有资源。
	 *
	 * <p>
	 * 该方法用于最终释放 Sandbox， 调用后 Sandbox 不应再被使用。
	 * </p>
	 * @throws Exception 关闭异常
	 */
	@Override
	void close() throws Exception;

	/**
	 * 判断 Sandbox 当前是否处于运行状态。
	 * @return true 正在运行
	 */
	boolean isRunning();

	// -------------------------------------------------------------
	// 沙箱能力
	// -------------------------------------------------------------

	/**
	 * 在 Sandbox 内执行命令。
	 *
	 * <p>
	 * 命令以参数数组形式传入，避免 shell 注入风险， 具体执行方式由实现决定。
	 * </p>
	 * @param command 命令行 e.g. {"bash","-c","ls -la"}
	 */
	ExecutionResult execute(String... command) throws Exception;

	/**
	 * 将主机上的文件或目录复制到 Sandbox 内。
	 * @param hostPath 绝对路径
	 * @param containerPath 沙盒内目标路径
	 * @throws Exception 抛出异常
	 */
	void copyToSandbox(Path hostPath, String containerPath) throws Exception;

	/**
	 * 将 Sandbox 内的文件或目录复制到主机。
	 * @param containerPath 沙盒中的绝对路径
	 * @param hostTargetPath 主机的目标路径
	 * @throws Exception 抛出异常
	 */
	void copyFromSandbox(String containerPath, Path hostTargetPath) throws Exception;

	// -------------------------------------------------------------
	// 隔离与工作空间管理
	// -------------------------------------------------------------

	/**
	 * 在 Sandbox 内创建一个新的工作空间目录。
	 * <p>
	 * 工作空间用于存放本次执行过程中产生的临时文件、 中间结果或运行时数据，并与其他执行相互隔离。
	 * </p>
	 * @return 工作空间目录的绝对路径
	 * @throws Exception 抛出异常
	 */
	String createWorkspace() throws Exception;

	/**
	 * 清理并删除 Sandbox 内的工作空间。
	 * <p>
	 * 调用该方法后，与当前 Sandbox 执行相关的 临时数据应被彻底移除。
	 * </p>
	 * @throws Exception 抛出异常
	 */
	void clearWorkspace() throws Exception;

}
