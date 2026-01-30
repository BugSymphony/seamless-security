package com.seamless.security.sample.audit.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.seamless.security.sample.audit.tool.DateTimeTools;

/**
 * @author William Qin
 **/
@RequestMapping("/tool")
@RestController
public class ToolController {

	private final ChatClient chatClient;

	public ToolController(ChatClient.Builder builder) {
		this.chatClient = builder
			.defaultAdvisors(MessageChatMemoryAdvisor.builder(MessageWindowChatMemory.builder().build()).build())
			.defaultAdvisors(new SimpleLoggerAdvisor())
			.build();
	}

	@GetMapping("/date")
	public String getCurrentDateTime(
			@RequestParam(name = "prompt", defaultValue = "Can you set an alarm 10 minutes from now?") String prompt) {
		return chatClient.prompt(prompt)
			.tools(new DateTimeTools())
			.advisors(a -> a.param(ChatMemory.CONVERSATION_ID, 100))
			.call()
			.content();
	}

}
