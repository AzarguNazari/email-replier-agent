package com.example.emailreplieragent.common;

import dev.langchain4j.exception.ToolErrorVisibleToLlm;

public class BusinessRuleException extends RuntimeException implements ToolErrorVisibleToLlm {

	public BusinessRuleException(String message) {
		super(message);
	}

	@Override
	public String messageForLlm() {
		return getMessage();
	}
}
