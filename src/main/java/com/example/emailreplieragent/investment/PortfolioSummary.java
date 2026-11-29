package com.example.emailreplieragent.investment;

import java.math.BigDecimal;
import java.util.List;

public record PortfolioSummary(
		String customerNumber,
		String currency,
		BigDecimal cashBalance,
		BigDecimal totalInvestedCost,
		BigDecimal totalMarketValue,
		BigDecimal totalUnrealizedPnl,
		BigDecimal totalAccountValue,
		List<HoldingSummary> holdings
) {
}
