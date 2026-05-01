🎓 Blockchain-Based Certificate Verification System
A decentralized academic certificate verification platform built on Corda 4.12 blockchain. Colleges issue tamper-proof digital certificates that any employer or institution can instantly verify — eliminating fraud and manual verification delays.

📋 Table of Contents
Overview
Architecture
Technology Stack
How It Works
Project Structure
Prerequisites
Setup & Installation
Running the Application
Testing the Application
API Endpoints
Presentation Tips
Overview
In the traditional system, verifying an academic certificate requires manual phone calls, emails, or letters between employers and colleges — a process that can take days or weeks and is prone to fraud.

This application solves this by recording certificates on a private blockchain (Corda), creating an immutable, auditable record that:

✅ Cannot be tampered with — once issued, the certificate data is cryptographically sealed
✅ Can be instantly verified — any company can check a certificate ID in seconds
✅ Supports revocation — if a college discovers fraud, they can revoke the certificate and the revocation is immediately visible to all verifiers
✅ Is decentralized — no single point of failure or central database to hack
Architecture
┌─────────────────────────────────────────────────────────┐
│                    FRONTEND (React + Vite)               │
│              http://localhost:5173                        │
│                                                          │
│  ┌──────────────┐  ┌──────────────┐  ┌───────────────┐  │
│  │ College Portal│  │ Issue Cert   │  │ Verify Cert   │  │
│  │ (Dashboard)  │  │ (Form)       │  │ (Public Page) │  │
│  │ [College Use]│  │ [College Use]│  │ [ANY Company] │  │
│  └──────┬───────┘  └──────┬───────┘  └───────┬───────┘  │
└─────────┼──────────────────┼─────────────────┼──────────┘
          │                  │                 │
          ▼                  ▼                 ▼
┌─────────────────────────────────────────────────────────┐
│              BACKEND (Spring Boot 3.2.5 + Java 17)       │
│              http://localhost:8080/api                    │
│  ┌──────────────────────────────────────────────────┐   │
│  │  CertificateController  →  CertificateService    │   │
│  │      (REST API)              (Corda RPC Client)   │   │
│  └──────────────────────┬───────────────────────────┘   │
└─────────────────────────┼───────────────────────────────┘
                          │ RPC (port 10006)
                          ▼
┌─────────────────────────────────────────────────────────┐
│               CORDA BLOCKCHAIN NETWORK                   │
│                                                          │
│  ┌──────────┐    ┌─────────────────────────────────┐    │
│  │  Notary  │    │          CollegeA                │    │
│  │ (London) │    │          (Mumbai)                │    │
│  │          │    │                                  │    │
│  │ Validates│    │  • Issues certificates           │    │
│  │ & stamps │    │  • Revokes certificates          │    │
│  │ every    │    │  • Stores all certs in vault     │    │
│  │ txn for  │    │  • Serves verification queries   │    │
│  │ uniq-    │    │    from ANY external company     │    │
│  │ ueness   │    │                                  │    │
│  └──────────┘    └─────────────────────────────────┘    │
└─────────────────────────────────────────────────────────┘

Any company (Google, Microsoft, a startup, etc.) can verify
a certificate by entering the Certificate ID on the public
Verify page. They do NOT need a Corda node or blockchain access.
Technology Stack
Layer	Technology	Version
Blockchain	Corda Community Edition	4.12
Backend	Spring Boot	3.2.5
Language	Java	17
Frontend	React + Vite	18
Build Tool	Gradle	7.6
Serialization	Corda AMQP	Built-in
How It Works
1. Certificate Issuance (College Only)
The college admin fills out a form with student details and clicks "Issue." The backend triggers a Corda Flow that:

Creates a CertificateState containing the student's details
The College node (CollegeA) self-signs the transaction
The Notary validates uniqueness and timestamps it
The certificate is permanently stored in the College's vault (embedded database)
Key Point: No company is involved during issuance. The college issues independently.

