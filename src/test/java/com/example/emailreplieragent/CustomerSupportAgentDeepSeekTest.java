package com.example.emailreplieragent;

import com.example.emailreplieragent.agent.tools.JournalTools;
import com.example.emailreplieragent.journal.JournalDirection;
import com.example.emailreplieragent.journal.JournalSummary;
import com.example.emailreplieragent.journal.JournalType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@EnabledIfEnvironmentVariable(named = "DEEPSEEK_API_KEY", matches = ".+")
class CustomerSupportAgentDeepSeekTest {

	@Autowired
	private JournalTools journalTools;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp(WebApplicationContext context) {
		this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
	}

	@Test
	void liveDeepSeekAgentResolvesBlockedWithdrawalInquiry() throws Exception {
		MvcResult result = mockMvc.perform(post("/api/agent/reply")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerEmail": "bob.vance@example.com",
								  "channel": "EMAIL",
								  "subject": "Withdrawal blocked",
								  "message": "Why was my 2500 EUR withdrawal rejected even though I have 5200 EUR in my account?"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.customerNumber").value("CUST-1002"))
				.andExpect(jsonPath("$.reply").isNotEmpty())
				.andReturn();

		String responseBody = result.getResponse().getContentAsString();
		assertThat(responseBody.toLowerCase()).containsAnyOf("blocked", "source-of-funds", "verification");

		List<JournalSummary> bobEmails = journalTools.getCustomerJournals("CUST-1002", JournalType.EMAIL);
		assertThat(bobEmails).anyMatch(j -> j.direction() == JournalDirection.OUTBOUND);
	}
}
