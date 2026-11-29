package com.example.emailreplieragent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Testcontainers
class EmailReplierFlowIntegrationTest {

	@Container
	static GenericContainer<?> container = new GenericContainer<>(DockerImageName.parse("alpine:latest"))
			.withCommand("sleep", "infinity");

	private MockMvc mockMvc;
	private final ObjectMapper objectMapper = new ObjectMapper();

	@BeforeEach
	void setUp(WebApplicationContext context) {
		this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
	}

	@Test
	void seededBrokerDataIsAccessibleAcrossEndpoints() throws Exception {
		assertThat(container.isRunning()).isTrue();

		mockMvc.perform(get("/api/customers/CUST-1001"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.firstName").value("Alice"))
				.andExpect(jsonPath("$.state").value("ACTIVE"))
				.andExpect(jsonPath("$.currency").value("EUR"))
				.andExpect(jsonPath("$.cashBalance").value(12450.0));

		mockMvc.perform(get("/api/investments/customer/CUST-1001/portfolio"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.currency").value("EUR"))
				.andExpect(jsonPath("$.holdings.length()").value(3))
				.andExpect(jsonPath("$.cashBalance").value(12450.0));

		mockMvc.perform(get("/api/orders/customer/CUST-1001").param("status", "REJECTED"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].symbol").value("TSLA"))
				.andExpect(jsonPath("$[0].rejectionReason").value("Insufficient cash balance"));

		mockMvc.perform(get("/api/journals/customer/CUST-1001").param("type", "EMAIL"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2));
	}

	@Test
	void fullBrokerTradingAndJournalFlowWorks() throws Exception {
		mockMvc.perform(post("/api/customers")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerNumber": "CUST-2001",
								  "firstName": "David",
								  "lastName": "Kim",
								  "email": "david.kim@example.com",
								  "phone": "+1-555-0201",
								  "riskProfile": "MODERATE"
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.currency").value("EUR"))
				.andExpect(jsonPath("$.cashBalance").value(0));

		mockMvc.perform(post("/api/orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerNumber": "CUST-2001",
								  "orderType": "DEPOSIT",
								  "totalAmount": 5000.00
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("EXECUTED"));

		mockMvc.perform(post("/api/orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerNumber": "CUST-2001",
								  "orderType": "BUY",
								  "investmentType": "STOCK",
								  "symbol": "GOOG",
								  "instrumentName": "Alphabet Inc.",
								  "quantity": 10,
								  "unitPrice": 150.00,
								  "exchange": "NASDAQ"
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("EXECUTED"))
				.andExpect(jsonPath("$.totalAmount").value(1500.0));

		mockMvc.perform(patch("/api/investments/symbol/GOOG/price")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "currentPrice": 175.00
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].unrealizedPnl").value(250.0));

		mockMvc.perform(get("/api/investments/customer/CUST-2001/portfolio"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cashBalance").value(3500.0))
				.andExpect(jsonPath("$.totalMarketValue").value(1750.0))
				.andExpect(jsonPath("$.totalUnrealizedPnl").value(250.0))
				.andExpect(jsonPath("$.totalAccountValue").value(5250.0));

		mockMvc.perform(post("/api/orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerNumber": "CUST-2001",
								  "orderType": "SELL",
								  "symbol": "GOOG",
								  "quantity": 4,
								  "unitPrice": 175.00
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("EXECUTED"));

		mockMvc.perform(get("/api/customers/CUST-2001"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cashBalance").value(4200.0));

		mockMvc.perform(post("/api/journals")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerNumber": "CUST-2001",
								  "type": "EMAIL",
								  "direction": "INBOUND",
								  "subject": "Order confirmation",
								  "content": "Can you confirm my GOOG trades?",
								  "author": "david.kim@example.com"
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.direction").value("INBOUND"))
				.andExpect(jsonPath("$.subject").value("Order confirmation"));

		mockMvc.perform(get("/api/journals/customer/CUST-2001").param("type", "NOTE"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(4));
	}

	@Test
	void blockedCustomerOrderIsRejectedAndErrorsAreHandled() throws Exception {
		mockMvc.perform(post("/api/orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerNumber": "CUST-1002",
								  "orderType": "WITHDRAWAL",
								  "totalAmount": 500.00
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("REJECTED"))
				.andExpect(jsonPath("$.rejectionReason").value("Customer account is BLOCKED: Pending source-of-funds verification"));

		mockMvc.perform(get("/api/journals/customer/CUST-1002").param("type", "NOTE"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2));

		mockMvc.perform(get("/api/investments/customer/CUST-9999/portfolio"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404));

		mockMvc.perform(post("/api/customers")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerNumber": "CUST-1001",
								  "firstName": "Duplicate",
								  "lastName": "User",
								  "email": "dup@example.com"
								}
								"""))
				.andExpect(status().isConflict());
	}

	@Test
	void customerStateAndKycGatingFlowsWork() throws Exception {
		mockMvc.perform(get("/api/customers").param("state", "BLOCKED"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@.customerNumber=='CUST-1002')].currency").value("EUR"));

		mockMvc.perform(post("/api/customers")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerNumber": "CUST-3001",
								  "firstName": "Elena",
								  "lastName": "Rossi",
								  "email": "elena.rossi@example.com",
								  "kycVerified": false,
								  "riskProfile": "CONSERVATIVE"
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.currency").value("EUR"))
				.andExpect(jsonPath("$.kycVerified").value(false));

		mockMvc.perform(post("/api/orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerNumber": "CUST-3001",
								  "orderType": "DEPOSIT",
								  "totalAmount": 2000.00
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("EXECUTED"));

		mockMvc.perform(post("/api/orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerNumber": "CUST-3001",
								  "orderType": "BUY",
								  "investmentType": "ETF",
								  "symbol": "VWCE",
								  "quantity": 5,
								  "unitPrice": 110.00
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("REJECTED"))
				.andExpect(jsonPath("$.rejectionReason").value("KYC verification is required before trading or withdrawing"));

		mockMvc.perform(patch("/api/customers/CUST-3001/state")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "state": "FROZEN",
								  "reason": "Manual review"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.state").value("FROZEN"))
				.andExpect(jsonPath("$.stateReason").value("Manual review"));

		mockMvc.perform(patch("/api/customers/CUST-3001/state")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "state": "ACTIVE",
								  "reason": "Review completed"
								}
								"""))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.state").value("ACTIVE"));
	}

	@Test
	void etfCashLifecycleAndJournalChannelFlowsWork() throws Exception {
		mockMvc.perform(post("/api/customers")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerNumber": "CUST-4001",
								  "firstName": "Lukas",
								  "lastName": "Weber",
								  "email": "lukas.weber@example.com",
								  "cashBalance": 1000.00
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.currency").value("EUR"))
				.andExpect(jsonPath("$.cashBalance").value(1000.0));

		MvcResult createdInvestment = mockMvc.perform(post("/api/investments")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerNumber": "CUST-4001",
								  "type": "ETF",
								  "symbol": "EUNL",
								  "name": "iShares Core MSCI World",
								  "quantity": 10,
								  "purchasePrice": 80.00,
								  "expenseRatio": 0.0020
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.type").value("ETF"))
				.andExpect(jsonPath("$.expenseRatio").value(0.002))
				.andReturn();

		long investmentId = objectMapper.readTree(createdInvestment.getResponse().getContentAsString()).get("id").asLong();

		mockMvc.perform(get("/api/investments/" + investmentId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.symbol").value("EUNL"));

		MvcResult buyOrder = mockMvc.perform(post("/api/orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerNumber": "CUST-4001",
								  "orderType": "BUY",
								  "investmentType": "ETF",
								  "symbol": "EUNL",
								  "instrumentName": "iShares Core MSCI World",
								  "quantity": 10,
								  "unitPrice": 90.00,
								  "expenseRatio": 0.0020
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("EXECUTED"))
				.andReturn();

		String buyOrderNumber = objectMapper.readTree(buyOrder.getResponse().getContentAsString()).get("orderNumber").asText();

		mockMvc.perform(get("/api/orders/" + buyOrderNumber))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.orderNumber").value(buyOrderNumber))
				.andExpect(jsonPath("$.symbol").value("EUNL"));

		mockMvc.perform(get("/api/investments/customer/CUST-4001"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].quantity").value(20.0))
				.andExpect(jsonPath("$[0].purchasePrice").value(85.0));

		mockMvc.perform(post("/api/orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerNumber": "CUST-4001",
								  "orderType": "DIVIDEND",
								  "symbol": "EUNL",
								  "totalAmount": 50.00
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("EXECUTED"));

		mockMvc.perform(post("/api/orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerNumber": "CUST-4001",
								  "orderType": "FEE",
								  "totalAmount": 10.00
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("EXECUTED"));

		mockMvc.perform(post("/api/orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerNumber": "CUST-4001",
								  "orderType": "WITHDRAWAL",
								  "totalAmount": 40.00
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("EXECUTED"));

		mockMvc.perform(get("/api/customers/CUST-4001"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.cashBalance").value(100.0));

		mockMvc.perform(post("/api/orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerNumber": "CUST-4001",
								  "orderType": "SELL",
								  "symbol": "EUNL",
								  "quantity": 25,
								  "unitPrice": 90.00
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("REJECTED"))
				.andExpect(jsonPath("$.rejectionReason").value("Insufficient holdings for EUNL"));

		mockMvc.perform(post("/api/orders")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerNumber": "CUST-4001",
								  "orderType": "SELL",
								  "symbol": "EUNL",
								  "quantity": 20,
								  "unitPrice": 95.00
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.status").value("EXECUTED"));

		mockMvc.perform(get("/api/investments/customer/CUST-4001"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(0));

		mockMvc.perform(post("/api/journals")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerNumber": "CUST-4001",
								  "type": "SMS",
								  "direction": "OUTBOUND",
								  "content": "Your EUNL sale settled in EUR.",
								  "author": "broker-sms"
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.type").value("SMS"))
				.andExpect(jsonPath("$.direction").value("OUTBOUND"));

		mockMvc.perform(post("/api/journals")
						.contentType(MediaType.APPLICATION_JSON)
						.content("""
								{
								  "customerNumber": "CUST-4001",
								  "type": "NOTE",
								  "content": "Manual follow-up completed",
								  "author": "advisor-1"
								}
								"""))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.direction").value("INTERNAL"));

		mockMvc.perform(get("/api/journals/customer/CUST-4001").param("type", "SMS"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1));
	}
}
