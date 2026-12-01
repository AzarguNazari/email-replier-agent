package com.example.emailreplieragent.agent;

import dev.langchain4j.service.tool.ToolArgumentsErrorHandler;
import dev.langchain4j.service.tool.ToolExecutionErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class AgentConfiguration {

	@Bean
	ToolArgumentsErrorHandler toolArgumentsErrorHandler() {
		return ToolArgumentsErrorHandler.sendExceptionMessageToLlm();
	}

	@Bean
	ToolExecutionErrorHandler toolExecutionErrorHandler() {
		return ToolExecutionErrorHandler.failInvocationUnlessVisibleToLlm();
	}
}
