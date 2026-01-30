package com.seamless.security.sandbox.core.interceptor;

import java.nio.file.Paths;
import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;

import com.seamless.security.sandbox.core.exception.SandboxException;
import com.seamless.security.sandbox.core.util.Assert;

/**
 * 默认的命令执行拦截器
 *
 * @author William Qin
 **/
public class DefaultExecutionInterceptor implements ExecutionInterceptor {

	private Set<String> deny;

	public DefaultExecutionInterceptor(Collection<String> denyList) {
		Assert.notEmpty(denyList, "denyList must not be empty");
		deny = denyList.stream().collect(Collectors.toSet());
	}

	@Override
	public void beforeExecute(String[] command) throws SandboxException {
		Assert.notEmpty(command, "command must not be empty");

		if (deny == null || deny.isEmpty())
			return;

		String rawCmd = command[0]; // 第一个元素
		String cmdName = Paths.get(rawCmd).getFileName().toString();

		// 如果是 bash -c / sh -c / python -c 这种带子命令的，需要额外解析实际执行命令
		if ((cmdName.equals("bash") || cmdName.equals("sh") || cmdName.equals("python") || cmdName.equals("python3"))
				&& command.length > 2 && command[1].equals("-c")) {
			String cCmd = command[2].trim();
			// 提取第一个单词作为真正执行的命令
			if (!cCmd.isEmpty()) {
				String firstWord = cCmd.split("\\s+")[0];
				cmdName = firstWord; // 使用实际执行命令
			}
		}

		String finalCmdName = cmdName;
		boolean denyMatch = deny.stream()
			.anyMatch(d -> d.equals(finalCmdName) // 完全匹配
					|| rawCmd.equals(d) // 包含全路径的完全匹配
					|| finalCmdName.startsWith(d)); // 前缀匹配

		if (denyMatch) {
			throw new SandboxException(
					"Command not allowed: '" + rawCmd + "' (normalized: '" + cmdName + "'), deny = " + deny);
		}
	}

}
