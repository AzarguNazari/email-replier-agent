package com.example.emailreplieragent.journal;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
record JournalResponse(
		Long id,
		String customerNumber,
		JournalType type,
		JournalDirection direction,
		String subject,
		String content,
		String author,
		LocalDateTime date
) {
}
