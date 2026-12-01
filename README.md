```mermaid
flowchart LR
    U[User sends email] --> EC[Email client]
    EC -->|POST /api/agent/reply| API[Agent API]

    API --> AG[CustomerSupportAgent\nLLM]

    AG -->|uses tools| T[Customer / Investment / Order / Journal tools]
    T --> D[(Domain data)]
    D --> T
    T --> AG

    AG -->|final decision| R[Reply]
    R --> API
    API --> EC
    EC --> U
```