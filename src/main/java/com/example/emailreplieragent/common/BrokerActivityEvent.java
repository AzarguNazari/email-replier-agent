package com.example.emailreplieragent.common;

public record BrokerActivityEvent(
		String customerNumber,
		String subject,
		String content,
		String author
) {
}
