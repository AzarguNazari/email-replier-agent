package com.example.emailreplieragent;

import com.example.emailreplieragent.journal.CreateJournalRequest;
import com.example.emailreplieragent.journal.JournalResponse;
import com.example.emailreplieragent.journal.JournalService;
import com.example.emailreplieragent.journal.JournalType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Testcontainers
class EmailReplierFlowIntegrationTest {

	@Container
	static GenericContainer<?> container = new GenericContainer<>(DockerImageName.parse("alpine:latest"))
			.withCommand("sleep", "infinity");

	@Autowired
	private JournalService journalService;

	@Test
	void contextLoadsAndFlowCanBeTestedWithTestcontainers() {
		assertThat(container.isRunning()).isTrue();

		CreateJournalRequest request = CreateJournalRequest.builder()
				.customerNumber("CUST-001")
				.type(JournalType.EMAIL)
				.content("Hello, I need help with my order.")
				.author("customer@example.com")
				.build();

		JournalResponse saved = journalService.save(request);
		List<JournalResponse> results = journalService.getByCustomerNumber("CUST-001");

		assertThat(saved.id()).isNotNull();
		assertThat(results).hasSize(1);
		assertThat(results.getFirst().content()).isEqualTo("Hello, I need help with my order.");
	}

}
