package com.example.emailreplieragent.customer;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
record CreateCustomerRequest(
		String customerNumber,
		String firstName,
		String lastName,
		String email,
		String phone,
		CustomerState state,
		String stateReason,
		Boolean kycVerified,
		RiskProfile riskProfile,
		BigDecimal cashBalance,
		String currency
) {
}
