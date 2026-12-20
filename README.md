# DisputeFlow — UPI Dispute Triage & Proactive Detection Engine

DisputeFlow is an AI-assisted UPI dispute management system that proactively detects transaction mismatches, analyzes customer complaints, retrieves relevant RBI policy information, and supports human-reviewed dispute resolution.

**Live Demo:** https://frontend-one-sigma-72.vercel.app/

**Backend API:** https://dispute-engine.onrender.com

**GitHub:** https://github.com/sriicodes/dispute-engine

---

## Key Features

- **Proactive Transaction Monitoring:** Periodically scans simulated transactions to identify payment inconsistencies.
- **Automated Reconciliation:** Compares the latest payer and receiver bank records to detect debit-without-credit scenarios.
- **Automated Dispute Detection:** Creates dispute cases when qualifying transaction mismatches are detected, preventing duplicate cases.
- **Manual Complaint Intake:** Accepts customer complaints independently of automated detection.
- **AI Complaint Analysis:** Analyzes complaints written in English, Hindi, or Hinglish and extracts relevant transaction details.
- **RBI Policy Retrieval:** Retrieves relevant policy passages using Retrieval-Augmented Generation (RAG).
- **AI-Assisted Resolution:** Supports generation of policy-informed resolution proposals.
- **Human-in-the-Loop Review:** Allows officers to review, approve, or reject proposed actions.
- **Deadline Management:** Tracks dispute deadlines and supports escalation of overdue cases.
- **Manual Verification:** Routes unmatched transactions and suspicious complaints for manual review.

## Architecture

DisputeFlow supports two entry points that feed into the dispute management workflow:

1. Automated reconciliation periodically scans existing transaction records.
2. Manual complaint intake processes customer-submitted complaints.

Both paths use transaction validation and dispute detection where applicable, followed by case tracking and human review.

## Tech Stack

| Layer | Technologies |
|---|---|
| Frontend | React, TypeScript, Vite |
| Backend | Java 21, Spring Boot 4 |
| AI | Google Gemini API, Spring AI |
| Database | PostgreSQL, Supabase |
| Vector Search | pgvector |
| API | REST APIs |
| Testing | JUnit, Maven |
| Load Testing | k6 |
| Deployment | Vercel, Render |
| Version Control | Git, GitHub |

## Application Workflow

### 1. Proactive Detection

1. A scheduled reconciliation job runs every 60 seconds by default.
2. It scans stored simulated transaction records.
3. The system compares the latest payer and receiver bank records.
4. Debit-without-credit mismatches are automatically identified.
5. A dispute case is created with a unique case reference and resolution deadline.
6. Existing cases are skipped to prevent duplicate creation.

### 2. Manual Complaint Processing

1. A customer submits a complaint in natural language.
2. AI extracts transaction details and identifies the issue category.
3. The system validates the transaction against simulated records.
4. Unmatched or suspicious complaints can be routed for manual verification.
5. Qualifying disputes enter the dispute management workflow.

### 3. Shared Resolution Workflow

1. Relevant RBI policy passages are retrieved through the RAG pipeline.
2. The system supports AI-assisted resolution proposal generation.
3. An officer reviews and approves or rejects the proposed action.
4. Resolution evidence is recorded.
5. A case can be marked resolved after the required workflow is completed.

## Performance Testing

Load testing was performed against the deployed transaction API using k6.

**25 Virtual Users — 2-minute test**

| Metric | Measured Result |
|---|---:|
| Maximum virtual users | 25 |
| Total HTTP requests | 1,679 |
| Throughput | 13.78 req/s |
| Average response time | 798.14 ms |
| P95 response time | 943.81 ms |
| HTTP request failure rate | 0% |

Additional tests at 5 and 10 virtual users also recorded 0% HTTP request failures.

*These results represent the tested read-only transactions endpoint and the specific deployment environment, not a guarantee of production capacity.*

## Local Setup

### Prerequisites

- Java 21
- Node.js and npm
- PostgreSQL with pgvector
- Google Gemini API key

### 1. Clone the repository

```bash
git clone https://github.com/sriicodes/dispute-engine.git
cd dispute-engine
```

### 2. Configure backend environment variables

Configure the following environment variables:

```env
DB_URL=your_main_database_jdbc_url
DB_USERNAME=your_main_database_username
DB_PASSWORD=your_main_database_password

RAG_DB_URL=your_rag_database_jdbc_url
RAG_DB_USERNAME=your_rag_database_username
RAG_DB_PASSWORD=your_rag_database_password

GEMINI_API_KEY=your_gemini_api_key
```

### 3. Run the backend

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

Backend runs locally on port `8081` with the configured application settings.

### 4. Run the frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend runs locally at:

```text
http://localhost:5173
```

## Deployment

| Component | Platform |
|---|---|
| Frontend | Vercel |
| Backend | Render |
| Main Database | Supabase |
| RAG Database | Supabase |

The frontend uses a Vercel rewrite to route `/api/*` requests to the deployed Spring Boot backend.

## Project Scope

DisputeFlow is an academic and portfolio prototype using simulated UPI transaction and bank records. It does not connect to real banking infrastructure, initiate actual refunds, or process real customer financial data.

AI-generated outputs are intended to assist human reviewers, not replace financial or regulatory decision-making.

---

**Built with Java, Spring Boot, React, PostgreSQL, and AI-powered retrieval.**
