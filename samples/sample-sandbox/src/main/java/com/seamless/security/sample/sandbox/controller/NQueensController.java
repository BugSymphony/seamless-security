package com.seamless.security.sample.sandbox.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.seamless.security.sample.sandbox.service.NQueensCodeService;
import com.seamless.security.sample.sandbox.tool.NQueensCodeTool;

/**
 * @author William Qin
 **/
@RequestMapping("/nqueens")
@RestController
public class NQueensController {

	private final NQueensCodeService queensCodeService;

	private final ChatClient chatClient;

	public NQueensController(NQueensCodeService queensCodeService, ChatClient.Builder builder,
			NQueensCodeTool codeTool) {
		this.queensCodeService = queensCodeService;
		this.chatClient = builder.defaultTools(codeTool).defaultSystem("""
				你是一个用于求解 N 皇后问题的助手。

				你必须严格按照以下步骤执行：
				1. 使用“生成用于求解 N 皇后问题的 Python 程序代码”的工具生成代码。
				2. 使用“在受限的沙箱环境中执行 N 皇后 Python 程序”的工具执行该代码。
				3. 仅返回程序的执行结果，不要返回代码，也不要输出任何解释性文本。
				""").build();
	}

	@GetMapping("/code")
	public String solve1(@RequestParam(name = "n", defaultValue = "4") int n) throws Exception {
		return queensCodeService.execute(queensCodeService.generateCode(n), n);
	}

	@GetMapping("/ai")
	public String solve2(@RequestParam(name = "n", defaultValue = "4") int n) {

		return chatClient.prompt().user("请计算 n = " + n + " 的 N 皇后问题。").call().content();
	}

}