package com.example.emailreplieragent.journal;

import lombok.Builder;

@Builder
public record CreateJournalRequest(
		String customerNumber,
		JournalType type,
		String content,
		String author
) {
}
