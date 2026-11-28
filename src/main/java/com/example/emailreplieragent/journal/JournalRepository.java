package com.example.emailreplieragent.journal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

interface JournalRepository extends JpaRepository<Journal, Long> {

	List<Journal> findByCustomerNumberOrderByDateDesc(String customerNumber);

	List<Journal> findByCustomerNumberAndTypeOrderByDateDesc(String customerNumber, JournalType type);
}
