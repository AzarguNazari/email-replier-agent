package com.example.emailreplieragent.common;

import java.time.Instant;

record ApiError(
		Instant timestamp,
		int status,
		String error,
		String message
) {
}
