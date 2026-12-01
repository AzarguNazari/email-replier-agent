package com.example.emailreplieragent.agent;

import com.example.emailreplieragent.journal.JournalType;
import lombok.Builder;

@Builder
record AgentRequest(
		String customerNumber,
		String customerEmail,
		JournalType channel,
		String subject,
		String message
) {
}
