package com.example.emailreplieragent.journal;

import com.example.emailreplieragent.common.BrokerActivityEvent;
import com.example.emailreplieragent.customer.CustomerOperations;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class JournalService {

	private final JournalRepository journalRepository;
	private final CustomerOperations customerOperations;

	@Transactional
	JournalResponse save(CreateJournalRequest request) {
		validateRequest(request);
		customerOperations.getRequiredCustomer(request.customerNumber());
		Journal.JournalBuilder builder = Journal.builder()
				.customerNumber(request.customerNumber())
				.type(request.type())
				.subject(request.subject())
				.content(request.content())
				.author(request.author());
		if (request.direction() != null) {
			builder.direction(request.direction());
		} else if (request.type() == JournalType.NOTE) {
			builder.direction(JournalDirection.INTERNAL);
		}
		return toResponse(journalRepository.save(builder.build()));
	}

	@EventListener
	@Transactional
	void onBrokerActivity(BrokerActivityEvent event) {
		Journal journal = Journal.builder()
				.customerNumber(event.customerNumber())
				.type(JournalType.NOTE)
				.direction(JournalDirection.INTERNAL)
				.subject(event.subject())
				.content(event.content())
				.author(event.author())
				.build();
		journalRepository.save(journal);
	}

	@Transactional(readOnly = true)
	List<JournalResponse> getByCustomerNumber(String customerNumber, JournalType type) {
		customerOperations.getRequiredCustomer(customerNumber);
		List<Journal> journals = type == null
				? journalRepository.findByCustomerNumberOrderByDateDesc(customerNumber)
				: journalRepository.findByCustomerNumberAndTypeOrderByDateDesc(customerNumber, type);
		return journals.stream()
				.map(this::toResponse)
				.toList();
	}

	private void validateRequest(CreateJournalRequest request) {
		if (request == null) {
			throw new IllegalArgumentException("Request body is required");
		}
		if (request.customerNumber() == null || request.customerNumber().isBlank()) {
			throw new IllegalArgumentException("customerNumber is required");
		}
		if (request.type() == null) {
			throw new IllegalArgumentException("type is required");
		}
		if (request.content() == null || request.content().isBlank()) {
			throw new IllegalArgumentException("content is required");
		}
		if (request.author() == null || request.author().isBlank()) {
			throw new IllegalArgumentException("author is required");
		}
	}

	private JournalResponse toResponse(Journal journal) {
		return JournalResponse.builder()
				.id(journal.getId())
				.customerNumber(journal.getCustomerNumber())
				.type(journal.getType())
				.direction(journal.getDirection())
				.subject(journal.getSubject())
				.content(journal.getContent())
				.author(journal.getAuthor())
				.date(journal.getDate())
				.build();
	}
}
