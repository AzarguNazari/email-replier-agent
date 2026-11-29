package com.example.emailreplieragent.journal;

import java.time.LocalDateTime;

public record JournalSummary(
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
