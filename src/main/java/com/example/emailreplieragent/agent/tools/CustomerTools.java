package com.example.emailreplieragent.agent.tools;

import com.example.emailreplieragent.common.ResourceNotFoundException;
import com.example.emailreplieragent.customer.CustomerOperations;
import com.example.emailreplieragent.customer.CustomerSummary;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerTools {

	private final CustomerOperations customerOperations;

	@Tool("""
	Get customer account details including state, stateReason, kycVerified, riskProfile, cashBalance,
	and currency by customer number.
	""")
	public CustomerSummary getCustomerByNumber(
		@P("The unique customer number, for example CUST-1001") String customerNumber
	) {
		log.info("Tool call: getCustomerByNumber(customerNumber={})", customerNumber);
		return customerOperations.getRequiredCustomer(customerNumber);
	}

	@Tool("Look up a customer account by their email address.")
	public CustomerSummary findCustomerByEmail(
		@P("The customer's email address, for example alice.morgan@example.com") String email
	) {
		log.info("Tool call: findCustomerByEmail(email={})", email);
		return customerOperations.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("Customer not found for email: " + email));
	}
}
