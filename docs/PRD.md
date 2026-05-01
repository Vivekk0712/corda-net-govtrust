# Product Requirements Document (PRD): GovTrust

## 1. Project Overview
**Product Name:** GovTrust: Autonomous Procurement & Audit Network
**Tagline:** Bridging immutable ledger technology with intelligent, multi-agent oversight for public fund tracking.
**Primary Use Case:** School Transport Operations & EdTech Funding 

**Problem Statement:**
Public fund flow currently relies on fragmented, isolated databases and manual, retrospective auditing. This leads to a lack of transparency, high vulnerability to tampering, and delayed fraud detection. 

**Solution:**
GovTrust provides an end-to-end, tamper-proof ledger with multi-role access. It replaces isolated databases with a Corda Distributed Ledger (DLT) for immutable record-keeping, and replaces manual auditing with a Multi-Agent RAG system that automatically evaluates every transaction against complex government procurement policies in real-time.

---

## 2. User Roles & Access Levels
*   **Admin (The Treasury / City Council):** Initiates transactions and allocates funds to verified vendors. Requires a simple, secure portal to disburse money.
*   **Vendor (The Contractor / Tech Agency):** The recipient of the funds (e.g., a company installing school bus GPS systems). Represented on the ledger via a dedicated node, but does not require a UI for the hackathon demo.
*   **Auditor (The Watchdog):** Has passive, read-only access to the entire ledger flow. Requires a real-time dashboard to monitor transactions and review AI-generated audit reports for flagged inconsistencies.

---

## 3. System Architecture & Tech Stack

### Layer 1: The Immutable Ledger
*   **Tech:** Corda (Java/Kotlin)
*   **Function:** Peer-to-peer state machine. Defines the `FundState` and hardcoded smart contracts. Creates the cryptographic single source of truth.

### Layer 2: The Middleware Bridge
*   **Tech:** Java/Spring Boot
*   **Function:** Acts as an RPC client connected to the Corda Auditor Node. Exposes REST API endpoints to securely bridge the frontend and the AI orchestrator with the locked-down ledger.

### Layer 3: The AI Orchestrator (Multi-Agent RAG)
*   **Tech:** Python, LangGraph, Gemini LLM, Supabase (pgvector), LangSmith
*   **Function:** 
    *   Listens for new transactions.
    *   Retrieves relevant procurement policies from Supabase.
    *   Evaluates the transaction using Gemini.
    *   Outputs a strict JSON verdict (Approved/Flagged with citations).

### Layer 4: The Presentation & Analytics
*   **Tech:** React + Vite, Grafana
*   **Function:** 
    *   **React:** Provides the interactive UI for the Treasury (to send money) and Auditor (to view the live feed and AI reports).
    *   **Grafana:** Embedded macro-dashboard for visualizing high-level financial metrics (e.g., total funds disbursed, flag rates).

---

## 4. User Stories

### Treasury (Admin)
*   *As a Treasury Admin, I want to* select a vendor and input a payment amount *so that* I can officially initiate a government contract payment.
*   *As a Treasury Admin, I want to* receive instant confirmation that the transaction has been mathematically secured on the ledger *so that* I know the record is tamper-proof.

### Auditor
*   *As an Auditor, I want to* see a real-time, auto-updating feed of all government transactions *so that* I have complete visibility over public fund flow.
*   *As an Auditor, I want* the system to automatically highlight suspicious transactions *so that* I do not have to manually calculate compliance limits.
*   *As an Auditor, I want to* click on a flagged transaction and read a plain-English explanation citing specific policy violations *so that* I have the legal grounds to halt the contract.

---

## 5. Core Features & Implementation Details

### Feature 1: The "Unhackable" Receipt (Corda DLT)
*   **Requirement:** Implement a basic Corda network with a `TreasuryNode` and `AuditorNode`.
*   **Data Model:** `FundState` must track `transaction_id`, `sender`, `receiver`, `amount`, `category`, and `timestamp`.
*   **Logic:** Smart contract must enforce that only the Treasury can issue a new `FundState`.

### Feature 2: Real-Time Policy Ingestion (RAG)
*   **Requirement:** Populate a Supabase vector database with mock government policy PDFs.
*   **Data Strategy:** Use LLMs to generate 3 mock PDFs (Financial Limits, Vendor Compliance, Service Level Agreements) focused on school transport funding. Chunk and embed these documents securely.

### Feature 3: The AI Audit Taskforce (LangGraph)
*   **Requirement:** Build a multi-agent workflow triggered by the Spring Boot bridge.
*   **Agent 1 (Observer):** Parses incoming transaction JSON.
*   **Agent 2 (Researcher):** Queries Supabase based on transaction metadata.
*   **Agent 3 (Chief Auditor):** Evaluates parsed data vs. retrieved policy. Must output a strict JSON response including `status`, `confidence_score`, `violation_reason`, and `cited_clauses`.

### Feature 4: The Split-Screen Demo UI
*   **Requirement:** Develop two separate React views (Treasury Portal and Auditor Portal) designed to be shown side-by-side during the pitch.
*   **UI Components:** 
    *   Clean submission form (Treasury).
    *   Dynamic live-feed cards with status pills (Auditor).
    *   Expandable "AI Audit Report" accordion for flagged items.

---

## 6. Integration Contract (API Standard)

To allow parallel development across the team, all components (Spring Boot, Python APIs, and React Frontend) must adhere strictly to this JSON format for moving transaction data:
```json
{
  "transaction_id": "tx-10492",
  "sender_id": "gov_treasury_01",
  "receiver_id": "vendor_transit_tech",
  "amount": 120000,
  "category": "software_infrastructure",
  "timestamp": "2026-05-01T14:30:00Z",
  "audit_status": "pending | approved | flagged",
  "audit_details": {
      "reason": "null | string",
      "citation": "null | string"
  }
}
---

## 7. Demo Flow (The Golden Path)
The Setup: Present the architecture diagram. Explain the "Split-Screen" (Treasury on the left, Auditor on the right).

The Good Actor: Treasury sends $25,000 for standard software licenses. The transaction instantly appears on the Auditor screen, processes through the AI, and receives a green [APPROVED] badge.

The Bad Actor: Treasury attempts to send $150,000 to a Tier 2 vendor as an upfront advance.

The Catch: The transaction hits the Auditor screen, processes, and immediately flashes a red [FLAGGED] badge.

The Proof: The presenter clicks the flagged transaction, revealing the AI's explanation citing the exact mock PDF rule (e.g., "Violates Section 4.1: Advance payments to Tier 2 vendors cannot exceed $50,000").

The Flex: Show the LangSmith trace to the judges to prove the AI actually reasoned through the PDFs, rather than running a hardcoded if/else statement. Show the Grafana dashboard for high-level analytics.