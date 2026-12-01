package com.example.emailreplieragent.agent.tools;

import com.example.emailreplieragent.common.ResourceNotFoundException;
import com.example.emailreplieragent.investment.InvestmentType;
import com.example.emailreplieragent.order.OrderOperations;
import com.example.emailreplieragent.order.OrderStatus;
import com.example.emailreplieragent.order.OrderSummary;
import com.example.emailreplieragent.order.OrderType;
import dev.langchain4j.agent.tool.P;
import dev.langchain4j.agent.tool.Tool;
import dev.langchain4j.exception.ToolErrorVisibleToLlm;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderTools {

	private final OrderOperations orderOperations;

	@Tool("""
	List orders for a customer, optionally filtered by status
	(EXECUTED, PENDING, REJECTED, CANCELLED).
	""")
	public List<OrderSummary> getCustomerOrders(
		@P("The unique customer number, for example CUST-1001") String customerNumber,
		@P(value = "Optional order status filter: EXECUTED, PENDING, REJECTED, or CANCELLED", required = false) OrderStatus status
	) {
		log.info("Tool call: getCustomerOrders(customerNumber={}, status={})", customerNumber, status);
		return orderOperations.getCustomerOrders(customerNumber, status);
	}

	@Tool("Get details of a specific order by its order number, including status and rejection reason.")
	public OrderSummary getOrderByNumber(
		@P("The unique order number, for example ORD-100005") String orderNumber
	) {
		log.info("Tool call: getOrderByNumber(orderNumber={})", orderNumber);
		return orderOperations.findByOrderNumber(orderNumber)
				.orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderNumber));
	}

	@Tool("""
	Place a broker order (BUY, SELL, DEPOSIT, WITHDRAWAL, DIVIDEND, or FEE) for a customer.
	Ineligible orders are recorded as REJECTED with a rejectionReason.
	""")
	public OrderSummary placeOrder(
		@P("The unique customer number, for example CUST-1001") String customerNumber,
		@P("Order type: BUY, SELL, DEPOSIT, WITHDRAWAL, DIVIDEND, or FEE") OrderType orderType,
		@P(value = "Investment type (STOCK or ETF), required for BUY orders", required = false) InvestmentType investmentType,
		@P(value = "Ticker symbol, required for BUY and SELL orders", required = false) String symbol,
		@P(value = "Instrument name, for example Apple Inc.", required = false) String instrumentName,
		@P(value = "Quantity of shares/units, required for BUY and SELL orders", required = false) BigDecimal quantity,
		@P(value = "Unit price per share/unit, required for BUY and SELL orders", required = false) BigDecimal unitPrice,
		@P(value = "Total amount, required for DEPOSIT, WITHDRAWAL, DIVIDEND, and FEE orders", required = false) BigDecimal totalAmount,
		@P(value = "Exchange name, for example NASDAQ", required = false) String exchange,
		@P(value = "Expense ratio for ETFs", required = false) BigDecimal expenseRatio
	) {
		log.info(
				"Tool call: placeOrder(customerNumber={}, orderType={}, investmentType={}, symbol={}, quantity={}, unitPrice={}, totalAmount={})",
				customerNumber, orderType, investmentType, symbol, quantity, unitPrice, totalAmount
		);
		try {
			return orderOperations.placeOrder(
					customerNumber,
					orderType,
					investmentType,
					symbol,
					instrumentName,
					quantity,
					unitPrice,
					totalAmount,
					exchange,
					expenseRatio
			);
		} catch (IllegalArgumentException e) {
			throw ToolErrorVisibleToLlm.from(e.getMessage(), e);
		}
	}
}
