package com.example.emailreplieragent.agent.tools;

import com.example.emailreplieragent.journal.JournalDirection;
import com.example.emailreplieragent.journal.JournalOperations;
import com.example.emailreplieragent.journal.JournalSummary;
import com.example.emailreplieragent.journal.JournalType;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class JournalTools {

	private static final String SUPPORT_AGENT_EMAIL = "support-agent@broker-example.com";
	private static final String SUPPORT_AGENT_AUTHOR = "support-agent";

	private final JournalOperations journalOperations;

	@Tool("""
	Get communication and internal audit journal entries for a customer,
	optionally filtered by type (EMAIL, PHONE, CHAT, SMS, NOTE).
	""")
	public List<JournalSummary> getCustomerJournals(
			@P("The unique customer number, for example CUST-1001") String customerNumber,
			@P(value = "Optional journal type filter: EMAIL, PHONE, CHAT, SMS, or NOTE", required = false) JournalType type
	) {
		log.info("Tool call: getCustomerJournals(customerNumber={}, type={})", customerNumber, type);
		return journalOperations.getCustomerJournals(customerNumber, type);
	}

	@Tool("Record an outbound reply (EMAIL, CHAT, SMS, or PHONE) sent to the customer in the journal.")
	public JournalSummary logCustomerReply(
		@P("The unique customer number, for example CUST-1001") String customerNumber,
		@P("Communication channel: EMAIL, CHAT, SMS, or PHONE") JournalType type,
		@P("Subject or topic of the reply") String subject,
		@P("Full body of the reply sent to the customer") String content
	) {
		log.info("Tool call: logCustomerReply(customerNumber={}, type={}, subject={})", customerNumber, type, subject);
		return journalOperations.recordEntry(
				customerNumber,
				type,
				JournalDirection.OUTBOUND,
				subject,
				content,
				SUPPORT_AGENT_EMAIL
		);
	}

	@Tool("Record an internal support note in the customer's journal for audit or escalation.")
	public JournalSummary logInternalNote(
		@P("The unique customer number, for example CUST-1001") String customerNumber,
		@P("Short subject describing the internal note") String subject,
		@P("Detailed internal note content") String content
	) {
		log.info("Tool call: logInternalNote(customerNumber={}, subject={})", customerNumber, subject);
		return journalOperations.recordEntry(
				customerNumber,
				JournalType.NOTE,
				JournalDirection.INTERNAL,
				subject,
				content,
				SUPPORT_AGENT_AUTHOR
		);
	}
}
