package com.example.emailreplieragent.order;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

interface OrderRepository extends JpaRepository<BrokerOrder, Long> {

	Optional<BrokerOrder> findByOrderNumber(String orderNumber);

	List<BrokerOrder> findByCustomerNumberOrderByCreatedAtDesc(String customerNumber);

	List<BrokerOrder> findByCustomerNumberAndStatusOrderByCreatedAtDesc(String customerNumber, OrderStatus status);
}