2. Certificate Verification (Any Company)
When a student applies for a job and shares their Certificate ID:

The employer visits the Verify Certificate page on the website
They enter the Certificate ID (e.g., CERT-2026-001)
The backend queries the Corda vault via RPC
Returns one of three results:
✅ VALID — Certificate is authentic and active
❌ REVOKED — Certificate was revoked by the college
🔎 NOT FOUND — Certificate ID doesn't exist (possibly fake)
Key Point: The company does NOT need to be a Corda node or sign anything. They just query the public API.

3. Certificate Revocation (College Only)
If the college discovers academic fraud:

College clicks "Revoke" on the certificate in their dashboard
A new Corda transaction changes the status from VALID → REVOKED
The Notary stamps the revocation
Any subsequent verification will immediately show the certificate as REVOKED
Project Structure
Corda-app/
├── contracts/                          # Corda Contract Layer
│   └── src/main/java/com/certverify/contracts/
│       ├── CertificateState.java       # Ledger state (student data, status)
│       └── CertificateContract.java    # Business rules for Issue & Revoke
│
├── workflows/                          # Corda Flow Layer
│   └── src/main/java/com/certverify/flows/
│       ├── IssueCertificateFlow.java   # Issues a new certificate
│       ├── RevokeCertificateFlow.java  # Revokes an existing certificate
│       └── VerifyCertificateFlow.java  # Read-only vault query
│
├── clients/                            # Spring Boot Backend
│   └── src/main/java/com/certverify/webserver/
│       ├── WebServerApplication.java   # Main entry point
│       ├── config/
│       │   ├── NodeRPCConnection.java  # Connects to Corda node via RPC
│       │   └── WebConfig.java          # CORS configuration
│       ├── controller/
│       │   └── CertificateController.java  # REST API endpoints
│       ├── service/
│       │   └── CertificateService.java     # Business logic + Corda RPC calls
│       └── dto/
│           ├── CertificateRequest.java     # Issue request payload
│           ├── CertificateResponse.java    # Certificate data response
│           └── VerificationResponse.java   # Verification result response
│
├── frontend/                           # React Frontend
│   └── src/
│       ├── api/certificateApi.js       # API client
│       ├── pages/
│       │   ├── Home.jsx                # Landing page
│       │   ├── CollegeDashboard.jsx    # College admin panel
│       │   ├── IssueCertificate.jsx    # Certificate issuance form
│       │   └── VerifyCertificate.jsx   # Public verification page
│       └── components/
│           ├── Navbar.jsx              # Navigation bar
│           ├── CertificateCard.jsx     # Certificate display card
│           └── StatusBadge.jsx         # VALID/REVOKED badge
│
├── config/dev/                         # Node RPC connection settings
├── build.gradle                        # Root build configuration
├── settings.gradle                     # Multi-module project settings
├── gradle.properties                   # Version constants
└── README.md                          # This file
Prerequisites
Before running this project, ensure you have:

Java 17 (JDK 17.x) — Download
Node.js 18+ and npm — Download
Git — Download
Verify your installations:

java --version    # Should show 17.x.x
node --version    # Should show 18.x.x or higher
npm --version     # Should show 9.x.x or higher
⚠️ Important: Corda 4.12 requires Java 17 specifically. Java 8 will NOT work.

Setup & Installation
1. Clone the Repository
git clone https://github.com/Vivekk0712/corda-application.git
cd corda-application
2. Build the Project & Deploy Nodes
.\gradlew.bat clean deployNodes
This will:

Compile all Java source code (contracts, workflows, clients)
Package the CorDapp JAR files
Generate a local 3-node Corda network under build/nodes/
Bootstrap the network parameters
⏰ First build may take 3-5 minutes as it downloads dependencies.

3. Install Frontend Dependencies
cd frontend
npm install
cd ..
Running the Application
You need 3 terminals running simultaneously. Open them all in the project root directory.

