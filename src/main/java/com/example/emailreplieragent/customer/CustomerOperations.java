package com.example.emailreplieragent.customer;

import java.math.BigDecimal;
import java.util.Optional;

public interface CustomerOperations {

	CustomerSummary getRequiredCustomer(String customerNumber);

	Optional<CustomerSummary> findByEmail(String email);

	void creditCash(String customerNumber, BigDecimal amount);

	void debitCash(String customerNumber, BigDecimal amount);
}
