package com.example.emailreplieragent.customer;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class CustomerController {

	private final CustomerService customerService;

	@PostMapping
	public ResponseEntity<CustomerResponse> create(@RequestBody CreateCustomerRequest request) {
		CustomerResponse saved = customerService.save(request);
		return ResponseEntity.created(URI.create("/api/customers/" + saved.customerNumber()))
				.body(saved);
	}

	@GetMapping("/{customerNumber}")
	public ResponseEntity<CustomerResponse> getByCustomerNumber(@PathVariable String customerNumber) {
		return customerService.getByCustomerNumber(customerNumber)
				.map(ResponseEntity::ok)
				.orElseGet(() -> ResponseEntity.<CustomerResponse>notFound().build());
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<Void> handleDuplicateCustomer(DataIntegrityViolationException exception) {
		return ResponseEntity.status(HttpStatus.CONFLICT).build();
	}
}
