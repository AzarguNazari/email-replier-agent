package com.example.emailreplieragent.customer;

import lombok.Builder;

import java.time.LocalDateTime;

@Builder
record CustomerResponse(
		Long id,
		String customerNumber,
		String firstName,
		String lastName,
		String email,
		String phone,
		CustomerState state,
		LocalDateTime createdAt
) {
}
