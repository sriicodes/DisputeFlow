# DisputeFlow — UPI Dispute Triage & Proactive Detection Engine

DisputeFlow is an AI-assisted UPI dispute management system that detects transaction mismatches, analyzes customer complaints, retrieves relevant RBI policy information and supports human-reviewed dispute resolution.

**Live Demo:** https://frontend-one-sigma-72.vercel.app/

**Backend API:** https://dispute-engine.onrender.com

**GitHub:** https://github.com/sriicodes/dispute-engine

---

## Key Features

- **Transaction Monitoring:** Compare simulated payer and receiver bank records to identify transaction mismatches.
- **Automated Dispute Detection:** Identify failed or inconsistent transactions and create dispute cases.
- **AI Complaint Analysis:** Analyze complaints written in English, Hindi or Hinglish.
- **RBI Policy Retrieval:** Retrieve relevant policy passages using Retrieval-Augmented Generation (RAG).
- **AI-Assisted Resolution:** Generate policy-supported resolution proposals.
- **Human-in-the-Loop Review:** Allow officers to approve or reject proposals before resolution.
- **Deadline Management:** Track dispute deadlines and support escalation of overdue cases.
- **Manual Verification:** Route unmatched transactions and suspicious complaints for manual review.

## Architecture

```mermaid
flowchart TD
    A[React + TypeScript Frontend] --> B[Spring Boot REST API]
    B --> C[PostgreSQL - Main Database]
    B --> D[Complaint Analysis - Gemini AI]
    B --> E[RAG Service]
    E --> F[Gemini Embeddings]
    E --> G[PostgreSQL + pgvector]
    G --> H[RBI Policy Documents]
    B --> I[Dispute & Resolution Workflow]
    I --> J[Human Review]
```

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

1. Simulated transaction records are monitored for inconsistencies.
2. Detected mismatches generate dispute cases.
3. Customers can submit complaints in natural language.
4. AI extracts complaint details and identifies the issue category.
5. RBI policy passages are retrieved through the RAG pipeline.
6. The system generates a proposed resolution.
7. An officer reviews and approves or rejects the proposal.
8. Resolution evidence is recorded before a case is marked resolved.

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

Configure the following variables in your environment:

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

DisputeFlow is an academic and portfolio prototype using simulated UPI transaction and bank records. It does not connect to real banking infrastructure, initiate actual refunds or process real customer financial data.

AI-generated outputs are intended to assist human reviewers, not replace financial or regulatory decision-making.

---

**Built with Java, Spring Boot, React, PostgreSQL and AI-powered retrieval.**
