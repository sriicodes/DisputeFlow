import { useCallback, useEffect, useState } from "react";
import ReactMarkdown from "react-markdown";
import remarkGfm from "remark-gfm";
import type { ReactNode } from "react";
import {
  AlertCircle, ArrowRight, Bell, Check, CheckCircle2,
  ChevronDown, Clock3, FileSearch, FileText, LayoutDashboard,
  LoaderCircle, RefreshCw, Search, ShieldCheck, Users, Wallet,
  XCircle, Menu, Sparkles
} from "lucide-react";
import "./App.css";

const API = "/api";

type Transaction = {
  id: number;
  transactionId: string;
  payerAccount: string;
  receiverAccount: string;
  amount: number;
  status: string;
  transactionTime: string;
};

type Dispute = {
  id: number;
  caseReference: string;
  issueType: string;
  description: string;
  status: string;
  createdAt: string;
  transaction?: Transaction;
};

type Proposal = {
  caseReference: string;
  proposedResolution: string;
  policyReferences: string;
  status: string;
  reviewerComments?: string;
  resolutionEvidence?: string | null;
};

type ComplaintResult = {
  transactionId: string;
  amount: number;
  issueType: string;
  language: string;
  message: string;
  transactionFound: boolean;
  amountMatches: boolean;
  validationMessage: string;
  manualReviewReference?: string;
  manualReviewStatus?: string;
};

type ManualReview = {
  reviewReference: string;
  transactionId: string;
  amount: number;
  transactionTime: string;
  complaintText: string;
  issueType: string;
  language: string;
  aiSummary: string;
  reviewReason: string;
  transactionFound: boolean;
  amountMatches: boolean;
  status: string;
  reviewerComments?: string;
  createdAt: string;
  updatedAt?: string;
};

const navigation = [
  { name: "Overview", icon: LayoutDashboard },
  { name: "Transactions", icon: Wallet },
  { name: "Disputes", icon: FileText },
  { name: "Complaints", icon: Users },
  { name: "Policy & RAG", icon: ShieldCheck },
  { name: "Review Queue", icon: CheckCircle2 },
];

async function api<T>(path: string, options?: RequestInit): Promise<T> {
  const response = await fetch(`${API}${path}`, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...options?.headers,
    },
  });

  if (!response.ok) {
    const message = await response.text();
    throw new Error(message || `Request failed (${response.status})`);
  }

  if (response.status === 204) return undefined as T;
  return response.json();
}

function formatMoney(amount?: number) {
  if (amount === undefined || amount === null) return "—";
  return `₹${amount.toLocaleString("en-IN")}`;
}

function formatDate(value?: string) {
  if (!value) return "—";
  const date = new Date(value);
  return Number.isNaN(date.getTime())
    ? value
    : date.toLocaleDateString("en-IN", {
        day: "2-digit", month: "short", year: "numeric",
      });
}

function StatusBadge({ status }: { status: string }) {
  const style =
    ["RESOLVED", "APPROVED"].includes(status) ? "success" :
    ["ESCALATED", "REJECTED"].includes(status) ? "danger" :
    ["INVESTIGATING", "PENDING_REVIEW", "ACTION_PROPOSED", "UNDER_REVIEW", "NEEDS_INFORMATION"].includes(status)
      ? "review" : "open";

  return (
    <span className={`status-badge ${style}`}>
      <span className="status-dot-small" />
      {status.replaceAll("_", " ")}
    </span>
  );
}

