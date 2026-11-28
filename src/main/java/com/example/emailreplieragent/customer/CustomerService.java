package com.example.emailreplieragent.customer;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class CustomerService {

	private final CustomerRepository customerRepository;

	public CustomerResponse save(CreateCustomerRequest request) {
		Customer.CustomerBuilder builder = Customer.builder()
				.customerNumber(request.customerNumber())
				.firstName(request.firstName())
				.lastName(request.lastName())
				.email(request.email())
				.phone(request.phone());
		if (request.state() != null) {
			builder.state(request.state());
		}
		return toResponse(customerRepository.save(builder.build()));
	}

	public Optional<CustomerResponse> getByCustomerNumber(String customerNumber) {
		return customerRepository.findByCustomerNumber(customerNumber)
				.map(this::toResponse);
	}

	private CustomerResponse toResponse(Customer customer) {
		return CustomerResponse.builder()
				.id(customer.getId())
				.customerNumber(customer.getCustomerNumber())
				.firstName(customer.getFirstName())
				.lastName(customer.getLastName())
				.email(customer.getEmail())
				.phone(customer.getPhone())
				.state(customer.getState())
				.createdAt(customer.getCreatedAt())
				.build();
	}
}
