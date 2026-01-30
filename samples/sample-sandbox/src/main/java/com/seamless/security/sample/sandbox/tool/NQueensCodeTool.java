package com.seamless.security.sample.sandbox.tool;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.seamless.security.sample.sandbox.service.NQueensCodeService;

/**
 * @author William Qin
 **/
@Component
public class NQueensCodeTool {

	@Autowired
	private NQueensCodeService toolService;

	@Tool(description = "生成用于求解 N 皇后问题的 Python 程序代码。")
	public String generateCode(@ToolParam(description = "棋盘大小 n（正整数）") int n) {

		return toolService.generateCode(n);
	}

	@Tool(description = "在受限的沙箱环境中执行 N 皇后 Python 程序，并返回执行结果。")
	public String execute(@ToolParam(description = "用于求解 N 皇后问题的 Python 源代码") String code,
			@ToolParam(description = "棋盘大小 n（正整数）") int n) throws Exception {

		return toolService.execute(code, n);
	}

}
