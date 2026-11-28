package com.example.emailreplieragent.customer;

import java.math.BigDecimal;

public record CustomerSummary(
		Long id,
		String customerNumber,
		String fullName,
		String email,
		CustomerState state,
		String stateReason,
		boolean kycVerified,
		RiskProfile riskProfile,
		BigDecimal cashBalance,
		String currency
) {
}
