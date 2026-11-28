package com.example.emailreplieragent.customer;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "customers")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@Builder
class Customer {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true)
	private String customerNumber;

	@Column(nullable = false)
	private String firstName;

	@Column(nullable = false)
	private String lastName;

	@Column(nullable = false, unique = true)
	private String email;

	@Column
	private String phone;

	@Builder.Default
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private CustomerState state = CustomerState.ACTIVE;

	@Column
	private String stateReason;

	@Builder.Default
	@Column(nullable = false)
	private boolean kycVerified = true;

	@Builder.Default
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private RiskProfile riskProfile = RiskProfile.MODERATE;

	@Builder.Default
	@Column(nullable = false, precision = 19, scale = 4)
	private BigDecimal cashBalance = BigDecimal.ZERO;

	@Builder.Default
	@Column(nullable = false, length = 3)
	private String currency = "USD";

	@CreationTimestamp
	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@UpdateTimestamp
	@Column(nullable = false)
	private LocalDateTime updatedAt;
}
