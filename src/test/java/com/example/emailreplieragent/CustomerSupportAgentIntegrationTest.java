package com.example.emailreplieragent;

import com.example.emailreplieragent.agent.tools.CustomerTools;
import com.example.emailreplieragent.agent.tools.InvestmentTools;
import com.example.emailreplieragent.agent.tools.JournalTools;
import com.example.emailreplieragent.agent.tools.OrderTools;
import com.example.emailreplieragent.customer.CustomerState;
import com.example.emailreplieragent.customer.CustomerSummary;
import com.example.emailreplieragent.investment.PortfolioSummary;
import com.example.emailreplieragent.journal.JournalDirection;
import com.example.emailreplieragent.journal.JournalSummary;
import com.example.emailreplieragent.journal.JournalType;
import com.example.emailreplieragent.order.OrderStatus;
import com.example.emailreplieragent.order.OrderSummary;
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

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class CustomerSupportAgentIntegrationTest {

	@MockitoBean
	private ChatModel chatModel;

	@Autowired
	private CustomerTools customerTools;

	@Autowired
	private InvestmentTools investmentTools;

	@Autowired
	private OrderTools orderTools;

	@Autowired
	private JournalTools journalTools;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp(WebApplicationContext context) {
		this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
	}

	@Test
	void toolsQuerySeededCustomerInvestmentOrderAndJournalData() {
		CustomerSummary bob = customerTools.findCustomerByEmail("bob.vance@example.com");
		assertThat(bob.customerNumber()).isEqualTo("CUST-1002");
		assertThat(bob.state()).isEqualTo(CustomerState.BLOCKED);
		assertThat(bob.stateReason()).isEqualTo("Pending source-of-funds verification");

		PortfolioSummary portfolio = investmentTools.getPortfolio("CUST-1001");
		assertThat(portfolio.holdings()).hasSize(3);
		assertThat(investmentTools.getQuantityHeld("CUST-1001", "AAPL")).isEqualByComparingTo("15");

		List<OrderSummary> rejectedOrders = orderTools.getCustomerOrders("CUST-1002", OrderStatus.REJECTED);
		assertThat(rejectedOrders).hasSize(1);
		assertThat(rejectedOrders.getFirst().orderNumber()).isEqualTo("ORD-100008");
		assertThat(rejectedOrders.getFirst().rejectionReason()).contains("BLOCKED");

		List<JournalSummary> notes = journalTools.getCustomerJournals("CUST-1002", JournalType.NOTE);
		assertThat(notes).isNotEmpty();
		assertThat(notes.getFirst().direction()).isEqualTo(JournalDirection.INTERNAL);
	}

	@Test
	void agentEndpointExecutesToolsAndRepliesToCustomerInquiry() throws Exception {
		ToolExecutionRequest getCustomerCall = ToolExecutionRequest.builder()
				.id("call-1")
				.name("getCustomerByNumber")
				.arguments("{\"customerNumber\":\"CUST-1002\"}")
				.build();
		ToolExecutionRequest getOrdersCall = ToolExecutionRequest.builder()
				.id("call-2")
				.name("getCustomerOrders")
				.arguments("{\"customerNumber\":\"CUST-1002\",\"status\":\"REJECTED\"}")
				.build();
		ToolExecutionRequest logReplyCall = ToolExecutionRequest.builder()
				.id("call-3")
				.name("logCustomerReply")
				.arguments("{\"customerNumber\":\"CUST-1002\",\"type\":\"EMAIL\",\"subject\":\"Re: Withdrawal blocked\",\"content\":\"Your withdrawal ORD-100008 was rejected because your account is BLOCKED pending source-of-funds verification.\"}")
				.build();

		ChatResponse firstTurn = ChatResponse.builder()
				.aiMessage(AiMessage.from(List.of(getCustomerCall, getOrdersCall)))
				.build();
		ChatResponse secondTurn = ChatResponse.builder()
				.aiMessage(AiMessage.from(List.of(logReplyCall)))
				.build();
		ChatResponse finalTurn = ChatResponse.builder()
				.aiMessage(AiMessage.from("Hello Bob, your withdrawal ORD-100008 was rejected because your account is currently BLOCKED pending source-of-funds verification."))
				.build();

		when(chatModel.chat(any(ChatRequest.class)))
				.thenReturn(firstTurn, secondTurn, finalTurn);

		mockMvc.perform(post("/api/agent/reply")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerEmail": "bob.vance@example.com",
								  "channel": "EMAIL",
								  "subject": "Withdrawal blocked",
								  "message": "Why was my 2500 EUR withdrawal rejected?"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.customerNumber").value("CUST-1002"))
				.andExpect(jsonPath("$.reply").value("Hello Bob, your withdrawal ORD-100008 was rejected because your account is currently BLOCKED pending source-of-funds verification."));

		List<JournalSummary> bobEmails = journalTools.getCustomerJournals("CUST-1002", JournalType.EMAIL);
		assertThat(bobEmails).hasSize(1);
		assertThat(bobEmails.getFirst().direction()).isEqualTo(JournalDirection.OUTBOUND);
		assertThat(bobEmails.getFirst().content()).contains("ORD-100008");
	}

	@Test
	void agentSendsVisibleToolErrorsAndArgumentErrorsToLlm() throws Exception {
		ToolExecutionRequest missingOrderCall = ToolExecutionRequest.builder()
				.id("call-missing")
				.name("getOrderByNumber")
				.arguments("{\"orderNumber\":\"ORD-999999\"}")
				.build();
		ToolExecutionRequest invalidArgsCall = ToolExecutionRequest.builder()
				.id("call-bad-args")
				.name("getCustomerOrders")
				.arguments("{\"customerNumber\":\"CUST-1002\",\"status\":\"INVALID_STATUS\"}")
				.build();

		ChatResponse firstTurn = ChatResponse.builder()
				.aiMessage(AiMessage.from(List.of(missingOrderCall, invalidArgsCall)))
				.build();
		ChatResponse finalTurn = ChatResponse.builder()
				.aiMessage(AiMessage.from("I could not find order ORD-999999. Please double-check the order number."))
				.build();

		when(chatModel.chat(any(ChatRequest.class)))
				.thenReturn(firstTurn, finalTurn);

		mockMvc.perform(post("/api/agent/reply")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerNumber": "CUST-1002",
								  "message": "Check order ORD-999999"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.reply").value("I could not find order ORD-999999. Please double-check the order number."));
	}
}
