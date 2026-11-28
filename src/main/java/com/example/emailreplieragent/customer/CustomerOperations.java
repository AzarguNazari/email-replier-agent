package com.example.emailreplieragent.customer;

import java.math.BigDecimal;

public interface CustomerOperations {

	CustomerSummary getRequiredCustomer(String customerNumber);

	void creditCash(String customerNumber, BigDecimal amount);

	void debitCash(String customerNumber, BigDecimal amount);
}
