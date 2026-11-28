package com.example.emailreplieragent.customer;

import lombok.Builder;

@Builder
record UpdateCustomerStateRequest(
		CustomerState state,
		String reason
) {
}
