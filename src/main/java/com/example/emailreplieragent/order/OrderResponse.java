package com.example.emailreplieragent.order;

import com.example.emailreplieragent.investment.InvestmentType;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Builder
record OrderResponse(
		Long id,
		String orderNumber,
		String customerNumber,
		OrderType orderType,
		InvestmentType investmentType,
		String symbol,
		String instrumentName,
		BigDecimal quantity,
		BigDecimal unitPrice,
		BigDecimal totalAmount,
		OrderStatus status,
		String rejectionReason,
		LocalDateTime createdAt
) {
}
