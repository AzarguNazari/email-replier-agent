package com.example.emailreplieragent.agent;

import lombok.Builder;

@Builder
record AgentResponse(
		String customerNumber,
		String reply
) {
}
