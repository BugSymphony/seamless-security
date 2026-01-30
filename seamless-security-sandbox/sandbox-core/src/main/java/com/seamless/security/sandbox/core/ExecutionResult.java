package com.seamless.security.sandbox.core;

/**
 * 命令执行结果
 *
 * @author William Qin
 **/
public record ExecutionResult(
		/**
		 * 退出码
		 */
		int exitCode,
		/**
		 * 标准输出
		 */
		String stdout, /**
						 * 错误输出
						 */
		String stderr) {

	public static ExecutionResult success(String stdout) {
		return new ExecutionResult(0, stdout, "");
	}

	public static ExecutionResult failure(String stderr) {
		return new ExecutionResult(-1, "", stderr);
	}

	public static ExecutionResult of(int exitCode, String stdout, String stderr) {
		return new ExecutionResult(exitCode, stdout, stderr);
	}

	public boolean isSuccess() {
		return exitCode == 0;
	}

}
