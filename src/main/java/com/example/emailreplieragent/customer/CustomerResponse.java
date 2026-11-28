package com.example.emailreplieragent.customer;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
record CustomerResponse(
		Long id,
		String customerNumber,
		String firstName,
		String lastName,
		String email,
		String phone,
		CustomerState state,
		String stateReason,
		boolean kycVerified,
		RiskProfile riskProfile,
		BigDecimal cashBalance,
		String currency,
		LocalDateTime createdAt,
		LocalDateTime updatedAt
) {
}
