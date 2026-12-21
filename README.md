# DisputeFlow — UPI Dispute Triage & Proactive Detection Engine

DisputeFlow is an AI-assisted UPI dispute management platform that proactively detects simulated payment mismatches, processes customer complaints in natural language, retrieves relevant RBI policy passages, and supports human-reviewed dispute resolution.

<p align="left">
  <a href="https://frontend-one-sigma-72.vercel.app/">Live Application</a> ·
  <a href="https://dispute-engine.onrender.com/actuator/health">Backend Health</a> ·
  <a href="https://github.com/sriicodes/DisputeFlow">GitHub Repository</a>
</p>

> **Project scope:** This is an academic and portfolio prototype. It uses simulated transaction and bank records; it does not connect to real UPI or banking infrastructure, initiate refunds, or process real customer financial data. AI-generated outputs support human review and do not make final financial or regulatory decisions.

---

## Overview

Payment disputes can require information to be compared across multiple records and policy documents. DisputeFlow demonstrates how deterministic backend rules and AI-assisted information extraction can work together in a reviewable workflow.

The system has two primary entry points:

- **Proactive detection:** periodically reconciles simulated payer and receiver bank records to identify debit-without-credit mismatches.
- **Manual complaint intake:** accepts complaints in English, Hindi, or Hinglish and uses an LLM to extract relevant transaction details for validation.

Both paths feed into dispute tracking, policy retrieval, resolution assistance, and human review.

## Key Features

- **Scheduled transaction reconciliation** — scans simulated transactions periodically (60-second default interval).
- **Payer/receiver record comparison** — compares the latest unambiguous bank records using the bank event timestamp, rather than the time a record arrived in the application.
- **Dispute detection** — identifies qualifying debit-without-credit mismatches and creates a dispute case.
- **Duplicate protection** — checks for existing cases and relies on database uniqueness constraints to prevent multiple dispute cases for the same transaction.
- **Natural-language complaint intake** — accepts English, Hindi, and Hinglish complaints.
- **AI complaint extraction** — extracts transaction details and issue information from complaint text.
- **RBI policy RAG** — retrieves relevant passages from ingested RBI policy material using embeddings and pgvector.
- **AI-assisted resolution proposals** — uses retrieved policy context to support resolution suggestions.
- **Human-in-the-loop review** — supports officer review and approval/rejection of proposed actions.
- **Deadline tracking and escalation** — tracks dispute deadlines and escalates overdue cases according to workflow status.
- **Manual verification** — supports review when transaction evidence is incomplete or ambiguous.

## Architecture

```text
                         ┌────────────────────────┐
                         │     React Frontend     │
                         │       TypeScript       │
                         └───────────┬────────────┘
                                     │ REST API
                         ┌───────────▼────────────┐
                         │   Spring Boot Backend │
                         └───────────┬────────────┘
                                     │
                ┌────────────────────┴────────────────────┐
                │                                         │
       ┌────────▼────────┐                      ┌─────────▼────────┐
       │ Proactive       │                      │ Complaint Intake │
       │ Reconciliation  │                      │ + AI Extraction  │
       └────────┬────────┘                      └─────────┬────────┘
                │                                         │
                └────────────────────┬────────────────────┘
                                     │
                         ┌───────────▼────────────┐
                         │ Dispute Detection and  │
                         │ Case Management        │
                         └───────────┬────────────┘
                                     │
                  ┌──────────────────┴──────────────────┐
                  │                                     │
         ┌────────▼────────┐                  ┌─────────▼────────┐
         │ RBI Policy RAG  │                  │ Deadline Tracking│
         │ Gemini +        │                  │ and Escalation   │
         │ pgvector        │                  └──────────────────┘
         └────────┬────────┘
                  │
         ┌────────▼────────┐
         │ AI-assisted     │
         │ Proposal        │
         └────────┬────────┘
                  │
         ┌────────▼────────┐
         │ Human Review    │
         └─────────────────┘
```

## Core Workflows

### 1. Proactive dispute detection

1. A scheduled job scans stored simulated transactions.
2. The backend retrieves payer and receiver bank records for each transaction.
3. It selects the latest unambiguous record for each record type using `eventTime`.
4. It checks whether the payer was debited and the receiver was not credited, with amounts matching the transaction.
5. If the conditions are met and no dispute already exists, a dispute case is created.
6. A deadline is created and tracked for the case.

