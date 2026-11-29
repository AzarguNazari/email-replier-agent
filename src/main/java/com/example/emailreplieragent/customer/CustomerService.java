package com.example.emailreplieragent.customer;

import com.example.emailreplieragent.common.BrokerActivityEvent;
import com.example.emailreplieragent.common.BusinessRuleException;
import com.example.emailreplieragent.common.ResourceNotFoundException;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class CustomerService implements CustomerOperations {

	private final CustomerRepository customerRepository;
	private final ApplicationEventPublisher eventPublisher;

	@Transactional
	CustomerResponse save(CreateCustomerRequest request) {
		validateCreateRequest(request);
		Customer.CustomerBuilder builder = Customer.builder()
				.customerNumber(request.customerNumber().trim())
				.firstName(request.firstName().trim())
				.lastName(request.lastName().trim())
				.email(request.email().trim())
				.phone(request.phone())
				.stateReason(request.stateReason());
		if (request.state() != null) {
			builder.state(request.state());
		}
		if (request.kycVerified() != null) {
			builder.kycVerified(request.kycVerified());
		}
		if (request.riskProfile() != null) {
			builder.riskProfile(request.riskProfile());
		}
		if (request.cashBalance() != null) {
			if (request.cashBalance().compareTo(BigDecimal.ZERO) < 0) {
				throw new IllegalArgumentException("Initial cashBalance cannot be negative");
			}
			builder.cashBalance(request.cashBalance());
		}
		if (request.currency() != null && !request.currency().isBlank()) {
			builder.currency(request.currency().trim().toUpperCase());
		}
		Customer saved = customerRepository.save(builder.build());
		eventPublisher.publishEvent(new BrokerActivityEvent(
				saved.getCustomerNumber(),
				"Customer account created",
				"Account created with state " + saved.getState() + " and currency " + saved.getCurrency(),
				"system"
		));
		return toResponse(saved);
	}

	@Transactional(readOnly = true)
	Optional<CustomerResponse> getByCustomerNumber(String customerNumber) {
		return customerRepository.findByCustomerNumber(customerNumber)
				.map(this::toResponse);
	}

	@Transactional(readOnly = true)
	List<CustomerResponse> getAll(CustomerState state) {
		List<Customer> customers = state == null
				? customerRepository.findAll()
				: customerRepository.findByState(state);
		return customers.stream().map(this::toResponse).toList();
	}

	@Transactional
	CustomerResponse updateState(String customerNumber, UpdateCustomerStateRequest request) {
		if (request == null || request.state() == null) {
			throw new IllegalArgumentException("State is required");
		}
		Customer customer = findEntityOrThrow(customerNumber);
		customer.setState(request.state());
		customer.setStateReason(request.reason());
		Customer saved = customerRepository.save(customer);
		String reasonSuffix = saved.getStateReason() != null && !saved.getStateReason().isBlank()
				? " (" + saved.getStateReason() + ")"
				: "";
		eventPublisher.publishEvent(new BrokerActivityEvent(
				saved.getCustomerNumber(),
				"Customer state updated",
				"Account state changed to " + saved.getState() + reasonSuffix,
				"system"
		));
		return toResponse(saved);
	}

	@Override
	@Transactional(readOnly = true)
	public CustomerSummary getRequiredCustomer(String customerNumber) {
		return toSummary(findEntityOrThrow(customerNumber));
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<CustomerSummary> findByEmail(String email) {
		if (email == null || email.isBlank()) {
			return Optional.empty();
		}
		return customerRepository.findByEmailIgnoreCase(email.trim())
				.map(this::toSummary);
	}

	private CustomerSummary toSummary(Customer customer) {
		return new CustomerSummary(
				customer.getId(),
				customer.getCustomerNumber(),
				customer.getFirstName() + " " + customer.getLastName(),
				customer.getEmail(),
				customer.getState(),
				customer.getStateReason(),
				customer.isKycVerified(),
				customer.getRiskProfile(),
				customer.getCashBalance(),
				customer.getCurrency()
		);
	}

	@Override
	@Transactional
	public void creditCash(String customerNumber, BigDecimal amount) {
		validatePositiveAmount(amount);
		Customer customer = findEntityOrThrow(customerNumber);
		customer.setCashBalance(customer.getCashBalance().add(amount));
		customerRepository.save(customer);
	}

	@Override
	@Transactional
	public void debitCash(String customerNumber, BigDecimal amount) {
		validatePositiveAmount(amount);
		Customer customer = findEntityOrThrow(customerNumber);
		if (customer.getCashBalance().compareTo(amount) < 0) {
			throw new BusinessRuleException("Insufficient cash balance for customer " + customerNumber);
		}
		customer.setCashBalance(customer.getCashBalance().subtract(amount));
		customerRepository.save(customer);
	}

	private Customer findEntityOrThrow(String customerNumber) {
		return customerRepository.findByCustomerNumber(customerNumber)
				.orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + customerNumber));
	}

	private void validateCreateRequest(CreateCustomerRequest request) {
		if (request == null) {
			throw new IllegalArgumentException("Request body is required");
		}
		if (isBlank(request.customerNumber()) || isBlank(request.firstName()) || isBlank(request.lastName()) || isBlank(request.email())) {
			throw new IllegalArgumentException("customerNumber, firstName, lastName, and email are required");
		}
	}

	private void validatePositiveAmount(BigDecimal amount) {
		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("Amount must be greater than zero");
		}
	}

	private boolean isBlank(String value) {
		return value == null || value.isBlank();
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
				.stateReason(customer.getStateReason())
				.kycVerified(customer.isKycVerified())
				.riskProfile(customer.getRiskProfile())
				.cashBalance(customer.getCashBalance())
				.currency(customer.getCurrency())
				.createdAt(customer.getCreatedAt())
				.updatedAt(customer.getUpdatedAt())
				.build();
	}
}
