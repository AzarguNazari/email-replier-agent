package com.example.emailreplieragent.agent.rag;

import com.example.emailreplieragent.agent.tools.PolicyExcerpt;
import com.example.emailreplieragent.agent.tools.PolicyTools;
import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class PolicyRagIntegrationTest {

	@MockitoBean
	private ChatModel chatModel;

	@Autowired
	private PolicyTools policyTools;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp(WebApplicationContext context) {
		this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
	}

	@Test
	void companyPolicyToolReturnsRelevantSourceOfFundsExcerpts() {
		List<PolicyExcerpt> excerpts = policyTools.companyPolicy(
				"Why was my withdrawal rejected because my account is blocked pending source of funds verification?"
		);

		assertThat(excerpts).isNotEmpty();
		assertThat(excerpts).allSatisfy(excerpt -> {
			assertThat(excerpt.source()).isNotBlank();
			assertThat(excerpt.text()).isNotBlank();
			assertThat(excerpt.score()).isGreaterThanOrEqualTo(0.5);
		});
		assertThat(excerpts).anyMatch(excerpt -> {
			String text = excerpt.text().toLowerCase();
			return text.contains("source-of-funds") || text.contains("source of funds");
		});
		assertThat(excerpts).anyMatch(excerpt -> excerpt.source().contains("01-account-verification"));
	}

	@Test
	void agentExecutesCompanyPolicyTool() throws Exception {
		ToolExecutionRequest policyCall = ToolExecutionRequest.builder()
				.id("policy-call-1")
				.name("companyPolicy")
				.arguments("{\"query\":\"What is the processing time for a SEPA withdrawal?\"}")
				.build();
		ChatResponse firstTurn = ChatResponse.builder()
				.aiMessage(AiMessage.from(List.of(policyCall)))
				.build();
		ChatResponse finalTurn = ChatResponse.builder()
				.aiMessage(AiMessage.from("A SEPA EUR transfer is normally credited on the next business day."))
				.build();

		when(chatModel.chat(any(ChatRequest.class))).thenReturn(firstTurn, finalTurn);

		mockMvc.perform(post("/api/agent/reply")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerNumber": "CUST-1001",
								  "channel": "EMAIL",
								  "subject": "SEPA withdrawal timing",
								  "message": "How long does a SEPA withdrawal take?"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.customerNumber").value("CUST-1001"))
				.andExpect(jsonPath("$.reply").value("A SEPA EUR transfer is normally credited on the next business day."));
	}

	@Test
	void blankPolicyQueryIsRejected() {
		assertThatThrownBy(() -> policyTools.companyPolicy(" "))
				.isInstanceOf(IllegalArgumentException.class);
	}
}