`eventTime` represents when the bank event occurred; `recordedAt` represents when DisputeFlow received the record. Keeping these timestamps separate prevents a late-arriving older record from incorrectly overriding a newer bank event.

### 2. Manual complaint processing

1. A complaint is submitted in natural language.
2. Gemini extracts relevant details such as transaction information and the reported issue.
3. The application validates the extracted information against simulated transaction records.
4. Ambiguous or unmatched complaints can be sent for manual verification.
5. Qualifying complaints can enter the dispute workflow.

### 3. Policy retrieval and resolution assistance

1. RBI policy material is ingested and split into retrievable chunks.
2. Text embeddings are stored in PostgreSQL using pgvector.
3. A question is used to retrieve relevant policy passages.
4. Retrieved context is supplied to the AI model to generate a policy-informed response or resolution proposal.
5. A human reviewer remains responsible for reviewing and deciding on proposed actions.

## Tech Stack

| Layer | Technologies |
|---|---|
| Frontend | React, TypeScript, Vite, React Router, React Markdown, Lucide React |
| Backend | Java 21, Spring Boot 4, Spring Data JPA, REST APIs |
| AI / LLM | Google Gemini API, Spring AI |
| Relational Database | PostgreSQL, Supabase |
| Vector Search | pgvector |
| Testing | JUnit, Spring Boot Test, Mockito, Maven |
| Load Testing | k6 |
| Deployment | Vercel, Render, Supabase |
| Version Control | Git, GitHub |

## Performance Testing

Load testing was performed with k6 against the deployed transaction API.

**25 virtual users · 2-minute test**

| Metric | Measured result |
|---|---:|
| Maximum virtual users | 25 |
| Total HTTP requests | 1,679 |
| Throughput | 13.78 req/s |
| Average response time | 798.14 ms |
| P95 response time | 943.81 ms |
| HTTP request failure rate | 0% |

Additional tests at 5 and 10 virtual users also recorded 0% HTTP request failures. These figures describe the tested read-only transactions endpoint in the specific deployment environment; they are not a production-capacity guarantee.

## Local Setup

### Prerequisites

- Java 21
- Node.js and npm
- PostgreSQL with the pgvector extension
- Google Gemini API key

### 1. Clone the repository

```bash
git clone https://github.com/sriicodes/DisputeFlow.git
cd DisputeFlow
```

### 2. Configure backend environment variables

Set the following environment variables in your local environment. Do not commit credentials or `.env` files.

```env
DB_URL=your_main_database_jdbc_url
DB_USERNAME=your_main_database_username
DB_PASSWORD=your_main_database_password

RAG_DB_URL=your_rag_database_jdbc_url
RAG_DB_USERNAME=your_rag_database_username
RAG_DB_PASSWORD=your_rag_database_password

GEMINI_API_KEY=your_gemini_api_key
```

The main application database and RAG vector database are configured separately.

### 3. Run the backend

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

The backend uses port `8081` by default, unless overridden by configuration.

### 4. Run the frontend

```bash
cd frontend
npm install
npm run dev
```

The Vite development server runs at:

```text
http://localhost:5173
```

## Deployment

| Component | Platform |
|---|---|
| Frontend | Vercel |
| Backend | Render |
| Main application database | Supabase PostgreSQL |
| RAG vector database | Supabase PostgreSQL + pgvector |

The frontend uses a Vercel rewrite to forward `/api/*` requests to the deployed Spring Boot backend.

- **Frontend:** https://frontend-one-sigma-72.vercel.app/
- **Backend:** https://dispute-engine.onrender.com/
- **Health endpoint:** https://dispute-engine.onrender.com/actuator/health

## Testing

Run the backend test suite:

```powershell
.\mvnw.cmd clean test
```

The tests include dispute detection behaviour and deadline escalation logic. In particular, the delayed-record test checks that detection uses bank event time rather than record arrival time.

## Limitations and Future Scope

- Uses simulated transaction and bank records; no live bank integrations are present.
- Does not execute refunds, reversals, or other financial transactions.
- AI extraction and generated proposals can be incorrect and require human review.
- The prototype is not an authenticated production banking system and should not be used with real customer or financial data.
- Production use would require stronger identity and access controls, auditability, operational monitoring, security review, and integration with authorized banking systems.

---

**DisputeFlow** — combining deterministic transaction reconciliation with AI-assisted complaint triage and policy retrieval.

