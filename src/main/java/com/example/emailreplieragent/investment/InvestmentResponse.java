package com.example.emailreplieragent.investment;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Builder
record InvestmentResponse(
		Long id,
		Long customerId,
		InvestmentType type,
		String symbol,
		BigDecimal quantity,
		BigDecimal purchasePrice,
		LocalDate purchaseDate,
		String exchange,
		BigDecimal expenseRatio,
		LocalDateTime createdAt
) {
}
