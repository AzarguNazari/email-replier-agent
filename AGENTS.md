# AGENTS.md

## Coding Rules
- no code comment
- always try to use the java record when a dto is uneed
- no @Autowire needed
- Keep the visibilty as package level when needed even controllers or service

## Tech Stack & Build
- **Java 25** (`java.version` in `pom.xml`), **Spring Boot 4.2.0**, **Spring Data JPA**, **H2** (in-memory), **Lombok**, **LangChain4j** (`1.24.0-beta34`), **Testcontainers**.
- If `JAVA_HOME` is not set to Java 25 in the shell, run Maven with:
  ```bash
  JAVA_HOME=/home/hazar/.sdkman/candidates/java/25.0.5.0+9-amzn ./mvnw test
  ```
- Integration tests (`EmailReplierFlowIntegrationTest`) use `@Testcontainers` (Docker must be available).

## Package Structure (Package-by-Feature)
All feature modules live under `com.example.emailreplieragent` with package-private controllers, services, repositories, entities, and internal DTOs:
- `common`: Shared error handling (`GlobalExceptionHandler`, `ApiError`), domain exceptions (`ResourceNotFoundException`, `BusinessRuleException`), and cross-module events (`BrokerActivityEvent`).
- `customer`: Customer accounts, KYC/account state (`ACTIVE`, `BLOCKED`, etc.), risk profile, and cash balance. Exposes `CustomerOperations` and `CustomerSummary` for other modules.
- `investment`: Single-table JPA hierarchy (`Investment`, `StockInvestment`, `EtfInvestment`), holdings, market price updates, and portfolio valuation. Exposes `InvestmentOperations` for other modules.
- `order`: Cash and trade order placement/querying (`DEPOSIT`, `WITHDRAWAL`, `FEE`, `DIVIDEND`, `BUY`, `SELL`).
- `journal`: Customer communication and internal audit logs (`EMAIL`, `CHAT`, `SMS`, `NOTE` with `INBOUND`, `OUTBOUND`, `INTERNAL` directions).

### Module Boundaries
- Do not inject another module's repository, service, or entity directly.
- Cross-module synchronous calls go through public `*Operations` interfaces (`CustomerOperations`, `InvestmentOperations`).
- Cross-module side effects use Spring application events (`BrokerActivityEvent`).

## Domain & Trading Workflow
1. **Customer Onboarding & State** (`/api/customers`): Customers are created with a `customerNumber`, `riskProfile`, and `0` cash balance. Account state (`CustomerState`) and `kycVerified` gate trading/withdrawals.
2. **Order Execution** (`/api/orders` -> `OrderService.placeOrder`):
   - Validates request fields and resolves `totalAmount` (`quantity * unitPrice` for `BUY`/`SELL`, `request.totalAmount()` otherwise).
   - Checks eligibility via `CustomerOperations.getRequiredCustomer(...)`: account must be `ACTIVE`; `BUY`/`SELL`/`WITHDRAWAL` require `kycVerified`; `BUY`/`WITHDRAWAL`/`FEE` require sufficient `cashBalance`; `SELL` requires sufficient held quantity via `InvestmentOperations.getQuantityHeld(...)`.
   - Ineligible orders are persisted with `OrderStatus.REJECTED` and `rejectionReason` (still returning `201 Created`).
   - Eligible orders update cash (`creditCash`/`debitCash`) and holdings (`addOrIncreasePosition`/`reducePosition`) and are persisted as `OrderStatus.EXECUTED`.
   - Every saved order (executed or rejected) publishes a `BrokerActivityEvent`.
3. **Activity Journaling** (`/api/journals` & `JournalService.onBrokerActivity`):
   - `JournalService` listens for `BrokerActivityEvent` and automatically writes an `INTERNAL` `NOTE` journal entry for the customer.
   - Inbound/outbound customer messages (`EMAIL`, `CHAT`, `SMS`) are stored via `/api/journals`.
4. **Portfolio & Market Prices** (`/api/investments`):
   - `PATCH /api/investments/symbol/{symbol}/price` updates `currentPrice` across all holdings for that symbol.
   - `GET /api/investments/customer/{customerNumber}/portfolio` aggregates cash balance, total cost, market value, unrealized PnL, and total account value.
5. **Seed Data**: `src/main/resources/data.sql` seeds customers (`CUST-1001`..`CUST-1003`), investments, orders, and journals at startup (`spring.jpa.defer-datasource-initialization=true`).
