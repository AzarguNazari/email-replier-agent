package com.example.emailreplieragent.customer;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

interface CustomerRepository extends JpaRepository<Customer, Long> {

	Optional<Customer> findByCustomerNumber(String customerNumber);

	Optional<Customer> findByEmailIgnoreCase(String email);

	List<Customer> findByState(CustomerState state);
}
