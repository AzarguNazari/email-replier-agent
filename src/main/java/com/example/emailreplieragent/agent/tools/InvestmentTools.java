package com.example.emailreplieragent.agent.tools;

import com.example.emailreplieragent.investment.InvestmentOperations;
import com.example.emailreplieragent.investment.PortfolioSummary;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
public class InvestmentTools {

	private final InvestmentOperations investmentOperations;

	@Tool("Get the full investment portfolio for a customer, including cash balance, total invested cost, total market value, unrealized PnL, total account value, and all holdings.")
	public PortfolioSummary getPortfolio(
			@P("The unique customer number, for example CUST-1001") String customerNumber
	) {
		return investmentOperations.getPortfolioSummary(customerNumber);
	}

	@Tool("Get the quantity currently held by a customer for a specific ticker symbol.")
	public BigDecimal getQuantityHeld(
			@P("The unique customer number, for example CUST-1001") String customerNumber,
			@P("The ticker symbol, for example AAPL or VOO") String symbol
	) {
		return investmentOperations.getQuantityHeld(customerNumber, symbol);
	}
}
