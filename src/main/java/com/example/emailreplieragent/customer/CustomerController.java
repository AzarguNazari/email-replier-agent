package com.example.emailreplieragent.customer;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class CustomerController {

	private final CustomerService customerService;

	@PostMapping
	ResponseEntity<CustomerResponse> create(@RequestBody CreateCustomerRequest request) {
		CustomerResponse saved = customerService.save(request);
		return ResponseEntity.created(URI.create("/api/customers/" + saved.customerNumber()))
				.body(saved);
	}

	@GetMapping
	ResponseEntity<List<CustomerResponse>> getAll(@RequestParam(required = false) CustomerState state) {
		return ResponseEntity.ok(customerService.getAll(state));
	}

	@GetMapping("/{customerNumber}")
	ResponseEntity<CustomerResponse> getByCustomerNumber(@PathVariable String customerNumber) {
		return customerService.getByCustomerNumber(customerNumber)
				.map(ResponseEntity::ok)
				.orElseGet(() -> ResponseEntity.<CustomerResponse>notFound().build());
	}

	@PatchMapping("/{customerNumber}/state")
	ResponseEntity<CustomerResponse> updateState(
			@PathVariable String customerNumber,
			@RequestBody UpdateCustomerStateRequest request
	) {
		return ResponseEntity.ok(customerService.updateState(customerNumber, request));
	}
}
