```mermaid
flowchart TB
    Client["Client (REST / HTTP)"]

    subgraph API["API Layer"]
        Controllers["Feature Controllers\n(/api/agent, /api/customers, /api/investments, /api/orders, /api/journals)"]
    end

    subgraph Agent["AI Agent Layer (LangChain4j)"]
        AgentSvc["AgentService"]
        SupportAgent["CustomerSupportAgent\n(@AiService)"]
        LLM["LLM Provider\n(DeepSeek / OpenAI)"]
        Tools["Agent Tools\n(Customer, Investment, Order, Journal)"]
    end

    subgraph Domain["Modular Domain Layer (Package-by-Feature)"]
        Customer["Customer Module\n(Account, KYC, Cash)"]
        Investment["Investment Module\n(Holdings, Portfolio, Prices)"]
        Order["Order Module\n(Trade & Cash Execution)"]
        Journal["Journal Module\n(Comms & Audit Log)"]
        Events(("Spring Events\nBrokerActivityEvent"))
    end

    DB[("H2 Database\n(Spring Data JPA)")]

    Client --> Controllers
    Controllers --> AgentSvc
    Controllers --> Domain

    AgentSvc --> SupportAgent
    SupportAgent <--> LLM
    SupportAgent --> Tools
    Tools --> Domain

    Order --> Customer
    Order --> Investment
    Order -.->|publishes| Events
    Events -.->|listens| Journal

    Domain --> DB
```
