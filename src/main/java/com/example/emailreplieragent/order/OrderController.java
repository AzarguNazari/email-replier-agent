package com.example.emailreplieragent.order;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
class OrderController {

	private final OrderService orderService;

	@PostMapping
	ResponseEntity<OrderResponse> placeOrder(@RequestBody PlaceOrderRequest request) {
		OrderResponse saved = orderService.placeOrder(request);
		return ResponseEntity.created(URI.create("/api/orders/" + saved.orderNumber()))
				.body(saved);
	}

	@GetMapping("/{orderNumber}")
	ResponseEntity<OrderResponse> getByOrderNumber(@PathVariable String orderNumber) {
		return orderService.getByOrderNumber(orderNumber)
				.map(ResponseEntity::ok)
				.orElseGet(() -> ResponseEntity.<OrderResponse>notFound().build());
	}

	@GetMapping("/customer/{customerNumber}")
	ResponseEntity<List<OrderResponse>> getByCustomerNumber(
			@PathVariable String customerNumber,
			@RequestParam(required = false) OrderStatus status
	) {
		return ResponseEntity.ok(orderService.getByCustomerNumber(customerNumber, status));
	}
}
