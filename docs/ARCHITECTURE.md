# Architecture Specification Document: GovTrust

**Version:** 1.0 (Hackathon Edition)  
**Project:** GovTrust - Autonomous Procurement & Audit Network  
**Tech Stack:** React + Vite, Spring Boot (Java), Python (LangGraph), Supabase (pgvector), Corda DLT, Gemini LLM.

---

## 1. System Overview

GovTrust is a four-tiered distributed application designed to mathematically secure public fund disbursements while applying real-time, LLM-driven legal auditing. 

The architecture strictly decouples the immutable ledger (Corda) from the probabilistic reasoning engine (Multi-Agent RAG), using a robust middleware bridge (Spring Boot) to coordinate state changes.

---

## 2. High-Level Architecture Diagram
```mermaid
graph TD
    subgraph Presentation Layer [Layer 4: Presentation]
        TP[Treasury Portal <br> React/Vite]
        AP[Auditor Portal <br> React/Vite]
        GD[Grafana Dashboard]
    end

    subgraph Orchestration Layer [Layer 3: AI Orchestrator]
        API_PY[Python API <br> FastAPI/Flask]
        LG[LangGraph Multi-Agent]
        LLM((Gemini LLM))
        Supa[(Supabase Vector DB <br> Policy PDFs)]
    end

    subgraph Integration Layer [Layer 2: Middleware]
        SB[Spring Boot REST API]
        RPC[Corda RPC Client]
    end

    subgraph Ledger Layer [Layer 1: Corda DLT]
        TN((Treasury Node))
        AN((Auditor Node))
        VN((Vendor Node))
    end

    %% Connections
    TP -->|POST /initiate-tx| SB
    SB -->|RPC Call| TN
    TN <-->|Peer-to-Peer Flow| VN
    TN <-->|CC'd State| AN
    
    AN -->|Vault Update Event| RPC
    RPC -->|Webhook / Event| API_PY
    
    API_PY --> LG
    LG <-->|Query| Supa
    LG <-->|Reasoning| LLM
    API_PY -->|SSE / Websocket| AP
    GD -.->|Reads Metrics| Supa

3. Layer-by-Layer Component Breakdown
Layer 1: The Ledger (Corda DLT)
The foundation of trust. Corda operates a "need-to-know" peer-to-peer network rather than a global broadcast gossip protocol.

State (FundState.kt): The unspent transaction output (UTXO) representing the money. Contains amount, sender, recipient, category.

Contract (FundContract.kt): The deterministic JVM bytecode that verifies the transaction is structurally valid (e.g., amount > 0, required signatures are present).

Flows (IssuePaymentFlow.kt): The business logic orchestrating the cryptographic handshake between the Treasury Node and the Vendor Node, while simultaneously notarizing and CC'ing the Auditor Node.

Layer 2: The Middleware Bridge (Spring Boot)
Corda nodes are highly secure JVM environments that do not natively speak REST to modern frontends. The Spring Boot application acts as the translator.

Corda RPC Connection: Maintains a persistent CordaRPCConnection to the Auditor Node to listen for vault updates.

Treasury API: Exposes endpoints for the React frontend to trigger Corda flows safely.

Event Publisher: When a new FundState is committed to the Auditor's vault, Spring Boot wraps the Corda state into a standardized JSON payload and pushes it to the AI Orchestrator.

Layer 3: The AI Orchestrator (Python & LangGraph)
The cognitive engine. It receives verified but legally unevaluated transactions and runs them through a multi-agent RAG pipeline.

Knowledge Base (Supabase pgvector): Stores chunked embeddings of mock government procurement policies.

Multi-Agent Workflow (LangGraph):

State Definition: Defines a TransactionAuditState containing the raw JSON, retrieved documents, and the final verdict.

Node 1 (Retriever): Takes the category and vendor_tier from the JSON, generates a semantic search query, and fetches top-k rules from Supabase.

Node 2 (Evaluator - Gemini): Ingests the transaction data and the strict legal text. Uses zero-shot chain-of-thought prompting to determine if the transaction violates the retrieved rules.

Node 3 (Formatter): Formats the LLM output into the strict Integration Contract JSON.

Layer 4: Presentation (React + Vite & Grafana)
The user experience layer, cleanly split by role.

Treasury UI: A standard transactional form. Dispatches actions to the Spring Boot API.

Auditor UI: A reactive feed. Uses Server-Sent Events (SSE) or simple short-polling to the Python API to instantly display incoming transactions and their associated AI Audit badges.

Grafana: Pointed at a relational table in Supabase to visualize aggregate metrics (e.g., "Total Fraud Prevented," "Volume by Category") for the "wow" factor during the pitch.

4. Sequence Diagram: The Golden Path
This details the exact chronological flow of data when a transaction occurs during your demo.

sequenceDiagram
    autonumber
    actor Admin as Treasury (UI)
    participant SB as Spring Boot (API)
    participant Corda as Corda Network
    participant Agent as LangGraph (Python)
    participant Supa as Supabase (Vector)
    participant LLM as Gemini
    actor Auditor as Auditor (UI)

    Admin->>SB: POST /payment {amount: 120k, vendor: Acme}
    SB->>Corda: RPC: Start IssuePaymentFlow
    Corda-->>Corda: Verify Contract & Sign
    Corda-->>SB: Success: State Committed
    SB-->>Admin: 200 OK (Transaction Locked)
    
    Corda->>SB: Event: New Vault Update (Auditor Node)
    SB->>Agent: Webhook: Process New Transaction JSON
    
    Agent->>Supa: Query: "Limits for Acme category"
    Supa-->>Agent: Return: "Max limit is 100k"
    
    Agent->>LLM: Prompt: [Tx Data] + [Legal Rules]
    LLM-->>Agent: JSON: {status: flagged, reason: "Exceeds 100k limit"}
    
    Agent-->>Auditor: SSE Push: Render Flagged Card with Details

5. Security & Trust Posture
Immutability: Handled purely by Corda. Once the FundState is committed, neither the database admin nor the backend developers can alter the record without breaking the cryptographic hash chain.

Deterministic Evaluation: The LangGraph agent is restricted to generating verdicts only based on the context retrieved from Supabase (RAG). This prevents the LLM from hallucinating legal rules.

Separation of Concerns: The AI cannot alter the ledger. It acts purely as a deterministic observer and alerting system. If the AI goes offline, the ledger continues to function securely (failing open to manual audit).

6. Hackathon Execution Strategy (The "Shortcuts")
To ensure completion within the hackathon time limit:

Mock the Vendor Node: Do not build a UI for the vendor. The Vendor Node exists in the Corda network purely to auto-sign transactions via a default workflow.

Use pgvector: Instead of setting up a separate vector database like Pinecone, use Supabase which gives you standard Postgres, pgvector, and Auth all in one platform.

Bypass WebSockets if needed: If WebSockets or Server-Sent Events (SSE) take too long to configure between Python and React, use aggressive short-polling (e.g., setInterval fetching every 2 seconds) on the Auditor UI. It simulates real-time perfectly for a 5-minute demo.