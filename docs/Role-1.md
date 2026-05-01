# Implementation Plan: Role 1 (The DLT & Integration Lead)
**Assignee:** The Java / Backend Specialist
**Core Mission:** Build the immutable vault and the bridge that exposes it to the modern web.

As Role 1, you have the heaviest technical lift in the first 8 hours. Corda is notoriously strict, and its JVM ecosystem can be a headache to configure from scratch. **Your primary strategy is to use templates and isolate the blockchain logic from the web logic.**

Here is your hour-by-hour, tactical battle plan.

---

## 1. Technical Environment Setup (Hours 1-2)

Do not put Corda and Spring Boot in the same repository. Keep them strictly separated to avoid Gradle dependency hell.

### The Corda Network (The Ledger)
*   **Action:** DO NOT start from a blank folder. Clone the official [Corda CorDapp Bootcamp Template](https://github.com/corda/bootcamp-cordapp) (choose Kotlin for faster coding, or Java if you are more comfortable).
*   **Configuration:** Open the `build.gradle` and define your network nodes:
    *   `O=Notary, L=London, C=GB`
    *   `O=Treasury, L=New York, C=US`
    *   `O=Vendor, L=Paris, C=FR`
    *   `O=Auditor, L=Geneva, C=CH`

### The Middleware (Spring Boot)
*   **Action:** Go to Spring Initializr (start.spring.io).
*   **Stack:** Java 11 or 17, Spring Web, Spring Boot DevTools, Lombok.
*   **Dependency:** You will need to manually add the `corda-rpc` dependency to your `pom.xml` or `build.gradle` to talk to the Corda nodes.

---

## 2. Corda Implementation: State, Contract, Flow (Hours 2-10)

You need three files in your CorDapp. Keep them incredibly simple. The AI will handle the complex logic; Corda just needs to handle the math and the signatures.

### Step A: `FundState` (The Data)
Create a class that implements `LinearState`.
*   **Fields required:** `amount` (Integer/Long), `sender` (Party), `recipient` (Party), `category` (String), `linearId` (UniqueIdentifier).
*   **Participants:** This is crucial. The `participants` list determines who gets a copy of the transaction. It MUST return `listOf(sender, recipient, auditor)`. This is how you fulfill the "Auditor Observer" requirement.

### Step B: `FundContract` (The Rules)
Create a class that implements `Contract`.
*   **Command:** `Create`.
*   **Verification Rules (Keep it minimal for the hackathon):**
    1.  Amount must be greater than 0.
    2.  Sender cannot be the same as the recipient.
    3.  The transaction MUST have the `sender`'s cryptographic signature.

### Step C: `IssueFundFlow` (The Action)
This is the business logic that runs when the Treasury sends money.
*   **Initiator:** Builds the transaction, adds the `FundState`, adds the `Create` command, signs it, and initiates a session with the Vendor and Auditor.
*   **Finalization:** Calls `FinalityFlow` to get the Notary's signature and distribute the locked transaction to the Treasury, Vendor, and Auditor vaults.

*Hackathon Checkpoint: Run the `./gradlew deployNodes` command and start the mock network. Use the Corda CRaSH terminal to manually issue a payment from Treasury to Vendor. If it succeeds, your blockchain is done. Do not touch it again.*

---

## 3. Spring Boot Middleware (Hours 10-16)

Now you build the API wrapper so the React frontend (Role 3) and the Python AI (Role 2) can interact with Corda.

### Step A: The RPC Connection
Create a `@Service` class called `CordaRPCService`. 
*   Configure it to connect to the **Auditor Node**'s RPC port (usually `localhost:10008`) and the **Treasury Node**'s RPC port.
*   Store the `CordaRPCOps` proxy object.

### Step B: The Frontend APIs (REST Controllers)
Create `TreasuryController.java` to serve the React frontend.
*   **`POST /api/treasury/transfer`**
    *   *Input:* JSON `{ "vendor": "Acme", "amount": 50000, "category": "software" }`
    *   *Action:* Triggers the `IssueFundFlow` on the Treasury node via RPC.
    *   *Output:* Returns `200 OK` with the `transaction_id`.

### Step C: The AI Webhook (The Bridge)
This is the most critical piece of integration. When a transaction hits the ledger, Spring Boot must instantly tell the Python AI to audit it.
*   **Action:** In your `CordaRPCService`, use the `vaultTrackBy` method on the Auditor node. This creates a reactive observable (listener) on the Auditor's vault.
*   **Logic:** Every time a new `FundState` is committed, trigger a method that wraps the state data into JSON and makes an HTTP POST request to Dev 2's Python endpoint (e.g., `http://localhost:8000/api/audit`).
```java
// Conceptual pseudo-code for the Vault Listener
cordaRpcOps.vaultTrackBy(FundState.class).getUpdates().subscribe(update -> {
    update.getProduced().forEach(stateAndRef -> {
        FundState state = stateAndRef.getState().getData();
        
        // 1. Map to JSON Contract
        TransactionPayload payload = new TransactionPayload(
            state.getLinearId().toString(),
            state.getSender().getName().getOrganisation(),
            state.getAmount(),
            state.getCategory()
        );
        
        // 2. HTTP POST to Python LangGraph API
        restTemplate.postForObject("http://localhost:8000/webhook/audit", payload, String.class);
    });
});

4. Integration & Testing (Hours 16-24)
Mock Data Override: While you are fighting Corda in the first 8 hours, give Dev 2 and Dev 3 a static JSON file that mimics your exact output so they can build their UI and AI without waiting for you.

Postman Collection: Build a Postman collection for your Spring Boot endpoints and share it with Dev 3.

Cross-Origin (CORS): Do not forget to annotate your Spring Boot controllers with @CrossOrigin("*") or you will block Dev 3's React app from talking to your API.

5. The Golden JSON Contract
You must guarantee that your Spring Boot application will always send data to Dev 2 (Python) and Dev 3 (React) in this exact format:
{
  "transaction_id": "linear-id-string-from-corda",
  "sender_id": "O=Treasury, L=New York, C=US",
  "receiver_id": "O=Vendor, L=Paris, C=FR",
  "amount": 120000,
  "category": "Software",
  "timestamp": "2026-05-01T14:30:00Z"
}

Survival Checklist for Role 1
[ ] Corda nodes compile and can ping each other locally.

[ ] Auditor node correctly receives a copy of a transaction between Treasury and Vendor.

[ ] Spring Boot successfully connects to Corda RPC without authentication errors.

[ ] POST /api/treasury/transfer successfully kicks off a ledger transaction.

[ ] Spring Boot successfully detects a vault update and fires an HTTP request to the Python backend.