package com.example.emailreplieragent.investment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

interface InvestmentRepository extends JpaRepository<Investment, Long> {

	List<Investment> findByCustomerNumber(String customerNumber);

	Optional<Investment> findByCustomerNumberAndSymbol(String customerNumber, String symbol);

	List<Investment> findBySymbol(String symbol);
}
