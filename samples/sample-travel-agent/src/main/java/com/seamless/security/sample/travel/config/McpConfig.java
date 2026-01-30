package com.seamless.security.sample.travel.config;

import java.time.Duration;
import java.util.Collections;
import java.util.List;

import io.modelcontextprotocol.client.transport.HttpClientSseClientTransport;
import io.modelcontextprotocol.spec.McpClientTransport;
import jakarta.annotation.PostConstruct;
import org.springframework.ai.mcp.client.common.autoconfigure.NamedClientMcpTransport;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.seamless.security.sandbox.core.util.Assert;

/**
 * @author William Qin
 **/
@Configuration
public class McpConfig {

	@Value("${amap.api-key}")
	private String mcpApiKey;

	@PostConstruct
	void postConstruct() {
		Assert.hasText(mcpApiKey, "MCP API Key cannot be empty");
	}

	// @Bean
	public List<NamedClientMcpTransport> mcpClientTransport() {
		McpClientTransport transport = HttpClientSseClientTransport.builder("https://mcp.amap.com")
			.sseEndpoint("/sse?key=" + mcpApiKey)
			.build();

		return Collections.singletonList(new NamedClientMcpTransport("amap", transport));
	}

}