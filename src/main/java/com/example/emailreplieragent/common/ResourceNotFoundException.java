package com.example.emailreplieragent.common;

import dev.langchain4j.exception.ToolErrorVisibleToLlm;

public class ResourceNotFoundException extends RuntimeException implements ToolErrorVisibleToLlm {

	public ResourceNotFoundException(String message) {
		super(message);
	}

	@Override
	public String messageForLlm() {
		return getMessage();
	}
}
