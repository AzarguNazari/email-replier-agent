package com.example.emailreplieragent.investment;

import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Builder
record CreateInvestmentRequest(
		String customerNumber,
		InvestmentType type,
		String symbol,
		String name,
		BigDecimal quantity,
		BigDecimal purchasePrice,
		BigDecimal currentPrice,
		LocalDate purchaseDate,
		String exchange,
		BigDecimal expenseRatio
) {
}
