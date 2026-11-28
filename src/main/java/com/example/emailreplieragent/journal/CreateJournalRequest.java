package com.example.emailreplieragent.journal;

import lombok.Builder;

@Builder
record CreateJournalRequest(
		String customerNumber,
		JournalType type,
		JournalDirection direction,
		String subject,
		String content,
		String author
) {
}
