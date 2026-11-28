package com.example.emailreplieragent.investment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface InvestmentRepository extends JpaRepository<Investment, Long> {

	List<Investment> findByCustomerId(Long customerId);
}
