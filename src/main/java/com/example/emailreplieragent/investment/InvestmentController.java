package com.example.emailreplieragent.investment;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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
	ResponseEntity<InvestmentResponse> create(@RequestBody CreateInvestmentRequest request) {
		InvestmentResponse saved = investmentService.save(request);
		return ResponseEntity.created(URI.create("/api/investments/" + saved.id()))
				.body(saved);
	}

	@GetMapping("/{id}")
	ResponseEntity<InvestmentResponse> getById(@PathVariable Long id) {
		return investmentService.getById(id)
				.map(ResponseEntity::ok)
				.orElseGet(() -> ResponseEntity.<InvestmentResponse>notFound().build());
	}

	@GetMapping("/customer/{customerNumber}")
	ResponseEntity<List<InvestmentResponse>> getByCustomerNumber(@PathVariable String customerNumber) {
		return ResponseEntity.ok(investmentService.getByCustomerNumber(customerNumber));
	}

	@GetMapping("/customer/{customerNumber}/portfolio")
	ResponseEntity<PortfolioResponse> getPortfolio(@PathVariable String customerNumber) {
		return ResponseEntity.ok(investmentService.getPortfolio(customerNumber));
	}

	@PatchMapping("/symbol/{symbol}/price")
	ResponseEntity<List<InvestmentResponse>> updateMarketPrice(
			@PathVariable String symbol,
			@RequestBody UpdateMarketPriceRequest request
	) {
		return ResponseEntity.ok(investmentService.updateMarketPrice(symbol, request));
	}
}
