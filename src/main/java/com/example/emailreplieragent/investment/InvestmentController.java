package com.example.emailreplieragent.investment;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/investments")
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class InvestmentController {

	private final InvestmentService investmentService;

	@PostMapping
	public ResponseEntity<InvestmentResponse> create(@RequestBody CreateInvestmentRequest request) {
		InvestmentResponse saved = investmentService.save(request);
		return ResponseEntity.created(URI.create("/api/investments/" + saved.id()))
				.body(saved);
	}

	@GetMapping("/{id}")
	public ResponseEntity<InvestmentResponse> getById(@PathVariable Long id) {
		return investmentService.getById(id)
				.map(ResponseEntity::ok)
				.orElseGet(() -> ResponseEntity.<InvestmentResponse>notFound().build());
	}

	@GetMapping("/customer/{customerId}")
	public ResponseEntity<List<InvestmentResponse>> getByCustomerId(@PathVariable Long customerId) {
		return ResponseEntity.ok(investmentService.getByCustomerId(customerId));
	}
}