Terminal 1: Start Corda Nodes
.\build\nodes\runnodes.bat
This opens 3 separate terminal windows (Notary, CollegeA, CompanyA). Wait until all 3 display: Node for "..." started up and registered

⏰ Nodes typically take 30-90 seconds to start.

Terminal 2: Start the Backend
.\gradlew.bat :clients:runCertVerifyServer
Wait for: Started WebServerApplication in ... seconds

The backend runs on http://localhost:8080

💡 The 93% EXECUTING message is normal — it means the server is running and listening.

Terminal 3: Start the Frontend
cd frontend
npm run dev
Open http://localhost:5173 in your browser.

Testing the Application
1. Issue a Certificate
Navigate to College Portal in the web app
Click + Issue New Certificate
Fill in:
Certificate ID: CERT-2026-001
Student Name: John Doe
Register Number: 1XX22CS001
Course: B.Tech Computer Science
College: ABC Engineering College
Click 🔗 Issue Certificate
The transaction is now permanently saved on the blockchain!
2. Verify a Certificate
Navigate to Verify Certificate page
Enter CERT-2026-001 in the search box
Click Verify
You'll see ✅ Certificate Verified with all the student details
3. Revoke a Certificate
Go back to the College Portal
Click the ✕ Revoke button on the certificate
Go to Verify Certificate and search CERT-2026-001 again
It will now show ❌ Certificate Revoked
API Endpoints
Method	Endpoint	Description
GET	/api/node-info	Get connected node identity and peers
GET	/api/certificates	List all certificates in the vault
POST	/api/certificates/issue	Issue a new certificate
GET	/api/certificates/verify/{certId}	Verify a certificate by ID
POST	/api/certificates/revoke/{linearId}	Revoke a certificate
Example: Issue Certificate (cURL)
curl -X POST http://localhost:8080/api/certificates/issue \
  -H "Content-Type: application/json" \
  -d '{
    "certificateId": "CERT-2026-001",
    "studentName": "John Doe",
    "registerNumber": "1XX22CS001",
    "courseName": "B.Tech Computer Science",
    "collegeName": "ABC Engineering College",
    "issueDate": "2026-03-30"
  }'
Example: Verify Certificate (cURL)
curl http://localhost:8080/api/certificates/verify/CERT-2026-001
Presentation Tips
Show the Blockchain in Action
1. Live Vault Query (Corda Shell) After issuing a certificate, go to the CollegeA terminal window and type:

run vaultQuery contractStateType: com.certverify.contracts.CertificateState
This displays the raw blockchain state — proving the data is cryptographically stored on the ledger.

2. Watch Flows Execute in Real-Time Before issuing a certificate, type this in the CollegeA terminal:

flow watch
Then issue a certificate from the UI. The terminal will show live progress:

Generating transaction...
Verifying contract constraints...
Signing transaction with our key...
Finalising transaction...
3. Demonstrate Tamper-Proof Nature

Issue a certificate → verify it shows ✅ VALID
Revoke it → verify it shows ❌ REVOKED
Try verifying a fake ID → shows 🔎 NOT FOUND
Data Persistence
✅ Data survives restarts. All certificates are permanently stored in build/nodes/*/persistence.mv.db. Restarting the nodes and backend will still show previously issued certificates.
⚠️ Data is erased only when you run .\gradlew.bat clean deployNodes, which rebuilds the entire network from scratch.
Troubleshooting
Issue	Solution
Disk Full errors in node logs	Free up disk space (Corda needs >10% free on drive)
AMQPNotSerializableException	Use runCertVerifyServer instead of bootRun
CORS errors in browser	Make sure backend is running on port 8080
93% EXECUTING in Gradle	This is normal — the server is running
Nodes won't start	Run Stop-Process -Name java -Force then retry
License
This project is built for academic purposes as part of a blockchain-based certificate verification system demonstration.