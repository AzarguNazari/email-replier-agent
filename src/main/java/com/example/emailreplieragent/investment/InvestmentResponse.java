package com.example.emailreplieragent.investment;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Builder
record InvestmentResponse(
		Long id,
		String customerNumber,
		InvestmentType type,
		String symbol,
		String name,
		BigDecimal quantity,
		BigDecimal purchasePrice,
		BigDecimal currentPrice,
		BigDecimal totalCost,
		BigDecimal marketValue,
		BigDecimal unrealizedPnl,
		LocalDate purchaseDate,
		String exchange,
		BigDecimal expenseRatio,
		LocalDateTime createdAt,
		LocalDateTime updatedAt
) {
}
