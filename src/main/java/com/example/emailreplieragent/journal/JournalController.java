package com.example.emailreplieragent.journal;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/journals")
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class JournalController {

	private final JournalService journalService;

	@PostMapping
	ResponseEntity<JournalResponse> create(@RequestBody CreateJournalRequest request) {
		JournalResponse saved = journalService.save(request);
		return ResponseEntity.created(URI.create("/api/journals/" + saved.id()))
				.body(saved);
	}

	@GetMapping("/customer/{customerNumber}")
	ResponseEntity<List<JournalResponse>> getByCustomerNumber(
			@PathVariable String customerNumber,
			@RequestParam(required = false) JournalType type
	) {
		return ResponseEntity.ok(journalService.getByCustomerNumber(customerNumber, type));
	}
}
