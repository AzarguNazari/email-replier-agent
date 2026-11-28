package com.example.emailreplieragent.investment;

import java.math.BigDecimal;

record UpdateMarketPriceRequest(
		BigDecimal currentPrice
) {
}
