```mermaid
flowchart LR
    U[User sends email] --> EC[Email client]
    EC -->|POST /api/agent/reply| API[Agent API]

    API --> AG[CustomerSupportAgent\nLLM]

    AG -->|domain tools| T[Customer / Investment / Order / Journal tools]
    T --> D[(Domain data)]
    D --> T

    AG -->|policy tool| PT[PolicyTools.companyPolicy]
    PT -->|semantic search| VS[(In-memory embedding store)]

    PD[Company policy docs\nclasspath:company-policy] -->|Apache Tika + splitter| ING[PolicyRagConfiguration\ningestion]
    ING -->|BGE embeddings| VS

    T --> AG
    PT --> AG

    AG -->|final decision| R[Reply]
    R --> API
    API --> EC
    EC --> U
```
