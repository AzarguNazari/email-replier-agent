package com.example.emailreplieragent.investment;

import java.math.BigDecimal;

public interface InvestmentOperations {

	void addOrIncreasePosition(
			String customerNumber,
			InvestmentType type,
			String symbol,
			String name,
			BigDecimal quantity,
			BigDecimal price,
			String exchange,
			BigDecimal expenseRatio
	);

	void reducePosition(String customerNumber, String symbol, BigDecimal quantity);

	BigDecimal getQuantityHeld(String customerNumber, String symbol);

	PortfolioSummary getPortfolioSummary(String customerNumber);
}