function App() {
  const [page, setPage] = useState("Overview");
  const [disputes, setDisputes] = useState<Dispute[]>([]);
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [manualReviews, setManualReviews] = useState<ManualReview[]>([]);
  const [reviewTab, setReviewTab] = useState<"manual" | "proposals">("manual");
  const [selectedManualReference, setSelectedManualReference] = useState("");
  const [selectedManualReview, setSelectedManualReview] = useState<ManualReview | null>(null);
  const [manualReviewComments, setManualReviewComments] = useState("");
  const [manualReviewStatus, setManualReviewStatus] = useState("UNDER_REVIEW");
  const [manualReviewLoading, setManualReviewLoading] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [search, setSearch] = useState("");
  const [mobileMenu, setMobileMenu] = useState(false);
  const [profileOpen, setProfileOpen] = useState(false);
  const [notificationsOpen, setNotificationsOpen] = useState(false);
  const [generatingCase, setGeneratingCase] = useState("");

const [complaintTransactionId, setComplaintTransactionId] = useState("");
const [complaintAmount, setComplaintAmount] = useState("");
const [complaintTime, setComplaintTime] = useState("");
const [complaint, setComplaint] = useState("");
const [complaintResult, setComplaintResult] =
  useState<ComplaintResult | null>(null);
const [complaintLoading, setComplaintLoading] = useState(false);

  const [policyQuestion, setPolicyQuestion] = useState("");
  const [policyResult, setPolicyResult] = useState<unknown>(null);
  const [policyLoading, setPolicyLoading] = useState(false);

  const [selectedCase, setSelectedCase] = useState("");
  const [proposal, setProposal] = useState<Proposal | null>(null);
  
  const [reviewComments, setReviewComments] = useState("");
  const [reviewLoading, setReviewLoading] = useState(false);
  const [resolutionEvidence, setResolutionEvidence] = useState("");
  const [confirmationLoading, setConfirmationLoading] = useState(false);
  const [notice, setNotice] = useState("");

  const loadData = useCallback(async () => {
    setLoading(true);
    setError("");
    try {
      const [caseData, transactionData, manualReviewData] = await Promise.all([
        api<Dispute[]>("/disputes"),
        api<Transaction[]>("/transactions"),
        api<ManualReview[]>("/manual-reviews"),
      ]);
      setDisputes(Array.isArray(caseData) ? caseData : []);
      setTransactions(Array.isArray(transactionData) ? transactionData : []);
      const reviews = Array.isArray(manualReviewData) ? manualReviewData : [];
      setManualReviews(reviews);
      if (selectedManualReference) {
        setSelectedManualReview(
          reviews.find(r => r.reviewReference === selectedManualReference) || null
        );
      }
    } catch (e) {
      setError(e instanceof Error ? e.message : "Unable to load backend data.");
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadData();
  }, [loadData]);

  const openCount = disputes.filter(d => d.status === "OPEN").length;
  const investigatingCount = disputes.filter(d => d.status === "INVESTIGATING").length;
  const resolvedCount = disputes.filter(d => d.status === "RESOLVED").length;
  const pendingProposalCount = disputes.filter(
  d => d.status === "ACTION_PROPOSED"
).length;

const pendingManualReviewCount = manualReviews.filter(
  r => !["VERIFIED", "REJECTED"].includes(r.status)
).length;

const pendingCount =
  pendingProposalCount + pendingManualReviewCount;

  const filteredDisputes = disputes.filter(d =>
    `${d.caseReference} ${d.issueType} ${d.status} ${d.transaction?.transactionId || ""}`
      .toLowerCase().includes(search.toLowerCase())
  );

  const filteredTransactions = transactions.filter(t =>
    `${t.transactionId} ${t.payerAccount} ${t.receiverAccount} ${t.status}`
      .toLowerCase().includes(search.toLowerCase())
  );

  const showNotice = (message: string) => {
    setNotice(message);
    window.setTimeout(() => setNotice(""), 3500);
  };

  async function analyzeComplaint() {
  if (
    !complaintTransactionId.trim() ||
    !complaintAmount ||
    !complaintTime ||
    !complaint.trim() ||
    Number(complaintAmount) <= 0
  ) {
    showNotice("Please complete all complaint details.");
    return;
  }

  setComplaintLoading(true);
  setComplaintResult(null);

  try {
    const result = await api<ComplaintResult>("/complaints/analyze", {
      method: "POST",
      body: JSON.stringify({
        transactionId: complaintTransactionId.trim(),
        amount: Number(complaintAmount),
        transactionTime: complaintTime.length === 16 ? `${complaintTime}:00` : complaintTime,
        complaintText: complaint.trim(),
      }),
    });

    setComplaintResult(result);
    showNotice("AI complaint analysis completed.");
  } catch (e) {
    showNotice(
      e instanceof Error ? e.message : "Complaint analysis failed."
    );
  } finally {
    setComplaintLoading(false);
  }
}

  async function loadManualReview(reference: string) {
    setSelectedManualReference(reference);
    setSelectedManualReview(null);
    setManualReviewComments("");
    try {
      const result = await api<ManualReview>(`/manual-reviews/${reference}`);
      setSelectedManualReview(result);
      setManualReviewStatus(
        result.status === "PENDING_REVIEW" ? "UNDER_REVIEW" : result.status
      );
      setManualReviewComments(result.reviewerComments || "");
    } catch (e) {
      showNotice(e instanceof Error ? e.message : "Could not load manual review.");
    }
  }

  async function updateManualReview() {
    if (!selectedManualReference) return;
    setManualReviewLoading(true);
    try {
      const updated = await api<ManualReview>(
        `/manual-reviews/${selectedManualReference}/status`,
        {
          method: "PATCH",
          body: JSON.stringify({
            status: manualReviewStatus,
            reviewerComments: manualReviewComments.trim()
          })
        }
      );
      setSelectedManualReview(updated);
      setManualReviews(current =>
        current.map(item =>
          item.reviewReference === updated.reviewReference ? updated : item
        )
      );
      showNotice("Manual review updated.");
      await loadData();
    } catch (e) {
      showNotice(e instanceof Error ? e.message : "Manual review update failed.");
    } finally {
      setManualReviewLoading(false);
    }
  }

  async function retrievePolicy() {
  if (!policyQuestion.trim()) return;

  setPolicyLoading(true);
  setPolicyResult(null);

  try {
    const result = await api<{ answer: string }>(
      `/rag/answer?question=${encodeURIComponent(policyQuestion)}`
    );

    setPolicyResult(result);
  } catch (e) {
    showNotice(
      e instanceof Error ? e.message : "Policy answer generation failed."
    );
  } finally {
    setPolicyLoading(false);
  }
}
  async function loadProposal(caseReference: string) {
    setSelectedCase(caseReference);
    setProposal(null);
    setReviewComments("");
    setResolutionEvidence("");

    try {
      const result = await api<Proposal>(
        `/resolutions/${caseReference}`
      );
      setProposal(result);
      setResolutionEvidence(result.resolutionEvidence || "");
    } catch (e) {
      showNotice(
        e instanceof Error ? e.message : "Could not load proposal."
      );
    }
  }
  async function startInvestigation(caseReference: string) {
    try {
      await api<Dispute>(
        `/disputes/${caseReference}/status?status=INVESTIGATING`,
        { method: "PATCH" }
      );
      showNotice(`${caseReference} moved to investigation.`);
      await loadData();
    } catch (e) {
      showNotice(e instanceof Error ? e.message : "Could not start investigation.");
    }
  }

  async function generateProposal(caseReference: string) {
    setGeneratingCase(caseReference);
    try {
      const result = await api<Proposal>(`/resolutions/${caseReference}/generate`, {
        method: "POST",
      });
      setSelectedCase(caseReference);
      setProposal(result);
      setReviewComments("");
      setResolutionEvidence(result.resolutionEvidence || "");
      setPage("Review Queue");
      setReviewTab("proposals");
      showNotice(`Resolution proposal generated for ${caseReference}.`);
      await loadData();
    } catch (e) {
      showNotice(e instanceof Error ? e.message : "Could not generate proposal.");
    } finally {
      setGeneratingCase("");
    }
  }

  async function reviewProposal(action: "approve" | "reject") {
    if (!selectedCase || !reviewComments.trim()) {
      showNotice("Please enter reviewer comments first.");
      return;
    }
    setReviewLoading(true);
    try {
      const result = await api<Proposal>(
        `/resolutions/${selectedCase}/${action}`,
        {
          method: "POST",
          body: JSON.stringify({ comments: reviewComments }),
        }
      );
      setProposal(result);
      showNotice(`Proposal ${action === "approve" ? "approved" : "rejected"}.`);
      await loadData();
    } catch (e) {
      showNotice(e instanceof Error ? e.message : "Review action failed.");
    } finally {
      setReviewLoading(false);
    }
  }
  async function confirmResolution() {
  if (!selectedCase) {
    showNotice("No dispute case selected.");
    return;
  }

  if (resolutionEvidence.trim().length < 10) {
    showNotice("Please enter resolution evidence of at least 10 characters.");
    return;
  }

  setConfirmationLoading(true);

  try {
    const result = await api<Proposal>(
      `/resolutions/${selectedCase}/confirm-resolution`,
      {
        method: "POST",
        body: JSON.stringify({
          evidence: resolutionEvidence.trim(),
        }),
      }
    );

    setProposal(result);
    setResolutionEvidence("");
    showNotice("Resolution confirmed. Dispute marked as resolved.");
    await loadData();
  } catch (e) {
    showNotice(
      e instanceof Error
        ? e.message
        : "Could not confirm resolution."
    );
  } finally {
    setConfirmationLoading(false);
  }
}

  return (
    <div className="app-shell">
      {mobileMenu && (
        <button className="mobile-backdrop" onClick={() => setMobileMenu(false)} />
      )}

      <aside className={`sidebar ${mobileMenu ? "sidebar-open" : ""}`}>
        <div className="brand">
          <div className="brand-mark"><img src="/image.png" alt="DisputeFlow" className="brand-logo" /></div>
          <div>
            <h2>DisputeFlow</h2>
            <span>UPI DISPUTE ENGINE</span>
          </div>
          <button className="mobile-close" onClick={() => setMobileMenu(false)}>
            <XCircle size={19} />
          </button>
        </div>

        <div className="nav-label">WORKSPACE</div>
        <nav className="navigation">
          {navigation.map(item => {
            const Icon = item.icon;
            return (
              <button
                key={item.name}
                className={`nav-item ${page === item.name ? "active" : ""}`}
                onClick={() => {
                  setPage(item.name);
                  setProfileOpen(false);
                  setNotificationsOpen(false);
                  setSearch("");
                  setMobileMenu(false);
                }}
              >
                <Icon size={18} />
                <span>{item.name}</span>
                {item.name === "Review Queue" && pendingCount > 0 && (
                  <span className="nav-count">{pendingCount}</span>
                )}
              </button>
            );
          })}
        </nav>

        <div className="sidebar-bottom">
          <div className="sidebar-help">
            <div className="help-icon"><ShieldCheck size={18} /></div>
            <strong>Secure workspace</strong>
            <span>Prototype environment</span>
          </div>
          <div className="profile">
            <div className="avatar">AD</div>
            <div className="profile-text">
              <strong>Administrator</strong>
              <span>Dispute Officer</span>
            </div>
            <ChevronDown size={16} />
          </div>
        </div>
      </aside>

      <main className="main-content">
        <header className="topbar">
          <div className="topbar-left">
            <button className="mobile-menu-button" onClick={() => setMobileMenu(true)} aria-label="Open navigation">
              <Menu size={21} />
            </button>
            
            <div className="breadcrumb">
              <span>Workspace</span><span className="breadcrumb-separator">/</span><strong>{page}</strong>
            </div>
          </div>
          <div className="topbar-right">
            <div className="system-indicator">
              <span className="online-dot" /> Backend connected
            </div>
            <div className="header-menu-wrap">
              <button
                className={`top-icon ${notificationsOpen ? "is-open" : ""}`}
                aria-label="Notifications"
                aria-expanded={notificationsOpen}
                onClick={() => { setNotificationsOpen(v => !v); setProfileOpen(false); }}
              >
                <Bell size={19} />
                {(manualReviews.filter(r => !["VERIFIED", "REJECTED"].includes(r.status)).length + pendingCount) > 0 && <span className="notification-dot" />}
              </button>
              {notificationsOpen && (
                <div className="header-popover notification-popover">
                  <strong>Notifications</strong>
                  <p>{manualReviews.filter(r => !["VERIFIED", "REJECTED"].includes(r.status)).length} manual complaints awaiting review.</p>
                  <p>{pendingProposalCount} AI proposals awaiting approval.</p>
                  <button className="popover-link" onClick={() => { setPage("Review Queue"); setReviewTab("manual"); setNotificationsOpen(false); }}>
                    Open review queue <ArrowRight size={14} />
                  </button>
                </div>
              )}
            </div>
            <div className="header-menu-wrap">
              <button
                className="profile-trigger"
                aria-expanded={profileOpen}
                onClick={() => { setProfileOpen(v => !v); setNotificationsOpen(false); }}
              >
                <span className="avatar top-avatar">AD</span>
                <span className="header-profile-copy"><strong>Administrator</strong><small>Dispute Officer</small></span>
                <ChevronDown size={15} />
              </button>
              {profileOpen && (
                <div className="header-popover profile-popover">
                  <strong>Administrator</strong>
                  <p>Dispute Officer · Prototype workspace</p>
                  <button className="popover-link" onClick={() => { setProfileOpen(false); setPage("Overview"); }}>
                    Back to overview <ArrowRight size={14} />
                  </button>
                </div>
              )}
            </div>
          </div>
        </header>

        <div className="page-content">
          <div className="page-heading">
            <div>
              <div className="eyebrow">UPI DISPUTE MANAGEMENT</div>
              <h1>{page}</h1>
              <p>{pageDescription(page)}</p>
            </div>
            <button className="button-secondary" onClick={loadData} disabled={loading}>
              {loading ? <LoaderCircle className="spin" size={16} /> : <RefreshCw size={16} />}
              Refresh
            </button>
          </div>

          {error && (
            <div className="alert alert-error">
              <AlertCircle size={18} />
              <span>{error}</span>
              <button onClick={loadData}>Retry</button>
            </div>
          )}

          {notice && (
            <div className="toast"><CheckCircle2 size={17} />{notice}</div>
          )}

          {page === "Overview" && (
            <>
              <div className="stats-grid">
                <StatCard title="Transactions" value={transactions.length}
                  note="Recorded transactions" icon={<Wallet size={19} />} color="blue" />
                <StatCard title="Open disputes" value={openCount}
                  note="Awaiting investigation" icon={<AlertCircle size={19} />} color="orange" />
                <StatCard title="Under investigation" value={investigatingCount}
                  note="Currently being reviewed" icon={<Clock3 size={19} />} color="purple" />
                <StatCard title="Resolved cases" value={resolvedCount}
                  note="Completed review workflow" icon={<CheckCircle2 size={19} />} color="green" />
              </div>

              <div className="dashboard-grid">
                <section className="panel main-panel">
                  <PanelHeading title="Recent disputes" subtitle="Latest cases recorded in your system"
                    action={<button className="text-button" onClick={() => setPage("Disputes")}>View all <ArrowRight size={15} /></button>} />
                  <DisputeTable disputes={filteredDisputes.slice(0, 6)} loading={loading} onGenerate={generateProposal} onStartInvestigation={startInvestigation} generatingCase={generatingCase} />
                </section>

                <div className="right-column">
                  <section className="panel overview-panel">
                    <PanelHeading title="Case overview" subtitle="Current dispute distribution" />
                    <ProgressRow label="Open" value={openCount} total={disputes.length} color="orange" />
                    <ProgressRow label="Investigating" value={investigatingCount} total={disputes.length} color="blue" />
                    <ProgressRow label="Awaiting review" value={pendingCount} total={disputes.length} color="purple" />
                    <ProgressRow label="Resolved" value={resolvedCount} total={disputes.length} color="green" />
                  </section>

                  <section className="policy-promo">
                    <div className="promo-icon"><Sparkles size={20} /></div>
                    <h3>Policy-backed decisions</h3>
                    <p>Retrieve relevant RBI policy passages to support dispute reviews.</p>
                    <button onClick={() => setPage("Policy & RAG")}>Explore policy tools <ArrowRight size={15} /></button>
                  </section>
                </div>
              </div>
            </>
          )}

          {page === "Disputes" && (
            <section className="panel">
              <PanelHeading title="All disputes" subtitle={`${disputes.length} cases in the system`} />
              <SearchBar value={search} onChange={setSearch} placeholder="Search case reference, issue or status..." />
              <DisputeTable disputes={filteredDisputes} loading={loading} onGenerate={generateProposal} onStartInvestigation={startInvestigation} generatingCase={generatingCase} />
            </section>
          )}

          {page === "Transactions" && (
            <section className="panel">
              <PanelHeading title="Transaction records" subtitle={`${transactions.length} recorded transactions`} />
              <SearchBar value={search} onChange={setSearch} placeholder="Search transaction ID or account..." />
              <div className="table-wrap">
                <table>
                  <thead><tr><th>TRANSACTION ID</th><th>PAYER ACCOUNT</th><th>RECEIVER ACCOUNT</th><th>AMOUNT</th><th>STATUS</th><th>DATE</th></tr></thead>
                  <tbody>
                    {filteredTransactions.map(t => (
                      <tr key={t.id}>
                        <td className="primary-cell">{t.transactionId}</td>
                        <td>{t.payerAccount}</td>
                        <td>{t.receiverAccount}</td>
                        <td className="amount">{formatMoney(t.amount)}</td>
                        <td><StatusBadge status={t.status} /></td>
                        <td>{formatDate(t.transactionTime)}</td>
                      </tr>
                    ))}
                    {!loading && filteredTransactions.length === 0 && <EmptyRow columns={6} />}
                    {loading && <EmptyRow columns={6} message="Loading transactions..." />}
                  </tbody>
                </table>
              </div>
            </section>
          )}
        {page === "Complaints" && (
  <section className="panel tool-panel complaint-panel">
    <PanelHeading
      title="Raise a complaint"
      subtitle="Share your UPI transaction details and explain what happened. Our AI will analyze your complaint."
    />

    <div className="complaint-section-title">TRANSACTION DETAILS</div>

    <div className="form-grid">
      <div>
        <label className="field-label">UPI TRANSACTION ID</label>
        <input
          className="form-input"
          type="text"
          value={complaintTransactionId}
          onChange={e => setComplaintTransactionId(e.target.value)}
          placeholder="e.g. UPI10004"
        />
      </div>

      <div>
        <label className="field-label">TRANSACTION AMOUNT (₹)</label>
        <input
          className="form-input"
          type="number"
          min="0.01"
          step="0.01"
          value={complaintAmount}
          onChange={e => setComplaintAmount(e.target.value)}
          placeholder="e.g. 1800"
        />
      </div>

      <div className="full-width">
        <label className="field-label">TRANSACTION DATE & TIME</label>
        <input
          className="form-input"
          type="datetime-local"
          value={complaintTime}
          onChange={e => setComplaintTime(e.target.value)}
        />
      </div>
    </div>

    <div className="complaint-section-title">DESCRIBE YOUR ISSUE</div>

    <label className="field-label">YOUR COMPLAINT</label>
    <textarea
      className="large-textarea"
      value={complaint}
      onChange={e => setComplaint(e.target.value)}
      placeholder="Explain what happened in your own words. You can write in Hindi, English or Hinglish. Example: Mere account se paise kat gaye lekin receiver ko nahi mile..."
      maxLength={2000}
    />

    <div className="complaint-language-note">
      <span> <strong>Supported languages:</strong> Hindi · English · Hinglish</span>
      <span>{complaint.length}/2000</span>
    </div>

    <div className="complaint-ai-note">
      <Sparkles size={19} />
      <div>
        <strong>AI-powered complaint analysis</strong>
        <p>
          AI automatically detects the language, understands the issue
          and identifies the complaint category.
        </p>
      </div>
    </div>

    <div className="form-footer">
      <span>All fields are required · Minimum 10 characters in complaint</span>
      <button
        className="button-primary"
        onClick={analyzeComplaint}
        disabled={
          complaintLoading ||
          !complaintTransactionId.trim() ||
          !complaintAmount ||
          Number(complaintAmount) <= 0 ||
          !complaintTime ||
          complaint.trim().length < 10
        }
      >
        {complaintLoading ? (
          <LoaderCircle className="spin" size={16} />
        ) : (
          <Sparkles size={16} />
        )}
        Analyze complaint
      </button>
    </div>

    {complaintResult && (
      <div className="result-box complaint-result">
        <h3>AI complaint analysis</h3>

        <div className="complaint-result-grid">
          <div>
            <span>TRANSACTION ID</span>
            <strong>{complaintResult.transactionId}</strong>
          </div>
          <div>
            <span>AMOUNT</span>
            <strong>{formatMoney(complaintResult.amount)}</strong>
          </div>
          <div>
            <span>DETECTED LANGUAGE</span>
            <strong>{complaintResult.language}</strong>
          </div>
          <div>
            <span>IDENTIFIED ISSUE</span>
            <strong>
              {complaintResult.issueType.replaceAll("_", " ")}
            </strong>
          </div>
        </div>

        <div className="complaint-summary">
          <strong>AI understanding</strong>
          <p>{complaintResult.message}</p>
        </div>

        <div className="complaint-validation">
          <strong>Transaction verification</strong>
          <p>
            {complaintResult.transactionFound
              ? "Transaction ID found in simulated records."
              : "Transaction ID not found in simulated records."}
          </p>
          {complaintResult.transactionFound && (
            <p>
              Amount match: {complaintResult.amountMatches ? "Yes" : "No"}
            </p>
          )}
          <p>{complaintResult.validationMessage}</p>
          {complaintResult.manualReviewReference && (
            <div className="manual-review-result-link">
              <strong>Manual review reference: {complaintResult.manualReviewReference}</strong>
              <button className="text-button" onClick={() => {
                setPage("Review Queue");
                setReviewTab("manual");
                loadManualReview(complaintResult.manualReviewReference!);
              }}>
                Open in Review Queue <ArrowRight size={15} />
              </button>
            </div>
          )}
        </div>
      </div>
    )}
  </section>
)}

          {page === "Policy & RAG" && (
            <section className="panel tool-panel">
              <PanelHeading title="RBI policy retrieval" subtitle="Search the ingested RBI document for relevant policy passages." />
              <label className="field-label">POLICY QUESTION</label>
              <textarea
                className="large-textarea short-textarea"
                value={policyQuestion}
                onChange={e => setPolicyQuestion(e.target.value)}
                placeholder="What is the applicable timeline when a UPI fund transfer is debited but the beneficiary is not credited?"
              />
              <div className="form-footer">
                <span>Answers are based on retrieved document passages.</span>
                <button className="button-primary" onClick={retrievePolicy} disabled={policyLoading || !policyQuestion.trim()}>
                  {policyLoading ? <LoaderCircle className="spin" size={16} /> : <FileSearch size={16} />}
                  Retrieve policy
                </button>
              </div>
              
{policyResult !== null && (
  <div className="policy-answer">
    <div className="policy-answer-heading">
      <div className="policy-answer-icon">
        <ShieldCheck size={19} />
      </div>
      <div>
        <h3>Policy explanation</h3>
        <span>AI-generated from retrieved RBI document passages</span>
      </div>
    </div>

    <div className="policy-answer-content">
  <ReactMarkdown
    remarkPlugins={[remarkGfm]}
    components={{
      h1: ({ children }) => <h2>{children}</h2>,
      h2: ({ children }) => <h3>{children}</h3>,
      h3: ({ children }) => <h4>{children}</h4>,
      p: ({ children }) => <p>{children}</p>,
      ul: ({ children }) => <ul>{children}</ul>,
      ol: ({ children }) => <ol>{children}</ol>,
      li: ({ children }) => <li>{children}</li>,
      strong: ({ children }) => <strong>{children}</strong>,
      blockquote: ({ children }) => (
        <blockquote>{children}</blockquote>
      ),
    }}
  >
    {typeof policyResult === "object" &&
    policyResult !== null &&
    "answer" in policyResult
      ? String(policyResult.answer)
      : "No explanation available."}
  </ReactMarkdown>
</div>
  </div>
)}
              <div className="disclaimer">
                <ShieldCheck size={17} />
                <span>Retrieved policy text should be checked against the latest applicable RBI circular before real-world use.</span>
              </div>
            </section>
          )}

          {page === "Review Queue" && (
            <div>
              <div className="review-tabs" role="tablist" aria-label="Review queue type">
                <button className={`review-tab ${reviewTab === "manual" ? "active" : ""}`} onClick={() => setReviewTab("manual")}>
                  Manual verification
                  <span>{manualReviews.filter(r => !["VERIFIED", "REJECTED"].includes(r.status)).length}</span>
                </button>
                <button className={`review-tab ${reviewTab === "proposals" ? "active" : ""}`} onClick={() => setReviewTab("proposals")}>
                  AI proposal approvals
                  <span>{pendingProposalCount}</span>
                </button>
              </div>

              {reviewTab === "manual" ? (
                <div className="review-layout">
                  <section className="panel review-list">
                    <PanelHeading title="Manual verification" subtitle={`${manualReviews.length} complaint review records`} />
                    {manualReviews.length === 0 ? (
                      <div className="empty-block"><CheckCircle2 size={25} /><strong>No manual reviews yet</strong><span>Submit a complaint that requires manual verification. It will appear here once the backend saves it.</span><button className="button-secondary empty-action" onClick={() => setPage("Complaints")}>Open complaints <ArrowRight size={14} /></button></div>
                    ) : manualReviews.map(item => (
                      <button key={item.reviewReference} className={`review-case ${selectedManualReference === item.reviewReference ? "selected" : ""}`} onClick={() => loadManualReview(item.reviewReference)}>
                        <div><strong>{item.reviewReference}</strong><span>{item.transactionId} · {item.issueType.replaceAll("_", " ")}</span><span>{formatDate(item.createdAt)}</span></div>
                        <StatusBadge status={item.status} />
                      </button>
                    ))}
                  </section>

                  <section className="panel proposal-panel">
                    {!selectedManualReference ? (
                      <div className="empty-block"><FileSearch size={27} /><strong>Select a complaint</strong><span>Choose a manual review to inspect its details.</span></div>
                    ) : !selectedManualReview ? (
                      <div className="empty-block"><LoaderCircle className="spin" size={24} /><span>Loading manual review...</span></div>
                    ) : (
                      <>
                        <PanelHeading title={selectedManualReview.reviewReference} subtitle="Officer verification record" />
                        <div className="manual-review-detail">
                          <div className="manual-review-meta">
                            <div><span>TRANSACTION ID</span><strong>{selectedManualReview.transactionId}</strong></div>
                            <div><span>AMOUNT</span><strong>{formatMoney(selectedManualReview.amount)}</strong></div>
                            <div><span>TRANSACTION TIME</span><strong>{formatDate(selectedManualReview.transactionTime)}</strong></div>
                            <div><span>LANGUAGE</span><strong>{selectedManualReview.language}</strong></div>
                            <div><span>AI ISSUE CATEGORY</span><strong>{selectedManualReview.issueType.replaceAll("_", " ")}</strong></div>
                            <div><span>STATUS</span><strong><StatusBadge status={selectedManualReview.status} /></strong></div>
                          </div>
                          <div className="manual-review-section"><strong>Reason for manual verification</strong><p>{selectedManualReview.reviewReason}</p></div>
                          <div className="manual-review-section"><strong>Customer complaint</strong><p>{selectedManualReview.complaintText}</p></div>
                          <div className="manual-review-section"><strong>AI summary</strong><p>{selectedManualReview.aiSummary}</p></div>
                          <div className="manual-review-checks">
                            <span>Transaction ID found: <strong>{selectedManualReview.transactionFound ? "Yes" : "No"}</strong></span>
                            <span>Amount matches: <strong>{selectedManualReview.amountMatches ? "Yes" : "No"}</strong></span>
                          </div>
                        </div>
                        {!["VERIFIED", "REJECTED"].includes(selectedManualReview.status) ? (
                          <>
                            <label className="field-label">OFFICER REVIEW STATUS</label>
                            <select className="form-input manual-status-select" value={manualReviewStatus} onChange={e => setManualReviewStatus(e.target.value)}>
                              {["PENDING_REVIEW", "UNDER_REVIEW", "NEEDS_INFORMATION"].includes(selectedManualReview.status) && <option value="UNDER_REVIEW">Under review</option>}
                              <option value="NEEDS_INFORMATION">Needs information</option>
                              <option value="VERIFIED">Verified</option>
                              <option value="REJECTED">Rejected</option>
                              {selectedManualReview.status === "NEEDS_INFORMATION" && <option value="UNDER_REVIEW">Under review</option>}
                            </select>
                            <label className="field-label">REVIEWER COMMENTS</label>
                            <textarea className="review-textarea" value={manualReviewComments} onChange={e => setManualReviewComments(e.target.value)} placeholder="Record checks performed and review findings..." />
                            <div className="review-actions">
                              <button className="button-primary" disabled={manualReviewLoading} onClick={updateManualReview}>
                                {manualReviewLoading ? <LoaderCircle className="spin" size={16} /> : <Check size={16} />}
                                Save review
                              </button>
                            </div>
                          </>
                        ) : (
                          <div className="manual-review-section"><strong>Review closed</strong><p>This record is {selectedManualReview.status.toLowerCase()}. Its status cannot be changed.</p></div>
                        )}
                        {selectedManualReview.reviewerComments && <div className="manual-review-section"><strong>Previous reviewer comments</strong><p>{selectedManualReview.reviewerComments}</p></div>}
                      </>
                    )}
                  </section>
                </div>
              ) : (
                <div className="review-layout">
                  <section className="panel review-list">
                    <PanelHeading title="Pending proposals" subtitle="AI-generated resolutions awaiting officer approval" />
                    {disputes.filter(d => d.status === "ACTION_PROPOSED").length === 0 ? (
                      <div className="empty-block">
                        <CheckCircle2 size={25} />
                        <strong>No pending proposals</strong>
                        <span>To create one, open Disputes and select Generate proposal on a case with INVESTIGATING status.</span>
                        <button className="button-secondary empty-action" onClick={() => setPage("Disputes")}>Go to disputes <ArrowRight size={14} /></button>
                      </div>
                    ) : disputes.filter(d => d.status === "ACTION_PROPOSED").map(d => (
                      <button key={d.id} className={`review-case ${selectedCase === d.caseReference ? "selected" : ""}`} onClick={() => loadProposal(d.caseReference)}>
                        <div><strong>{d.caseReference}</strong><span>{d.issueType.replaceAll("_", " ")}</span></div><ArrowRight size={17} />
                      </button>
                    ))}
                  </section>
                  <section className="panel proposal-panel">
                    {!selectedCase ? (
                      <div className="empty-block"><FileText size={27} /><strong>Select a case to review</strong><span>First generate a proposal for an INVESTIGATING case from the Disputes page. It will then appear in the list on the left.</span><button className="button-secondary empty-action" onClick={() => setPage("Disputes")}>Go to disputes <ArrowRight size={14} /></button></div>
                    ) : proposal ? (
                      <>
                        <PanelHeading title={proposal.caseReference} subtitle="AI-generated resolution proposal" />
                        <div className="proposal-status"><StatusBadge status={proposal.status} /></div>
                        <div className="proposal-content">{proposal.proposedResolution}</div>
                        <div className="policy-reference"><strong>Policy references</strong><p>{proposal.policyReferences || "No policy references provided."}</p></div>
                        {proposal.status === "PENDING_REVIEW" && (
                          <>
                            <label className="field-label">REVIEWER COMMENTS</label>
                            <textarea className="review-textarea" value={reviewComments} onChange={e => setReviewComments(e.target.value)} placeholder="Enter your review comments..." />
                            <div className="review-actions">
                              <button className="button-danger" disabled={reviewLoading} onClick={() => reviewProposal("reject")}><XCircle size={16} /> Reject</button>
                              <button className="button-primary" disabled={reviewLoading} onClick={() => reviewProposal("approve")}><Check size={16} /> Approve proposal</button>
                            </div>
                          </>
                        )}
                        {proposal.reviewerComments && <div className="policy-reference"><strong>Reviewer comments</strong><p>{proposal.reviewerComments}</p></div>}
                        {proposal.status === "APPROVED" &&
  !proposal.resolutionEvidence && (
    <div className="policy-reference">
      <strong>Resolution confirmation required</strong>

      <p>
        The proposal has been approved, but the dispute is not yet resolved.
        Provide evidence that the proposed resolution was actually completed.
      </p>

      <label className="field-label">
        RESOLUTION EVIDENCE
      </label>

      <textarea
        className="review-textarea"
        value={resolutionEvidence}
        onChange={e => setResolutionEvidence(e.target.value)}
        placeholder="Example: Refund of ₹999 was credited to the payer's account. Reference number: REF123456..."
      />

      <p>
        Minimum 10 characters. Enter actual confirmation evidence,
        not just an approval comment.
      </p>

      <div className="review-actions">
        <button
          className="button-primary"
          disabled={
            confirmationLoading ||
            resolutionEvidence.trim().length < 10
          }
          onClick={confirmResolution}
        >
          {confirmationLoading
            ? <LoaderCircle className="spin" size={16} />
            : <CheckCircle2 size={16} />}
          Confirm resolution
        </button>
      </div>
    </div>
  )}

{proposal.resolutionEvidence && (
  <div className="policy-reference">
    <strong>Resolution evidence recorded</strong>
    <p>{proposal.resolutionEvidence}</p>
    <StatusBadge status="RESOLVED" />
  </div>
)}
                      </>
                    ) : <div className="empty-block"><LoaderCircle className="spin" size={24} /><span>Loading proposal...</span></div>}
                  </section>
                </div>
              )}
            </div>
          )}
        </div>
      </main>
    </div>
  );
}

function pageDescription(page: string) {
  const descriptions: Record<string, string> = {
    Overview: "Monitor transactions, investigate disputes and track resolutions.",
    Transactions: "View and search simulated UPI transaction records.",
    Disputes: "Review all detected transaction disputes and their current status.",
    Complaints: "Analyze customer complaints and extract relevant transaction details.",
    "Policy & RAG": "Retrieve policy evidence from your ingested RBI document.",
    "Review Queue": "Handle manual complaint verification and approve AI-generated resolution proposals.",
  };
  return descriptions[page] || "";
}

function StatCard({ title, value, note, icon, color }: {
  title: string; value: number; note: string; icon: ReactNode; color: string;
}) {
  return (
    <div className="stat-card">
      <div className="stat-card-top">
        <div className={`stat-icon ${color}`}>{icon}</div>
        <span className="stat-kicker">LIVE</span>
      </div>
      <div className="stat-number">{value}</div>
      <div className="stat-title">{title}</div>
      <div className="stat-note">{note}</div>
    </div>
  );
}

function PanelHeading({ title, subtitle, action }: {
  title: string; subtitle: string; action?: ReactNode;
}) {
  return (
    <div className="panel-heading">
      <div><h2>{title}</h2><p>{subtitle}</p></div>
      {action}
    </div>
  );
}

function DisputeTable({
  disputes, loading, onGenerate, onStartInvestigation, generatingCase
}: {
  disputes: Dispute[];
  loading: boolean;
  onGenerate: (caseReference: string) => void;
  onStartInvestigation: (caseReference: string) => void;
  generatingCase: string;
}) {
  return (
    <div className="table-wrap">
      <table>
        <thead><tr><th>CASE REFERENCE</th><th>ISSUE TYPE</th><th>AMOUNT</th><th>CREATED</th><th>STATUS</th><th>ACTION</th></tr></thead>
        <tbody>
          {loading ? <EmptyRow columns={6} message="Loading disputes..." /> :
            disputes.map(d => (
              <tr key={d.id}>
                <td><span className="primary-cell">{d.caseReference}</span><span className="sub-cell">{d.transaction?.transactionId || "—"}</span></td>
                <td className="issue-cell">{d.issueType.replaceAll("_", " ")}</td>
                <td className="amount">{formatMoney(d.transaction?.amount)}</td>
                <td>{formatDate(d.createdAt)}</td>
                <td><StatusBadge status={d.status} /></td>
                <td>
                  {d.status === "OPEN" || d.status === "ESCALATED" ? (
                    <button className="table-action-button" onClick={() => onStartInvestigation(d.caseReference)}>
                      <ArrowRight size={13} />
{d.status === "ESCALATED"
  ? "Resume investigation"
  : "Start investigation"}
                    </button>
                  ) : d.status === "INVESTIGATING" ? (
                    <button
                      className="table-action-button"
                      disabled={generatingCase === d.caseReference}
                      onClick={() => onGenerate(d.caseReference)}
                    >
                      {generatingCase === d.caseReference ? <LoaderCircle className="spin" size={13} /> : <Sparkles size={13} />}
                      Generate proposal
                    </button>
                  ) : (
                    <span className="sub-cell">{d.status === "ACTION_PROPOSED" ? "Awaiting approval" : "No action available"}</span>
                  )}
                </td>
              </tr>
            ))}
          {!loading && disputes.length === 0 && <EmptyRow columns={6} message="No disputes found." />}
        </tbody>
      </table>
    </div>
  );
}

function EmptyRow({ columns, message = "No records found." }: { columns: number; message?: string }) {
  return <tr><td colSpan={columns} className="empty-row">{message}</td></tr>;
}

function SearchBar({ value, onChange, placeholder }: {
  value: string; onChange: (value: string) => void; placeholder: string;
}) {
  return (
    <div className="search-wrap">
      <Search size={17} />
      <input value={value} onChange={e => onChange(e.target.value)} placeholder={placeholder} />
    </div>
  );
}

function ProgressRow({ label, value, total, color }: {
  label: string; value: number; total: number; color: string;
}) {
  return (
    <div className="progress-row">
      <div className="progress-label"><span><i className={`progress-dot ${color}`} />{label}</span><strong>{value}</strong></div>
      <div className="progress-track"><div className={`progress-fill ${color}`} style={{ width: `${total ? value / total * 100 : 0}%` }} /></div>
    </div>
  );
}


export default App;
