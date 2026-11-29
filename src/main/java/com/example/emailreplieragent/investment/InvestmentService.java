package com.example.emailreplieragent.investment;

import com.example.emailreplieragent.common.BusinessRuleException;
import com.example.emailreplieragent.common.ResourceNotFoundException;
import com.example.emailreplieragent.customer.CustomerOperations;
import com.example.emailreplieragent.customer.CustomerSummary;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class InvestmentService implements InvestmentOperations {

	private final InvestmentRepository investmentRepository;
	private final CustomerOperations customerOperations;

	@Transactional
	InvestmentResponse save(CreateInvestmentRequest request) {
		validateCreateRequest(request);
		customerOperations.getRequiredCustomer(request.customerNumber());
		BigDecimal currentPrice = request.currentPrice() != null ? request.currentPrice() : request.purchasePrice();
		LocalDate purchaseDate = request.purchaseDate() != null ? request.purchaseDate() : LocalDate.now();
		String symbol = request.symbol().trim().toUpperCase();

		Investment investment = buildInvestment(
				request.customerNumber(),
				request.type(),
				symbol,
				request.name(),
				request.quantity(),
				request.purchasePrice(),
				currentPrice,
				purchaseDate,
				request.exchange(),
				request.expenseRatio()
		);
		return toResponse(investmentRepository.save(investment));
	}

	@Override
	@Transactional
	public void addOrIncreasePosition(
			String customerNumber,
			InvestmentType type,
			String symbol,
			String name,
			BigDecimal quantity,
			BigDecimal price,
			String exchange,
			BigDecimal expenseRatio
	) {
		String normalizedSymbol = symbol.trim().toUpperCase();
		Optional<Investment> existingOpt = investmentRepository.findByCustomerNumberAndSymbol(customerNumber, normalizedSymbol);
		if (existingOpt.isPresent()) {
			Investment existing = existingOpt.get();
			BigDecimal existingCost = existing.getQuantity().multiply(existing.getPurchasePrice());
			BigDecimal addedCost = quantity.multiply(price);
			BigDecimal newQuantity = existing.getQuantity().add(quantity);
			BigDecimal weightedAvgPrice = existingCost.add(addedCost)
					.divide(newQuantity, 4, RoundingMode.HALF_UP);
			existing.setQuantity(newQuantity);
			existing.setPurchasePrice(weightedAvgPrice);
			existing.setCurrentPrice(price);
			if (name != null && !name.isBlank()) {
				existing.setName(name);
			}
			investmentRepository.save(existing);
			return;
		}
		Investment created = buildInvestment(
				customerNumber,
				type,
				normalizedSymbol,
				name,
				quantity,
				price,
				price,
				LocalDate.now(),
				exchange,
				expenseRatio
		);
		investmentRepository.save(created);
	}

	@Override
	@Transactional
	public void reducePosition(String customerNumber, String symbol, BigDecimal quantity) {
		String normalizedSymbol = symbol.trim().toUpperCase();
		Investment existing = investmentRepository.findByCustomerNumberAndSymbol(customerNumber, normalizedSymbol)
				.orElseThrow(() -> new BusinessRuleException("No holding found for symbol " + normalizedSymbol));
		if (existing.getQuantity().compareTo(quantity) < 0) {
			throw new BusinessRuleException("Insufficient holdings for symbol " + normalizedSymbol);
		}
		BigDecimal remaining = existing.getQuantity().subtract(quantity);
		if (remaining.compareTo(BigDecimal.ZERO) == 0) {
			investmentRepository.delete(existing);
		} else {
			existing.setQuantity(remaining);
			investmentRepository.save(existing);
		}
	}

	@Override
	@Transactional(readOnly = true)
	public BigDecimal getQuantityHeld(String customerNumber, String symbol) {
		return investmentRepository.findByCustomerNumberAndSymbol(customerNumber, symbol.trim().toUpperCase())
				.map(Investment::getQuantity)
				.orElse(BigDecimal.ZERO);
	}

	@Transactional(readOnly = true)
	Optional<InvestmentResponse> getById(Long id) {
		return investmentRepository.findById(id).map(this::toResponse);
	}

	@Transactional(readOnly = true)
	List<InvestmentResponse> getByCustomerNumber(String customerNumber) {
		customerOperations.getRequiredCustomer(customerNumber);
		return investmentRepository.findByCustomerNumber(customerNumber).stream()
				.map(this::toResponse)
				.toList();
	}

	@Transactional(readOnly = true)
	PortfolioResponse getPortfolio(String customerNumber) {
		CustomerSummary customer = customerOperations.getRequiredCustomer(customerNumber);
		List<InvestmentResponse> holdings = investmentRepository.findByCustomerNumber(customerNumber).stream()
				.map(this::toResponse)
				.toList();
		BigDecimal totalCost = holdings.stream()
				.map(InvestmentResponse::totalCost)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		BigDecimal totalMarketValue = holdings.stream()
				.map(InvestmentResponse::marketValue)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
		BigDecimal totalUnrealizedPnl = totalMarketValue.subtract(totalCost);
		BigDecimal totalAccountValue = customer.cashBalance().add(totalMarketValue);
		return new PortfolioResponse(
				customer.customerNumber(),
				customer.currency(),
				customer.cashBalance(),
				totalCost,
				totalMarketValue,
				totalUnrealizedPnl,
				totalAccountValue,
				holdings
		);
	}

	@Override
	@Transactional(readOnly = true)
	public PortfolioSummary getPortfolioSummary(String customerNumber) {
		PortfolioResponse portfolio = getPortfolio(customerNumber);
		List<HoldingSummary> holdings = portfolio.holdings().stream()
				.map(h -> new HoldingSummary(
						h.symbol(),
						h.name(),
						h.type(),
						h.quantity(),
						h.purchasePrice(),
						h.currentPrice(),
						h.totalCost(),
						h.marketValue(),
						h.unrealizedPnl(),
						h.purchaseDate(),
						h.exchange(),
						h.expenseRatio()
				))
				.toList();
		return new PortfolioSummary(
				portfolio.customerNumber(),
				portfolio.currency(),
				portfolio.cashBalance(),
				portfolio.totalInvestedCost(),
				portfolio.totalMarketValue(),
				portfolio.totalUnrealizedPnl(),
				portfolio.totalAccountValue(),
				holdings
		);
	}

	@Transactional
	List<InvestmentResponse> updateMarketPrice(String symbol, UpdateMarketPriceRequest request) {
		if (request == null || request.currentPrice() == null || request.currentPrice().compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("currentPrice must be greater than zero");
		}
		String normalizedSymbol = symbol.trim().toUpperCase();
		List<Investment> holdings = investmentRepository.findBySymbol(normalizedSymbol);
		if (holdings.isEmpty()) {
			throw new ResourceNotFoundException("No investments found for symbol: " + normalizedSymbol);
		}
		holdings.forEach(investment -> investment.setCurrentPrice(request.currentPrice()));
		return investmentRepository.saveAll(holdings).stream()
				.map(this::toResponse)
				.toList();
	}

	private Investment buildInvestment(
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
		return switch (type) {
			case STOCK -> StockInvestment.builder()
					.customerNumber(customerNumber)
					.type(type)
					.symbol(symbol)
					.name(name)
					.quantity(quantity)
					.purchasePrice(purchasePrice)
					.currentPrice(currentPrice)
					.purchaseDate(purchaseDate)
					.exchange(exchange)
					.build();
			case ETF -> EtfInvestment.builder()
					.customerNumber(customerNumber)
					.type(type)
					.symbol(symbol)
					.name(name)
					.quantity(quantity)
					.purchasePrice(purchasePrice)
					.currentPrice(currentPrice)
					.purchaseDate(purchaseDate)
					.expenseRatio(expenseRatio)
					.build();
		};
	}

	private void validateCreateRequest(CreateInvestmentRequest request) {
		if (request == null) {
			throw new IllegalArgumentException("Request body is required");
		}
		if (request.customerNumber() == null || request.customerNumber().isBlank()) {
			throw new IllegalArgumentException("customerNumber is required");
		}
		if (request.type() == null) {
			throw new IllegalArgumentException("type is required");
		}
		if (request.symbol() == null || request.symbol().isBlank()) {
			throw new IllegalArgumentException("symbol is required");
		}
		if (request.quantity() == null || request.quantity().compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("quantity must be greater than zero");
		}
		if (request.purchasePrice() == null || request.purchasePrice().compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("purchasePrice must be greater than zero");
		}
	}

	private InvestmentResponse toResponse(Investment investment) {
		BigDecimal totalCost = investment.getQuantity()
				.multiply(investment.getPurchasePrice())
				.setScale(4, RoundingMode.HALF_UP);
		BigDecimal marketValue = investment.getQuantity()
				.multiply(investment.getCurrentPrice())
				.setScale(4, RoundingMode.HALF_UP);
		BigDecimal unrealizedPnl = marketValue.subtract(totalCost);

		InvestmentResponse.InvestmentResponseBuilder builder = InvestmentResponse.builder()
				.id(investment.getId())
				.customerNumber(investment.getCustomerNumber())
				.type(investment.getType())
				.symbol(investment.getSymbol())
				.name(investment.getName())
				.quantity(investment.getQuantity())
				.purchasePrice(investment.getPurchasePrice())
				.currentPrice(investment.getCurrentPrice())
				.totalCost(totalCost)
				.marketValue(marketValue)
				.unrealizedPnl(unrealizedPnl)
				.purchaseDate(investment.getPurchaseDate())
				.createdAt(investment.getCreatedAt())
				.updatedAt(investment.getUpdatedAt());
		if (investment instanceof StockInvestment stock) {
			builder.exchange(stock.getExchange());
		} else if (investment instanceof EtfInvestment etf) {
			builder.expenseRatio(etf.getExpenseRatio());
		}
		return builder.build();
	}
}
