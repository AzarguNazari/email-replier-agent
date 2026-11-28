package com.example.emailreplieragent.investment;

import com.example.emailreplieragent.etf.EtfInvestment;
import com.example.emailreplieragent.stock.StockInvestment;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class InvestmentService {

	private final InvestmentRepository investmentRepository;

	public InvestmentResponse save(CreateInvestmentRequest request) {
		Investment investment = switch (request.type()) {
			case STOCK -> StockInvestment.builder()
					.customerId(request.customerId())
					.type(request.type())
					.symbol(request.symbol())
					.quantity(request.quantity())
					.purchasePrice(request.purchasePrice())
					.purchaseDate(request.purchaseDate())
					.exchange(request.exchange())
					.build();
			case ETF -> EtfInvestment.builder()
					.customerId(request.customerId())
					.type(request.type())
					.symbol(request.symbol())
					.quantity(request.quantity())
					.purchasePrice(request.purchasePrice())
					.purchaseDate(request.purchaseDate())
					.expenseRatio(request.expenseRatio())
					.build();
		};
		return toResponse(investmentRepository.save(investment));
	}

	public Optional<InvestmentResponse> getById(Long id) {
		return investmentRepository.findById(id).map(this::toResponse);
	}

	public List<InvestmentResponse> getByCustomerId(Long customerId) {
		return investmentRepository.findByCustomerId(customerId).stream()
				.map(this::toResponse)
				.toList();
	}

	private InvestmentResponse toResponse(Investment investment) {
		InvestmentResponse.InvestmentResponseBuilder builder = InvestmentResponse.builder()
				.id(investment.getId())
				.customerId(investment.getCustomerId())
				.type(investment.getType())
				.symbol(investment.getSymbol())
				.quantity(investment.getQuantity())
				.purchasePrice(investment.getPurchasePrice())
				.purchaseDate(investment.getPurchaseDate())
				.createdAt(investment.getCreatedAt());
		if (investment instanceof StockInvestment stock) {
			builder.exchange(stock.getExchange());
		} else if (investment instanceof EtfInvestment etf) {
			builder.expenseRatio(etf.getExpenseRatio());
		}
		return builder.build();
	}
}
