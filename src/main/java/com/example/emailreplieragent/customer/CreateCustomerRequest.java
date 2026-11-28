package com.example.emailreplieragent.customer;

import lombok.Builder;

@Builder
record CreateCustomerRequest(
		String customerNumber,
		String firstName,
		String lastName,
		String email,
		String phone,
		CustomerState state
) {
}
