package com.seamless.security.audit;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeoutException;
import java.util.stream.Collectors;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;

import com.seamless.security.audit.model.AuditChatResponse;
import com.seamless.security.audit.model.AuditMessage;
import com.seamless.security.audit.model.AuditPrompt;
import com.seamless.security.audit.model.AuditUsage;

/**
 * @author William Qin
 **/
public class AuditEventSupport {

	public static AuditEvent.Status getStatus(Throwable throwable) {
		if (throwable == null) {
			return AuditEvent.Status.SUCCESS;
		}

		if (throwable instanceof TimeoutException) {
			return AuditEvent.Status.TIMEOUT;
		}

		if (throwable instanceof InterruptedException) {
			return AuditEvent.Status.BLOCKED;
		}

		return AuditEvent.Status.ERROR;
	}

	public static Optional<AuditPrompt> toAuditPrompt(Prompt prompt) {
		return Optional.ofNullable(prompt.getInstructions())
			.map(messages -> messages.stream().map(AuditEventSupport::toAuditMessage).collect(Collectors.toList()))
			.map(auditMessages -> new AuditPrompt(auditMessages, null));
	}

	public static Optional<AuditChatResponse> toAuditChatResponse(ChatResponse response) {
		return Optional.ofNullable(response)
			.map(r -> new AuditChatResponse(toAuditMessages(r.getResults()), toOutputText(r.getResult())));
	}

	public static List<AuditMessage> toAuditMessages(List<Generation> results) {
		return Optional.ofNullable(results)
			.map(list -> list.stream()
				.map(Generation::getOutput)
				.map(AuditEventSupport::toAuditMessage)
				.collect(Collectors.toList()))
			.orElse(null);
	}

	public static String toOutputText(Generation generation) {
		return Optional.ofNullable(generation).map(Generation::getOutput).map(AssistantMessage::getText).orElse(null);
	}

	public static AuditMessage toAuditMessage(Message message) {
		if (message == null) {
			return null;
		}
		return new AuditMessage(message.getMessageType().getValue(), message.getText());
	}

	public static AuditUsage toAuditUsage(Usage usage) {
		if (usage == null) {
			return new AuditUsage(0, 0, 0);
		}
		return new AuditUsage(usage.getPromptTokens(), usage.getCompletionTokens(), usage.getTotalTokens());
	}

}
