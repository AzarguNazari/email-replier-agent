package com.example.emailreplieragent.journal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JournalRepository extends JpaRepository<Journal, Long> {

	List<Journal> findByCustomerNumber(String customerNumber);
}
