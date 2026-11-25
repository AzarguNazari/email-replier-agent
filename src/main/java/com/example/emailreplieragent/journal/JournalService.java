package com.example.emailreplieragent.journal;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class JournalService {

	private final JournalRepository journalRepository;

	public JournalResponse save(CreateJournalRequest request) {
		Journal journal = Journal.builder()
				.customerNumber(request.customerNumber())
				.type(request.type())
				.content(request.content())
				.author(request.author())
				.build();
		return toResponse(journalRepository.save(journal));
	}

	public List<JournalResponse> getByCustomerNumber(String customerNumber) {
		return journalRepository.findByCustomerNumber(customerNumber).stream()
				.map(this::toResponse)
				.toList();
	}

	private JournalResponse toResponse(Journal journal) {
		return JournalResponse.builder()
				.id(journal.getId())
				.customerNumber(journal.getCustomerNumber())
				.type(journal.getType())
				.content(journal.getContent())
				.author(journal.getAuthor())
				.date(journal.getDate())
				.build();
	}
}
