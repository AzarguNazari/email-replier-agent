package com.example.emailreplieragent.journal;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
public record JournalResponse(
		Long id,
		String customerNumber,
		JournalType type,
		String content,
		String author,
		LocalDateTime date
) {
}
