package com.example.emailreplieragent.journal;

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

import java.time.LocalDateTime;

@Entity
@Table(name = "journals")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@AllArgsConstructor(access = AccessLevel.PACKAGE)
@Builder
class Journal {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false)
	private String customerNumber;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private JournalType type;

	@Builder.Default
	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private JournalDirection direction = JournalDirection.INBOUND;

	@Column
	private String subject;

	@Column(nullable = false, length = 4000)
	private String content;

	@Column(nullable = false)
	private String author;

	@CreationTimestamp
	@Column(nullable = false, updatable = false)
	private LocalDateTime date;
}
