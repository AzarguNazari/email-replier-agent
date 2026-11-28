package com.example.emailreplieragent.order;

import com.example.emailreplieragent.investment.InvestmentType;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
record PlaceOrderRequest(
		String customerNumber,
		OrderType orderType,
		InvestmentType investmentType,
		String symbol,
		String instrumentName,
		BigDecimal quantity,
		BigDecimal unitPrice,
		BigDecimal totalAmount,
		String exchange,
		BigDecimal expenseRatio
) {
}
