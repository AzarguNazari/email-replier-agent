package com.example.emailreplieragent.etf;

import com.example.emailreplieragent.investment.Investment;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;

@Entity
@DiscriminatorValue("ETF")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SuperBuilder
public class EtfInvestment extends Investment {

	@Column(precision = 19, scale = 6)
	private BigDecimal expenseRatio;
}
