# Implementation Plan: Role 2 (The AI Orchestrator)
**Assignee:** The Python / AI Specialist
**Core Mission:** Build the "Brain" of the operation. You are responsible for the Multi-Agent RAG system that instantly evaluates government transactions against complex procurement laws.

As Role 2, you have the most "wow factor" deliverables. While Dev 1 is fighting blockchain configurations, you can start building the AI logic immediately using mock data. **Your primary strategy is to use LangGraph for stateful agent logic and rely on structured LLM outputs.**

Here is your hour-by-hour, tactical battle plan.

---

## 1. Environment & Database Setup (Hours 1-3)

Do not waste time setting up local vector databases like Chroma or Milvus. Use Supabase to get a production-ready Postgres database with `pgvector` instantly.

### The Python Environment
*   **Action:** Create a new Python virtual environment (`python -m venv venv`).
*   **Dependencies:** `pip install fastapi uvicorn langgraph langchain-google-genai supabase pydantic langsmith`
*   **API Keys Needed:** Google Gemini API Key, Supabase URL & Key, LangSmith API Key.

### The Supabase Vector DB
*   **Action:** Create a free Supabase project.
*   **Database:** Enable the `pgvector` extension in the Supabase SQL editor: `create extension if not exists vector;`
*   **Table Setup:** Create a table for your documents:
    ```sql
    create table gov_policies (
      id bigserial primary key,
      content text,
      metadata jsonb,
      embedding vector(768) -- Gemini embedding dimension
    );
    ```

---

## 2. The RAG Pipeline: Ingestion (Hours 3-8)

Your AI needs to know the law before it can audit the transactions. 

### Step A: Generate Mock Data
*   **Action:** Do NOT use real PDFs. Open a separate Gemini chat and say: *"Write a 3-page plain text government policy document regarding Public Tech Procurement. Include specific mathematical limits on vendor tiers, advance payments, and hardware."* 
*   Save these as 3 text files in your project directory.

### Step B: Chunking and Embedding
*   **Action:** Write a Python script (`ingest.py`) that reads these text files.
*   **Chunking:** Use LangChain's `RecursiveCharacterTextSplitter` (chunk size ~1000, overlap ~200) to break the text into digestible pieces.
*   **Embedding:** Use Gemini's embedding model (`models/text-embedding-004`) to convert the text chunks into vectors.
*   **Storage:** Push the text, metadata (e.g., `{"source": "Finance_Limits_2026"}`), and vectors up to your Supabase table. *Once this script runs once, you never have to run it again.*

---

## 3. The Multi-Agent Orchestrator (Hours 8-16)

This is the core of your backend. You will use **LangGraph** to create a directed graph of AI agents.

### Step A: Define the State
In LangGraph, agents pass a "State" dictionary to each other.
```python
from typing import TypedDict, List

class AuditState(TypedDict):
    transaction_data: dict     # The raw JSON from Dev 1
    retrieved_policies: List[str] # Context pulled from Supabase
    audit_result: dict         # The final JSON output

Step B: Build the Nodes (Agents)
Create three separate Python functions that act as your nodes.

Node 1: parse_transaction

Reads the incoming transaction_data and extracts keywords (e.g., "Tier 2 Vendor", "150000").

Node 2: retrieve_rules

Takes the keywords, embeds them, and queries Supabase for the top 3 most similar policy chunks. Appends these to retrieved_policies.

Node 3: chief_auditor (The Gemini LLM)

This is the heavy lifter. Inject the transaction_data and the retrieved_policies into a prompt.

Crucial Hackathon Flex: Force Gemini to output Strict JSON using Pydantic.

Python
    from pydantic import BaseModel, Field
    
    class AuditVerdict(BaseModel):
        status: str = Field(description="Must be 'approved' or 'flagged'")
        reason: str = Field(description="Detailed explanation of the verdict")
        citation: str = Field(description="The exact document name and text snippet used to make the decision")
    ```
    *   Use `llm.with_structured_output(AuditVerdict)` to guarantee the React frontend (Dev 3) never receives broken text.

### Step C: Compile the Graph
Wire the nodes together: `START -> parse_transaction -> retrieve_rules -> chief_auditor -> END`.

---

## 4. The API Bridge & Tracing (Hours 16-20)

You need to expose your LangGraph workflow so Dev 1 (Spring Boot) and Dev 3 (React) can interact with it.

### Step A: The FastAPI Webhook
Create `main.py` and set up an endpoint that listens for Dev 1's Spring Boot server.
```python
from fastapi import FastAPI
from pydantic import BaseModel

app = FastAPI()

class TransactionPayload(BaseModel):
    transaction_id: str
    sender_id: str
    receiver_id: str
    amount: int
    category: str

@app.post("/api/audit")
async def process_transaction(payload: TransactionPayload):
    # 1. Feed payload into your LangGraph orchestrator
    inputs = {"transaction_data": payload.model_dump()}
    
    # 2. Run the graph
    final_state = app_graph.invoke(inputs)
    
    # 3. Return the exact JSON Dev 3 (React) is waiting for
    return final_state["audit_result"]
Step B: Enable LangSmith (The Secret Weapon)
Action: Set the environment variables: LANGCHAIN_TRACING_V2=true and LANGCHAIN_API_KEY=<your_key>.

Why? When you demo, LangSmith automatically records a beautiful, visual flowchart of exactly how your agents thought, what they retrieved, and what the prompt was. Showing this to the judges proves your AI is actually reasoning and not just running an if/else script.

5. The Golden JSON Contract
While you are building your graph, Dev 3 (React) is waiting for your data. You must guarantee that your FastAPI endpoint will ALWAYS return this exact structure, even if the AI fails:

If Approved:

JSON
{
  "transaction_id": "tx-10492",
  "audit_status": "approved",
  "audit_details": {
      "reason": "Transaction amount of $25,000 is within the permissible limits for software licenses.",
      "citation": null
  }
}
If Flagged:

JSON
{
  "transaction_id": "tx-10493",
  "audit_status": "flagged",
  "audit_details": {
      "reason": "Advance payment of $150,000 exceeds the maximum $50,000 limit for unverified Tier 2 vendors.",
      "citation": "Source: IT Vendor Eligibility Framework, Sec 4.1"
  }
}
Survival Checklist for Role 2
[ ] Mock PDFs are generated and successfully embedded into Supabase pgvector.

[ ] LangGraph successfully passes state from Node 1 to Node 3.

[ ] Gemini LLM is restricted to Structured JSON Output (Pydantic) and never outputs conversational text like "Here is the audit result:".

[ ] FastAPI server runs locally on port 8000 and successfully accepts POST requests.

[ ] LangSmith dashboard is actively logging your local agent runs.