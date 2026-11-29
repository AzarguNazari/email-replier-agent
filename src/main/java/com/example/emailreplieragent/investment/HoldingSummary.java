package com.example.emailreplieragent.investment;

import java.math.BigDecimal;
import java.time.LocalDate;

public record HoldingSummary(
		String symbol,
		String name,
		InvestmentType type,
		BigDecimal quantity,
		BigDecimal purchasePrice,
		BigDecimal currentPrice,
		BigDecimal totalCost,
		BigDecimal marketValue,
		BigDecimal unrealizedPnl,
		LocalDate purchaseDate,
		String exchange,
		BigDecimal expenseRatio
) {
}
