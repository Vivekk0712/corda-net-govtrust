# Implementation Plan: Role 3 (The Frontend & Viz Lead)
**Assignee:** The React / UI / UX Specialist
**Core Mission:** Build the "Face" of the project. You are responsible for the split-screen demo that proves the multi-role capabilities, and for translating complex AI/Blockchain data into an intuitive, jaw-dropping visual experience for the judges.

As Role 3, you are the storyteller. If the backend fails, the project fails. But if the backend works and the frontend is ugly, you still lose. **Your primary strategy is to use UI component libraries and vibecoding tools to blast through the boilerplate, and aggressively mock the API data so you aren't waiting on Dev 1 and Dev 2.**

Here is your hour-by-hour, tactical battle plan.

---

## 1. Environment & Scaffolding (Hours 1-3)

Do not spend 4 hours tweaking CSS grid. Use modern tools to get the layout done instantly. Since you're familiar with agentic environments, this is where you leverage them.

### The React Application
*   **Action:** Bootstrap with Vite (`npm create vite@latest govtrust-ui -- --template react-ts`).
*   **Styling:** Install Tailwind CSS immediately. It is non-negotiable for hackathon speed.
*   **Components:** Install [shadcn/ui](https://ui.shadcn.com/) or use a vibecoding tool like **Lovable** or **v0** to generate the basic shells for your cards, forms, and buttons. 
*   **Icons:** Use `lucide-react`.

### The Routing & Layout
*   Set up React Router. You only need two main routes:
    *   `/treasury` (The Spender)
    *   `/auditor` (The Watchdog)
*   **Hackathon Hack:** Create a `/demo` route that renders *both* components side-by-side in a split-screen view. This ensures you don't have to awkwardly switch tabs during the final pitch.

---

## 2. The Treasury Portal (Hours 3-7)

This is the "boring but necessary" enterprise app. Keep it clean and functional.

### Step A: The Payment Form
*   Build a Card component containing a form:
    *   `Vendor Name` (Dropdown: e.g., "Acme Transport Tech", "Global GPS Systems").
    *   `Amount` (Number Input).
    *   `Category` (Dropdown: e.g., "Software", "Hardware", "Consulting").
*   **The Action Button:** A large primary button: "Authorize via Corda DLT".

### Step B: API Integration & The "Fake Lock"
*   Write a fetch call that posts to Dev 1's Spring Boot API (`POST http://localhost:8080/api/treasury/transfer`).
*   **UX Magic:** When the user clicks authorize, disable the button and show a spinner with text: *"Awaiting Cryptographic Signature..."* for 1.5 seconds. Then show a green success toast. This makes the blockchain *feel* real to the judges.

---

## 3. The Auditor Portal (Hours 7-14)

This is the star of the show. It needs to feel like a live, high-stakes Bloomberg terminal for government oversight.

### Step A: The Live Feed Architecture
*   Create a `TransactionFeed` component. It should hold an array of transaction objects in its state.
*   **Polling (The Hackathon Way):** If Dev 2 doesn't have WebSockets/SSE ready, just write a `useEffect` that runs `setInterval` every 3 seconds to fetch the latest data from the Python backend (`GET http://localhost:8000/api/audit/latest`). 

### Step B: The Transaction Card & Badges
Design a sleek horizontal card for each transaction. It MUST have clear visual hierarchy based on the `audit_status`.

*   **If `status === 'approved'`:**
    *   Border: Subtle Green.
    *   Badge: `[🟢 AI AUDIT: PASSED]`
*   **If `status === 'flagged'`:**
    *   Border: Bright Red (use Tailwind's `ring-2 ring-red-500`).
    *   Badge: `[🔴 AI AUDIT: FLAGGED]`

### Step C: The RAG Accordion (The "Aha!" Moment)
If a card is flagged, it must have an expandable section (Accordion or Collapsible). 
*   When clicked, it drops down to reveal the AI's reasoning.
*   **Design:** Use a gray box with a monospace font for the `citation` to make it look like extracted legal text, and bold standard text for the `reason`.

---

## 4. Grafana & Analytics (Hours 14-18)

The judges love macro-level metrics. 

### Step A: Supabase Connection
*   Since Dev 2 is using Supabase Postgres for the vector DB, you can point Grafana directly to it.
*   Run Grafana locally via Docker (`docker run -d -p 3000:3000 grafana/grafana`).
*   Add Supabase PostgreSQL as a Data Source.

### Step B: The Dashboards
Create two simple, striking panels:
1.  **Total Funds Monitored:** A massive single-stat number showing the sum of all transactions.
2.  **AI Interventions:** A pie chart showing the ratio of "Approved" vs "Flagged" transactions.

### Step C: Embedding
*   Enable anonymous access in Grafana config (`[auth.anonymous] enabled = true`).
*   Embed the Grafana panels into your React app using simple `<iframe>` tags on an `/analytics` tab.

---

## 5. Mocking & The Golden JSON Contract (Hours 18-24)

**DO NOT WAIT FOR THE BACKEND.** 
In the very first hour, create a file called `mockData.ts` and paste this exact array. Build your entire UI using this static data. Only swap to the real `fetch` calls in the final 6 hours.
```typescript
export const mockTransactions = [
  {
    transaction_id: "tx-10493",
    sender_id: "O=Treasury, L=New York, C=US",
    receiver_id: "O=Vendor_Tier2, L=Paris, C=FR",
    amount: 150000,
    category: "Software",
    timestamp: "2026-05-01T14:35:00Z",
    audit_status: "flagged",
    audit_details: {
        reason: "Advance payment of $150,000 exceeds the maximum $50,000 limit for unverified Tier 2 vendors.",
        citation: "Source: IT Vendor Eligibility Framework, Sec 4.1"
    }
  },
  {
    transaction_id: "tx-10492",
    sender_id: "O=Treasury, L=New York, C=US",
    receiver_id: "O=Vendor_Tier1, L=London, C=GB",
    amount: 25000,
    category: "Hardware",
    timestamp: "2026-05-01T14:30:00Z",
    audit_status: "approved",
    audit_details: {
        reason: "Transaction amount is within the permissible limits for Tier 1 vendors.",
        citation: null
    }
  }
];

Survival Checklist for Role 3
[ ] UI is fully scaffolded and looks professional (Tailwind/shadcn applied).

[ ] Treasury form successfully sends a payload matching the agreed JSON structure.

[ ] Auditor feed automatically updates (via polling or SSE) without requiring a manual page refresh.

[ ] Flagged transactions are visually distinct (Red) and the expandable AI citation text is perfectly legible.

[ ] The "Split-Screen" view is configured so you can demo both the Treasury sending money and the Auditor receiving the alert on a single projector screen.