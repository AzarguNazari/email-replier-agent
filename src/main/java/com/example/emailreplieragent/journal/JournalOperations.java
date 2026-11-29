package com.example.emailreplieragent.journal;

import java.util.List;

public interface JournalOperations {

	List<JournalSummary> getCustomerJournals(String customerNumber, JournalType type);

	JournalSummary recordEntry(
			String customerNumber,
			JournalType type,
			JournalDirection direction,
			String subject,
			String content,
			String author
	);
}
