package com.example.emailreplieragent.agent;

import com.example.emailreplieragent.customer.CustomerOperations;
import com.example.emailreplieragent.customer.CustomerSummary;
import com.example.emailreplieragent.journal.JournalType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class AgentService {

	private final CustomerSupportAgent customerSupportAgent;
	private final CustomerOperations customerOperations;

	AgentResponse handleInquiry(AgentRequest request) {
		if (request == null || request.message() == null || request.message().isBlank()) {
			throw new IllegalArgumentException("message is required");
		}
		String resolvedCustomerNumber = resolveCustomerNumber(request);
		JournalType channel = request.channel() != null ? request.channel() : JournalType.EMAIL;
		String subject = request.subject() != null && !request.subject().isBlank()
				? request.subject().trim()
				: "Customer Inquiry";

		String prompt = buildPrompt(resolvedCustomerNumber, request.customerEmail(), channel, subject, request.message().trim());
		String reply = customerSupportAgent.handleCustomerInquiry(prompt);
		return AgentResponse.builder()
				.customerNumber(resolvedCustomerNumber)
				.reply(reply)
				.build();
	}

	private String resolveCustomerNumber(AgentRequest request) {
		if (request.customerNumber() != null && !request.customerNumber().isBlank()) {
			return request.customerNumber().trim();
		}
		if (request.customerEmail() != null && !request.customerEmail().isBlank()) {
			return customerOperations.findByEmail(request.customerEmail().trim())
					.map(CustomerSummary::customerNumber)
					.orElse(null);
		}
		return null;
	}

	private String buildPrompt(
			String customerNumber,
			String customerEmail,
			JournalType channel,
			String subject,
			String message
	) {
		StringBuilder sb = new StringBuilder();
		if (customerNumber != null) {
			sb.append("Customer Number: ").append(customerNumber).append('\n');
		}
		if (customerEmail != null && !customerEmail.isBlank()) {
			sb.append("Customer Email: ").append(customerEmail.trim()).append('\n');
		}
		sb.append("Channel: ").append(channel).append('\n');
		sb.append("Subject: ").append(subject).append('\n');
		sb.append("Message: ").append(message);
		return sb.toString();
	}
}
