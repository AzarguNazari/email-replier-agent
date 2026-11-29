package com.example.emailreplieragent.order;

import com.example.emailreplieragent.common.BrokerActivityEvent;
import com.example.emailreplieragent.customer.CustomerOperations;
import com.example.emailreplieragent.customer.CustomerState;
import com.example.emailreplieragent.customer.CustomerSummary;
import com.example.emailreplieragent.investment.InvestmentOperations;
import com.example.emailreplieragent.investment.InvestmentType;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class OrderService implements OrderOperations {

	private final OrderRepository orderRepository;
	private final CustomerOperations customerOperations;
	private final InvestmentOperations investmentOperations;
	private final ApplicationEventPublisher eventPublisher;

	@Transactional
	OrderResponse placeOrder(PlaceOrderRequest request) {
		validateRequest(request);
		CustomerSummary customer = customerOperations.getRequiredCustomer(request.customerNumber());
		BigDecimal totalAmount = resolveTotalAmount(request);
		String symbol = request.symbol() != null ? request.symbol().trim().toUpperCase() : null;

		String rejection = checkEligibility(customer, request, totalAmount, symbol);
		if (rejection != null) {
			return saveOrder(request, symbol, totalAmount, OrderStatus.REJECTED, rejection);
		}

		switch (request.orderType()) {
			case DEPOSIT, DIVIDEND -> customerOperations.creditCash(customer.customerNumber(), totalAmount);
			case WITHDRAWAL, FEE -> customerOperations.debitCash(customer.customerNumber(), totalAmount);
			case BUY -> {
				customerOperations.debitCash(customer.customerNumber(), totalAmount);
				investmentOperations.addOrIncreasePosition(
						customer.customerNumber(),
						request.investmentType(),
						symbol,
						request.instrumentName(),
						request.quantity(),
						request.unitPrice(),
						request.exchange(),
						request.expenseRatio()
				);
			}
			case SELL -> {
				investmentOperations.reducePosition(customer.customerNumber(), symbol, request.quantity());
				customerOperations.creditCash(customer.customerNumber(), totalAmount);
			}
		}

		return saveOrder(request, symbol, totalAmount, OrderStatus.EXECUTED, null);
	}

	@Transactional(readOnly = true)
	Optional<OrderResponse> getByOrderNumber(String orderNumber) {
		return orderRepository.findByOrderNumber(orderNumber).map(this::toResponse);
	}

	@Transactional(readOnly = true)
	List<OrderResponse> getByCustomerNumber(String customerNumber, OrderStatus status) {
		customerOperations.getRequiredCustomer(customerNumber);
		List<BrokerOrder> orders = status == null
				? orderRepository.findByCustomerNumberOrderByCreatedAtDesc(customerNumber)
				: orderRepository.findByCustomerNumberAndStatusOrderByCreatedAtDesc(customerNumber, status);
		return orders.stream().map(this::toResponse).toList();
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<OrderSummary> findByOrderNumber(String orderNumber) {
		return getByOrderNumber(orderNumber).map(this::toSummary);
	}

	@Override
	@Transactional(readOnly = true)
	public List<OrderSummary> getCustomerOrders(String customerNumber, OrderStatus status) {
		return getByCustomerNumber(customerNumber, status).stream()
				.map(this::toSummary)
				.toList();
	}

	@Override
	@Transactional
	public OrderSummary placeOrder(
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
		PlaceOrderRequest request = PlaceOrderRequest.builder()
				.customerNumber(customerNumber)
				.orderType(orderType)
				.investmentType(investmentType)
				.symbol(symbol)
				.instrumentName(instrumentName)
				.quantity(quantity)
				.unitPrice(unitPrice)
				.totalAmount(totalAmount)
				.exchange(exchange)
				.expenseRatio(expenseRatio)
				.build();
		return toSummary(placeOrder(request));
	}

	private OrderSummary toSummary(OrderResponse response) {
		return new OrderSummary(
				response.orderNumber(),
				response.customerNumber(),
				response.orderType(),
				response.investmentType(),
				response.symbol(),
				response.instrumentName(),
				response.quantity(),
				response.unitPrice(),
				response.totalAmount(),
				response.status(),
				response.rejectionReason(),
				response.createdAt()
		);
	}

	private String checkEligibility(
			CustomerSummary customer,
			PlaceOrderRequest request,
			BigDecimal totalAmount,
			String symbol
	) {
		if (customer.state() != CustomerState.ACTIVE) {
			String reason = "Customer account is " + customer.state();
			return customer.stateReason() != null && !customer.stateReason().isBlank()
					? reason + ": " + customer.stateReason()
					: reason;
		}
		if (!customer.kycVerified() && requiresKyc(request.orderType())) {
			return "KYC verification is required before trading or withdrawing";
		}
		if ((request.orderType() == OrderType.BUY || request.orderType() == OrderType.WITHDRAWAL || request.orderType() == OrderType.FEE)
				&& customer.cashBalance().compareTo(totalAmount) < 0) {
			return "Insufficient cash balance";
		}
		if (request.orderType() == OrderType.SELL) {
			BigDecimal held = investmentOperations.getQuantityHeld(customer.customerNumber(), symbol);
			if (held.compareTo(request.quantity()) < 0) {
				return "Insufficient holdings for " + symbol;
			}
		}
		return null;
	}

	private boolean requiresKyc(OrderType orderType) {
		return orderType == OrderType.BUY || orderType == OrderType.SELL || orderType == OrderType.WITHDRAWAL;
	}

	private BigDecimal resolveTotalAmount(PlaceOrderRequest request) {
		if (isTradeOrder(request.orderType())) {
			return request.quantity().multiply(request.unitPrice()).setScale(4, RoundingMode.HALF_UP);
		}
		return request.totalAmount().setScale(4, RoundingMode.HALF_UP);
	}

	private boolean isTradeOrder(OrderType orderType) {
		return orderType == OrderType.BUY || orderType == OrderType.SELL;
	}

	private void validateRequest(PlaceOrderRequest request) {
		if (request == null) {
			throw new IllegalArgumentException("Request body is required");
		}
		if (request.customerNumber() == null || request.customerNumber().isBlank()) {
			throw new IllegalArgumentException("customerNumber is required");
		}
		if (request.orderType() == null) {
			throw new IllegalArgumentException("orderType is required");
		}
		if (isTradeOrder(request.orderType())) {
			if (request.orderType() == OrderType.BUY && request.investmentType() == null) {
				throw new IllegalArgumentException("investmentType is required for BUY orders");
			}
			if (request.symbol() == null || request.symbol().isBlank()) {
				throw new IllegalArgumentException("symbol is required for trade orders");
			}
			if (request.quantity() == null || request.quantity().compareTo(BigDecimal.ZERO) <= 0) {
				throw new IllegalArgumentException("quantity must be greater than zero");
			}
			if (request.unitPrice() == null || request.unitPrice().compareTo(BigDecimal.ZERO) <= 0) {
				throw new IllegalArgumentException("unitPrice must be greater than zero");
			}
		} else {
			if (request.totalAmount() == null || request.totalAmount().compareTo(BigDecimal.ZERO) <= 0) {
				throw new IllegalArgumentException("totalAmount must be greater than zero");
			}
		}
	}

	private OrderResponse saveOrder(
			PlaceOrderRequest request,
			String symbol,
			BigDecimal totalAmount,
			OrderStatus status,
			String rejectionReason
	) {
		BrokerOrder order = BrokerOrder.builder()
				.orderNumber("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
				.customerNumber(request.customerNumber())
				.orderType(request.orderType())
				.investmentType(request.investmentType())
				.symbol(symbol)
				.instrumentName(request.instrumentName())
				.quantity(request.quantity())
				.unitPrice(request.unitPrice())
				.totalAmount(totalAmount)
				.status(status)
				.rejectionReason(rejectionReason)
				.build();
		BrokerOrder saved = orderRepository.save(order);
		String target = symbol != null ? " " + symbol : "";
		String reasonSuffix = rejectionReason != null ? " - Reason: " + rejectionReason : "";
		eventPublisher.publishEvent(new BrokerActivityEvent(
				saved.getCustomerNumber(),
				"Order " + saved.getOrderNumber() + " " + saved.getStatus(),
				saved.getOrderType() + target + " for " + saved.getTotalAmount() + " " + saved.getStatus() + reasonSuffix,
				"order-engine"
		));
		return toResponse(saved);
	}

	private OrderResponse toResponse(BrokerOrder order) {
		return OrderResponse.builder()
				.id(order.getId())
				.orderNumber(order.getOrderNumber())
				.customerNumber(order.getCustomerNumber())
				.orderType(order.getOrderType())
				.investmentType(order.getInvestmentType())
				.symbol(order.getSymbol())
				.instrumentName(order.getInstrumentName())
				.quantity(order.getQuantity())
				.unitPrice(order.getUnitPrice())
				.totalAmount(order.getTotalAmount())
				.status(order.getStatus())
				.rejectionReason(order.getRejectionReason())
				.createdAt(order.getCreatedAt())
				.build();
	}
}
