package com.example.emailreplieragent.agent;

import com.example.emailreplieragent.journal.JournalType;

record AgentRequest(
		String customerNumber,
		String customerEmail,
		JournalType channel,
		String subject,
		String message
) {
}
