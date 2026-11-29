package com.example.emailreplieragent.order;

import com.example.emailreplieragent.investment.InvestmentType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface OrderOperations {

	Optional<OrderSummary> findByOrderNumber(String orderNumber);

	List<OrderSummary> getCustomerOrders(String customerNumber, OrderStatus status);

	OrderSummary placeOrder(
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
	);
}
