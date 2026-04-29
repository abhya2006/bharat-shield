import React, { useEffect, useMemo, useState } from "react";
import { createRoot } from "react-dom/client";
import {
  Activity,
  ArrowRight,
  Bot,
  Building2,
  CheckCircle2,
  Gauge,
  Globe2,
  KeyRound,
  Lock,
  LogOut,
  Mail,
  Network,
  OctagonAlert,
  Play,
  RotateCcw,
  Send,
  ShieldCheck,
  TimerReset,
  Radio,
  Users,
} from "lucide-react";
import { checkScam, clearToken, federatedUpdate, fetchCentralRegistry, fetchSummary, hasSession, login, migrateSession, readProfile, scoreTransaction } from "./services/api";
import "./styles.css";

migrateSession();

const samples = [
  {
    name: "Normal UPI",
    userId: "U001",
    amount: 500,
    beneficiaryId: "B100",
    deviceId: "D101",
    ipAddress: "49.36.1.10",
    location: "Delhi",
    paymentMode: "UPI",
  },
  {
    name: "Genuine High Value",
    userId: "U001",
    amount: 100000,
    beneficiaryId: "B100",
    deviceId: "D101",
    ipAddress: "49.36.1.10",
    location: "Delhi",
    paymentMode: "UPI",
    transactionCountLast10Min: 1,
    userDailyTotal: 100000,
    deviceAgeDays: 180,
    beneficiaryAgeDays: 365,
    simSwapRecent: false,
    payeeRiskTier: "STANDARD",
  },
  {
    name: "Fraud Ring",
    userId: "U003",
    amount: 95000,
    beneficiaryId: "MULE900",
    deviceId: "root-emu-01",
    ipAddress: "185.10.1.4",
    location: "Unknown",
    paymentMode: "UPI",
    transactionCountLast10Min: 6,
    userDailyTotal: 240000,
    deviceAgeDays: 0,
    beneficiaryAgeDays: 0,
    simSwapRecent: true,
    payeeRiskTier: "MULE",
  },
];

const demoAccounts = [
  ["admin@bharatshield.gov.in", "Platform Admin", "Main Model Access"],
  ["analyst@bharatshield.gov.in", "Intelligence Analyst", "Main Model Access"],
  ["engineer@bharatshield.gov.in", "ML Engineer", "Main Model Access"],
  ["admin@hdfc.com", "HDFC Bank Admin", "Sub-Model Access"],
  ["analyst@icici.com", "ICICI Bank Analyst", "Sub-Model Access"],
  ["analyst@sbi.co.in", "SBI Bank Analyst", "Sub-Model Access"],
];

const fields = [
  ["userId", "User ID", "text"],
  ["beneficiaryId", "Beneficiary", "text"],
  ["deviceId", "Device", "text"],
  ["ipAddress", "IP address", "text"],
  ["location", "Location", "text"],
  ["paymentMode", "Mode", "text"],
  ["amount", "Amount", "number"],
  ["transactionCountLast10Min", "Velocity 10 min", "number"],
  ["userDailyTotal", "Daily total", "number"],
  ["deviceAgeDays", "Device age days", "number"],
  ["beneficiaryAgeDays", "Beneficiary age days", "number"],
  ["simSwapRecent", "SIM swap recent", "checkbox"],
  ["payeeRiskTier", "Payee risk tier", "text"],
];

const featureChips = [
  "Amount", "Velocity", "Daily exposure", "Device fingerprint", "Device age", "Beneficiary history",
  "Beneficiary age", "Geo", "IP reputation", "Graph risk", "Identity", "HumoBot",
];

const signalCatalog = [
  ["amount", "High value", (tx) => Number(tx.amount) >= 90000],
  ["velocity", "Velocity spike", (tx) => Number(tx.transactionCountLast10Min || 0) >= 5],
  ["daily", "Daily exposure", (tx) => Number(tx.userDailyTotal || 0) >= 150000],
  ["device", "New device", (tx) => !["D101", "D102", "D201", "D301", "D401"].includes(tx.deviceId)],
  ["deviceAge", "Fresh device", (tx) => Number(tx.deviceAgeDays || 999) <= 1],
  ["beneficiary", "New beneficiary", (tx) => !["B100", "B101", "B200", "B300", "B400"].includes(tx.beneficiaryId)],
  ["beneficiaryAge", "Fresh payee", (tx) => Number(tx.beneficiaryAgeDays || 999) <= 1],
  ["geo", "Geo mismatch", (tx) => tx.userId === "U003" && tx.location !== "Bengaluru"],
  ["ip", "IP reputation", (tx) => String(tx.ipAddress || "").startsWith("185.")],
  ["graph", "Graph risk", (tx) => ["MULE900", "B999", "SCAM777"].includes(tx.beneficiaryId)],
  ["identity", "SIM swap", (tx) => Boolean(tx.simSwapRecent)],
  ["payee", "Payee tier", (tx) => ["HIGH", "MULE", "SANCTIONED"].includes(String(tx.payeeRiskTier || "").toUpperCase())],
  ["central", "Central risk score", (tx) => ["MULE777", "MULE900", "SCAM777"].includes(tx.beneficiaryId)],
];

const pipelineStages = ["Ingest", "Bank Model", "Graph AI", "Decision"];

const delay = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

function LoginScreen({ onAuthenticated }) {
  const [introVisible, setIntroVisible] = useState(true);
  const [username, setUsername] = useState("admin@bharatshield.gov.in");
  const [password, setPassword] = useState("Bharat@123");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function submit(event) {
    event.preventDefault();
    setLoading(true);
    setError("");
    try {
      await login(username, password);
      onAuthenticated();
    } catch {
      setError("Invalid username or password");
    } finally {
      setLoading(false);
    }
  }

  if (introVisible) {
    return (
      <main className="figma-home">
        <nav className="home-nav">
          <div className="mini-logo">
            <ShieldCheck size={26} />
            <strong>BHARATSHIELD</strong>
            <span>GLOBAL SECURITY SOLUTIONS</span>
          </div>
          <div className="nav-links">
            <a href="#home">Home</a>
            <a href="#features">Features</a>
            <a href="#access">Access</a>
          </div>
          <button className="login-pill" type="button" onClick={() => setIntroVisible(false)}>
            <Lock size={18} /> Login
          </button>
        </nav>

        <section className="hero-section" id="home">
          <div className="hero-logo">
            <ShieldCheck size={70} />
            <strong>BHARATSHIELD</strong>
            <span>GLOBAL SECURITY SOLUTIONS</span>
          </div>
          <h1>Proactive Fraud Intelligence</h1>
          <p>
            India's first <span>federated AI-driven</span> fraud prevention platform.
            Collaborative detection across banks while preserving customer privacy.
          </p>
          <div className="hero-buttons">
            <button className="hero-primary" type="button" onClick={() => document.getElementById("features")?.scrollIntoView({ behavior: "smooth" })}>
              Get Started <ArrowRight size={22} />
            </button>
            <button className="hero-secondary" type="button" onClick={() => document.getElementById("features")?.scrollIntoView({ behavior: "smooth" })}>
              Learn More
            </button>
          </div>
        </section>

        <section className="stats-section">
          {[
            ["24+", "Banks Connected"],
            ["892K", "Users Protected"],
            ["1.2K", "Threats Blocked Daily"],
            ["99.8%", "Network Uptime"],
          ].map(([value, label]) => (
            <div className="stat-card" key={label}>
              <strong>{value}</strong>
              <span>{label}</span>
            </div>
          ))}
        </section>

        <section className="features-section" id="features">
          <div className="section-title">
            <h2>How BharatShield Works</h2>
            <p>Federated learning enables collaborative fraud detection without compromising privacy</p>
          </div>
          <div className="feature-card-grid">
            {[
              [Network, "Federated Intelligence", "Collaborative fraud detection across 24+ banks without sharing customer data"],
              [Radio, "Real-time Broadcast", "Instant sharing of anonymized fraud signatures across the network"],
              [Lock, "Privacy Preserving", "Customer PII stays local, only patterns are shared with encryption"],
              [Globe2, "Cross-Bank Detection", "Identify mule account chains spanning multiple institutions"],
            ].map(([Icon, title, copy]) => (
              <article className="work-card" key={title}>
                <div className="work-icon"><Icon size={32} /></div>
                <h3>{title}</h3>
                <p>{copy}</p>
              </article>
            ))}
          </div>
        </section>

        <section className="access-section" id="access">
          <div className="section-title">
            <h2>Choose Your Access Type</h2>
            <p>Role-based access ensures you see only what's relevant to your responsibilities</p>
          </div>
          <div className="access-grid">
            <article className="access-card bank-access">
              <div className="access-icon orange"><Building2 size={34} /></div>
              <h3>Banking Partners</h3>
              <p>Access your bank's local fraud detection sub-model</p>
              {["Real-time transaction monitoring", "Instant fraud blocking", "Identity intelligence analysis", "Explainable AI decisions"].map((item) => (
                <div className="access-line" key={item}><CheckCircle2 size={18} /> {item}</div>
              ))}
              <div className="access-level">
                <span>Access Level:</span>
                <strong>Sub-Model Only</strong>
              </div>
              <div className="access-level">
                <span>Login as:</span>
                <strong>Bank Admin/Analyst</strong>
              </div>
            </article>
            <article className="access-card admin-access">
              <div className="access-icon blue"><Globe2 size={36} /></div>
              <h3>BharatShield Administration</h3>
              <p>Platform administrators - Global intelligence coordination</p>
              {["Cross-bank pattern analysis", "Threat campaign monitoring", "Federated learning management", "Synthetic fraud generation"].map((item) => (
                <div className="access-line blue-line" key={item}><CheckCircle2 size={18} /> {item}</div>
              ))}
              <div className="access-level blue-level">
                <span>Access Level:</span>
                <strong>Main Model Only</strong>
              </div>
              <div className="access-level blue-level">
                <span>Login as:</span>
                <strong>Platform Admin/Analyst</strong>
              </div>
            </article>
          </div>
          <button className="access-cta" type="button" onClick={() => setIntroVisible(false)}>
            <Lock size={22} /> Access BharatShield
          </button>
        </section>

        <footer className="home-footer">
          <div className="mini-logo">
            <ShieldCheck size={26} />
            <strong>BHARATSHIELD</strong>
            <span>GLOBAL SECURITY SOLUTIONS</span>
          </div>
          <div className="protected-badge">
            <Users size={20} /> Protecting <strong>892,000+</strong> users across India
          </div>
          <p>© 2026 BharatShield. All rights reserved. | Privacy-preserving fraud detection powered by federated learning.</p>
        </footer>
      </main>
    );
  }

  return (
    <main className="auth-page">
      <form className="login-card figma-login-card" onSubmit={submit}>
        <div className="login-logo">
          <ShieldCheck size={46} />
          <strong>BHARATSHIELD</strong>
          <span>GLOBAL SECURITY SOLUTIONS</span>
        </div>
        <div className="login-heading">
          <h2>Welcome Back</h2>
          <p>Sign in to access BharatShield</p>
        </div>
        {error && <div className="error">{error}</div>}
        <label className="auth-field">
          <span>Email Address</span>
          <div className="input-shell">
            <Mail size={24} />
            <input
              value={username}
              placeholder="your.email@bank.com"
              onChange={(event) => setUsername(event.target.value)}
            />
          </div>
        </label>
        <label className="auth-field">
          <span>Password</span>
          <div className="input-shell">
            <Lock size={24} />
            <input type="password" value={password} onChange={(event) => setPassword(event.target.value)} />
          </div>
        </label>
        <button className="sign-in-button" disabled={loading}>
          {loading ? "Signing in" : "Sign In"} <ArrowRight size={22} />
        </button>
        <div className="demo-logins">
          <span>Demo Logins:</span>
          <strong>BharatShield (Main Model Access):</strong>
          {demoAccounts.filter((account) => account[2] === "Main Model Access").map(([email, role]) => (
            <button type="button" key={email} onClick={() => setUsername(email)}>
              <code>{email}</code> - {role}
            </button>
          ))}
          <hr />
          <strong className="bank-demo-title">Banks (Sub-Model Access Only):</strong>
          {demoAccounts.filter((account) => account[2] === "Sub-Model Access").map(([email, role]) => (
            <button type="button" key={email} onClick={() => setUsername(email)}>
              <code>{email}</code> - {role}
            </button>
          ))}
          <small>Password for all demo users: <b>Bharat@123</b></small>
        </div>
      </form>
    </main>
  );
}

function App() {
  const [authenticated, setAuthenticated] = useState(hasSession());
  const [profile, setProfile] = useState(readProfile());
  const [form, setForm] = useState(samples[0]);
  const [selectedSample, setSelectedSample] = useState(samples[0].name);
  const [summary, setSummary] = useState(null);
  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);
  const [botText, setBotText] = useState("Guaranteed profit investment scheme. Send OTP urgently to double your money.");
  const [botResult, setBotResult] = useState(null);
  const [error, setError] = useState("");
  const [liveFeed, setLiveFeed] = useState([]);
  const [demoSteps, setDemoSteps] = useState([]);
  const [autoRunning, setAutoRunning] = useState(false);
  const [selectedReason, setSelectedReason] = useState("");
  const [latency, setLatency] = useState(null);
  const [federatedResult, setFederatedResult] = useState(null);
  const [centralRegistry, setCentralRegistry] = useState(null);
  const [crossBankResult, setCrossBankResult] = useState(null);

  const cards = useMemo(() => [
    ["Total", summary?.totalTransactions ?? 0, Activity],
    ["Allowed", summary?.allowed ?? 0, CheckCircle2],
    ["Challenged", summary?.challenged ?? 0, TimerReset],
    ["Blocked", summary?.blocked ?? 0, OctagonAlert],
  ], [summary]);

  const activeSignals = useMemo(
    () => signalCatalog.map(([id, label, isActive]) => ({ id, label, active: isActive(form) })),
    [form],
  );

  const activeCount = activeSignals.filter((signal) => signal.active).length;
  const displayedRisk = result ? Math.round(result.riskScore * 100) : Math.min(activeCount * 9, 99);
  const decisionClass = result?.decision?.toLowerCase() || "pending";

  async function refresh() {
    try {
      setSummary(await fetchSummary());
      setCentralRegistry(await fetchCentralRegistry());
    } catch {
      setSummary({ totalTransactions: 0, allowed: 0, challenged: 0, blocked: 0, delayed: 0, recentTransactions: [] });
      setAuthenticated(false);
    }
  }

  function riskLabel(entity) {
    const parts = String(entity).split(":");
    if (parts.length >= 3) {
      return { type: parts[0].replaceAll("_", " "), token: parts[1], score: Math.round(Number(parts[2]) * 100) };
    }
    return { type: "risk score", token: entity, score: null };
  }

  useEffect(() => {
    if (authenticated) {
      refresh();
    }
  }, [authenticated]);

  if (!authenticated) {
    return <LoginScreen onAuthenticated={() => { setProfile(readProfile()); setAuthenticated(true); }} />;
  }

  function buildPayload(source) {
    const sessionBankId = profile?.bankId && profile.bankId !== "BHARATSHIELD" ? profile.bankId : source.bankId;
    return {
      ...source,
      bankId: source.bankId || sessionBankId || "BHARATSHIELD",
      amount: Number(source.amount),
      transactionCountLast10Min: Number(source.transactionCountLast10Min || 0),
      userDailyTotal: Number(source.userDailyTotal || 0),
      deviceAgeDays: Number(source.deviceAgeDays || 0),
      beneficiaryAgeDays: Number(source.beneficiaryAgeDays || 0),
      simSwapRecent: Boolean(source.simSwapRecent),
    };
  }

  async function scorePayload(source) {
    setLoading(true);
    setError("");
    const startedAt = performance.now();
    try {
      const response = await scoreTransaction(buildPayload(source));
      const elapsed = Math.round(performance.now() - startedAt);
      setLatency(elapsed);
      setResult(response);
      setError("");
      setSelectedReason(response.reasons?.[0] || "");
      setLiveFeed((items) => [
        {
          id: `${Date.now()}-${response.transactionId}`,
          decision: response.decision,
          risk: Math.round(response.riskScore * 100),
          userId: response.userId,
          amount: response.amount,
          latency: elapsed,
        },
        ...items,
      ].slice(0, 5));
      await refresh();
      return response;
    } catch (err) {
      setError(`Request failed: ${err.message || "Backend is not reachable"}`);
      if (err.message?.toLowerCase().includes("session")) {
        setAuthenticated(false);
      }
      return null;
    } finally {
      setLoading(false);
    }
  }

  async function submitTransaction(event) {
    event.preventDefault();
    await scorePayload(form);
  }

  async function runLiveDemo() {
    setAutoRunning(true);
    setResult(null);
    setLiveFeed([]);
    setDemoSteps(samples.map((sample) => ({ name: sample.name, status: "PENDING", decision: "WAITING", risk: 0 })));
    for (const sample of samples) {
      setSelectedSample(sample.name);
      setForm(sample);
      setDemoSteps((items) => items.map((item) => item.name === sample.name ? { ...item, status: "RUNNING", decision: "SCORING" } : item));
      const response = await scorePayload(sample);
      setDemoSteps((items) => items.map((item) => item.name === sample.name ? {
        ...item,
        status: response ? "DONE" : "FAILED",
        decision: response?.decision || "FAILED",
        risk: response ? Math.round(response.riskScore * 100) : 0,
      } : item));
      await delay(650);
    }
    setAutoRunning(false);
  }

  async function runBot() {
    setError("");
    try {
      setBotResult(await checkScam({ userId: form.userId, message: botText, beneficiaryId: form.beneficiaryId, url: "https://bonus-offer.xyz/pay" }));
    } catch {
      setError("Humo Bot service is not reachable yet.");
    }
  }

  async function publishFederatedAlert() {
    setError("");
    const crossBankTransaction = {
      name: "Cross-Bank Propagation",
      userId: "U002",
      amount: 2500,
      beneficiaryId: "MULE777",
      deviceId: "D201",
      ipAddress: "49.36.2.15",
      location: "Mumbai",
      paymentMode: "UPI",
      transactionCountLast10Min: 1,
      userDailyTotal: 2500,
      deviceAgeDays: 90,
      beneficiaryAgeDays: 30,
      simSwapRecent: false,
      payeeRiskTier: "STANDARD",
    };

    try {
      const response = await federatedUpdate({
        bankId: "BANK-A-UPI",
        modelVersion: "bank-local-xgb-v3",
        encryptedGradientSummary: { riskDelta: 0.018, muleClusterWeight: 0.041 },
        sampleCount: 1240,
        suspiciousBeneficiaries: ["MULE777"],
        suspiciousDevices: ["emu-bank-a-01"],
        suspiciousIpPrefixes: ["203.0.113."],
      });
      setFederatedResult(response);
      setSelectedSample("Cross-Bank Propagation");
      setForm(crossBankTransaction);
      await scorePayload(crossBankTransaction);
    } catch {
      setError("Federated update failed. Check backend and fraud-engine containers.");
    }
  }

  async function reportMuleFromBank(bankId = "HDFC") {
    setError("");
    try {
      const response = await federatedUpdate({
        bankId,
        modelVersion: `${bankId.toLowerCase()}-submodel-v1`,
        encryptedGradientSummary: { muleClusterWeight: 0.079, deviceRiskDelta: 0.021 },
        sampleCount: 860,
        suspiciousBeneficiaries: ["MULE777"],
        suspiciousDevices: ["emu-cross-bank-77"],
        suspiciousIpPrefixes: ["203.0.113."],
      });
      setFederatedResult(response);
      setCentralRegistry(await fetchCentralRegistry());
      setError("");
    } catch {
      setError("Central propagation failed. Check backend and fraud-engine containers.");
    }
  }

  function currentBankId() {
    const bankId = profile?.bankId;
    return bankId && bankId !== "BHARATSHIELD" ? bankId : "SBI";
  }

  async function testCrossBankBlock(bankId = "ICICI") {
    const tx = {
      name: `${bankId} Cross-Bank Block`,
      requestId: `${bankId.toLowerCase()}-${Date.now()}`,
      bankId,
      userId: bankId === "SBI" ? "U004" : "U002",
      amount: 2500,
      beneficiaryId: "MULE777",
      deviceId: bankId === "SBI" ? "D401" : "D201",
      ipAddress: "49.36.2.15",
      location: bankId === "SBI" ? "Patna" : "Mumbai",
      paymentMode: "UPI",
      channel: "UPI",
      transactionCountLast10Min: 1,
      userDailyTotal: 2500,
      deviceAgeDays: 90,
      beneficiaryAgeDays: 120,
      simSwapRecent: false,
      payeeRiskTier: "STANDARD",
    };
    setSelectedSample(tx.name);
    setForm(tx);
    setCrossBankResult(await scorePayload(tx));
  }

  return (
    <main>
      <header className="topbar">
        <div>
          <h1>BharatShield</h1>
          <p>Real-time fraud prevention console</p>
        </div>
        <div className="header-actions">
          <div className="profile-badge">
            <strong>{profile?.displayName || "Fraud Analyst"}</strong>
            <span>{profile?.bankId || "BHARATSHIELD"} · {profile?.accessScope || "MAIN_MODEL"}</span>
          </div>
          <div className="security-badge"><KeyRound size={16} /> JWT secured console</div>
          <button
            type="button"
            className="ghost logout"
            onClick={() => {
              clearToken();
              setAuthenticated(false);
            }}
          >
            <LogOut size={16} /> Logout
          </button>
        </div>
      </header>

      <section className="metrics">
        {cards.map(([label, value, Icon]) => (
          <div className="metric" key={label}>
            <Icon size={22} />
            <span>{label}</span>
            <strong>{value}</strong>
          </div>
        ))}
      </section>

      {profile?.bankId !== "BHARATSHIELD" && (
        <section className="panel privacy-notice">
          <strong>{profile?.bankId} private view</strong>
          <span>Your bank sees its own ALLOW/CHALLENGE records. Other banks share only anonymized central risk scores.</span>
        </section>
      )}

      {error && <div className="error">{error}</div>}

      <section className="control-strip panel">
        <div>
          <strong>{selectedSample}</strong>
          <span>{activeCount} active signals</span>
        </div>
        <div className="control-actions">
          <button type="button" className="ghost" onClick={() => { setResult(null); setLatency(null); setLiveFeed([]); }}>
            <RotateCcw size={16} /> Reset
          </button>
          <button type="button" className="primary compact" onClick={runLiveDemo} disabled={autoRunning || loading}>
            <Play size={16} /> {autoRunning ? "Running" : "Run Live Demo"}
          </button>
        </div>
      </section>

      {demoSteps.length > 0 && (
        <section className="panel demo-timeline">
          <h2>Run Live Demo Results</h2>
          <div className="demo-step-grid">
            {demoSteps.map((step) => (
              <div className={`demo-step ${step.decision.toLowerCase()}`} key={step.name}>
                <span>{step.name}</span>
                <strong>{step.decision}</strong>
                <small>{step.status}{step.risk ? ` · ${step.risk}% risk` : ""}</small>
              </div>
            ))}
          </div>
        </section>
      )}

      <section className="workspace">
        <form className="panel" onSubmit={submitTransaction}>
          <div className="panel-title">
            <ShieldCheck />
            <h2>Pre-Transaction Risk Check</h2>
          </div>
          <div className="samples">
            {samples.map((sample) => (
              <button
                type="button"
                key={sample.name}
                className={selectedSample === sample.name ? "sample-active" : ""}
                onClick={() => {
                  setForm(sample);
                  setSelectedSample(sample.name);
                }}
              >
                {sample.name}
              </button>
            ))}
          </div>
          <div className="feature-strip">
            {featureChips.map((feature) => <span key={feature}>{feature}</span>)}
          </div>
          <div className="grid">
            {fields.map(([field, label, type]) => (
              <label key={field} className={type === "checkbox" ? "check-field" : ""}>
                <span>{label}</span>
                {type === "checkbox" ? (
                  <input
                    type="checkbox"
                    checked={Boolean(form[field])}
                    onChange={(event) => setForm({ ...form, [field]: event.target.checked })}
                  />
                ) : (
                  <input
                    type={type}
                    value={form[field] ?? ""}
                    onChange={(event) => setForm({ ...form, [field]: event.target.value })}
                  />
                )}
              </label>
            ))}
          </div>
          <button className="primary" disabled={loading}>
            <Send size={18} />
            {loading ? "Scoring" : "Score Transaction"}
          </button>
        </form>

        <aside className="panel result">
          <div className="panel-title">
            <Gauge />
            <h2>Detection Result</h2>
          </div>
          <div className="risk-meter">
            <div className={`risk-meter-fill ${decisionClass}`} style={{ width: `${displayedRisk}%` }} />
          </div>
          <div className="pipeline">
            {pipelineStages.map((stage, index) => (
              <div className={`pipe-step ${loading || result ? "active" : ""}`} key={stage}>
                <span>{index + 1}</span>
                <small>{stage}</small>
              </div>
            ))}
          </div>
          {result ? (
            <>
              <div className={`score ${result.decision.toLowerCase()}`}>
                <span>{result.decision}</span>
                <strong>{Math.round(result.riskScore * 100)}%</strong>
              </div>
              <p className="risk">{result.riskLevel} risk{latency ? ` in ${latency} ms` : ""}</p>
              <ul>
                {result.reasons.map((reason) => (
                  <li key={reason}>
                    <button type="button" className={selectedReason === reason ? "reason active" : "reason"} onClick={() => setSelectedReason(reason)}>
                      {reason}
                    </button>
                  </li>
                ))}
              </ul>
              {selectedReason && <div className="reason-detail">{selectedReason}</div>}
            </>
          ) : (
            <p className="muted">Run Normal UPI, Genuine High Value, and Fraud Ring to show ALLOW, CHALLENGE, and BLOCK before execution.</p>
          )}
        </aside>
      </section>

      <section className="workspace signal-row">
        <div className="panel">
          <div className="panel-title">
            <Network />
            <h2>Signal Intelligence</h2>
          </div>
          <div className="signal-grid">
            {activeSignals.map((signal) => (
              <button type="button" className={signal.active ? "signal active" : "signal"} key={signal.id}>
                <span>{signal.label}</span>
                <strong>{signal.active ? "ON" : "OK"}</strong>
              </button>
            ))}
          </div>
        </div>
        <div className="panel">
          <h2>Live Decision Feed</h2>
          <div className="feed">
            {liveFeed.length ? liveFeed.map((item) => (
              <div className="feed-item" key={item.id}>
                <span className={`dot ${item.decision.toLowerCase()}`} />
                <strong>{item.decision}</strong>
                <span>{item.userId}</span>
                <span>Rs {item.amount}</span>
                <small>{item.latency} ms</small>
              </div>
            )) : <p className="muted">No live decisions yet.</p>}
          </div>
        </div>
      </section>

      <section className="panel fraud-graph-panel">
        <div className="panel-title">
          <Network />
          <h2>Fraud Graph</h2>
        </div>
        <div className="graph-stage">
          <div className="graph-node trusted user-node">
            <strong>{form.userId}</strong>
            <span>User</span>
          </div>
          <div className={activeSignals.find((signal) => signal.id === "device")?.active ? "graph-node alert device-node" : "graph-node trusted device-node"}>
            <strong>{form.deviceId}</strong>
            <span>Device</span>
          </div>
          <div className={activeSignals.find((signal) => signal.id === "ip")?.active ? "graph-node alert ip-node" : "graph-node trusted ip-node"}>
            <strong>{form.ipAddress || "IP"}</strong>
            <span>Network</span>
          </div>
          <div className={activeSignals.find((signal) => signal.id === "graph")?.active ? "graph-node block payee-node" : "graph-node trusted payee-node"}>
            <strong>{form.beneficiaryId}</strong>
            <span>Payee</span>
          </div>
          <div className={activeCount >= 5 ? "graph-node block cluster-node" : "graph-node watch cluster-node"}>
            <strong>{activeCount}</strong>
            <span>Signals</span>
          </div>
          <svg className="graph-lines" viewBox="0 0 1000 360" preserveAspectRatio="none" aria-hidden="true">
            <path d="M155 180 C275 70 395 70 515 170" />
            <path d="M155 180 C300 260 420 260 560 205" />
            <path d="M560 205 C680 120 770 115 870 180" />
            <path d="M515 170 C640 250 745 250 870 180" />
          </svg>
        </div>
      </section>

      <section className="workspace federation-row">
        <div className="panel">
          <div className="panel-title">
            <Network />
            <h2>Federated Fraud Network</h2>
          </div>
          <div className="bank-grid">
            <div><strong>Bank A</strong><span>Local model detects mule</span></div>
            <div><strong>Central AI</strong><span>Updates privacy-safe risk score</span></div>
            <div><strong>Bank B / UPI</strong><span>Blocks same mule before execution</span></div>
          </div>
          <button type="button" className="primary" onClick={publishFederatedAlert} disabled={loading}>
            <Send size={18} /> Report From Bank A
          </button>
        </div>
        <div className="panel">
          <h2>Central Propagation</h2>
          {federatedResult ? (
            <div className="federated-result">
              <strong>{federatedResult.status}</strong>
              <p>{federatedResult.message}</p>
              <div className="risk-score-grid">
                {(federatedResult.propagatedEntities || []).map((entity) => {
                  const risk = riskLabel(entity);
                  return (
                    <div className="risk-score-card" key={entity}>
                      <span>{risk.type}</span>
                      <strong>{risk.score ?? "--"}%</strong>
                      <small>{risk.token}</small>
                      <div className="risk-bar"><i style={{ width: `${risk.score ?? 0}%` }} /></div>
                    </div>
                  );
                })}
              </div>
            </div>
          ) : (
            <p className="muted">Click Bank A report to simulate distributed model update and privacy-safe risk score propagation.</p>
          )}
        </div>
      </section>

      <section className="workspace federation-row">
        <div className="panel">
          <div className="panel-title">
            <Network />
            <h2>Cross-Bank Mule Blocking</h2>
          </div>
          <p className="muted">
            Login as SBI/HDFC/ICICI, report a risky payee from one bank, then test the same payee from another bank. Central shares only anonymized risk scores, not raw account details.
          </p>
          <div className="b2b-actions">
            <button type="button" className="primary compact" onClick={() => reportMuleFromBank(currentBankId())}>
              Report MULE777 from {currentBankId()}
            </button>
            <button type="button" className="ghost" onClick={() => reportMuleFromBank("SBI")}>
              Report from SBI
            </button>
            <button type="button" className="ghost" onClick={() => reportMuleFromBank("HDFC")}>
              Report from HDFC
            </button>
            <button type="button" className="ghost" onClick={() => testCrossBankBlock("ICICI")}>
              Test ICICI Block
            </button>
            <button type="button" className="ghost" onClick={() => testCrossBankBlock("HDFC")}>
              Test HDFC Block
            </button>
            <button type="button" className="ghost" onClick={() => testCrossBankBlock("SBI")}>
              Test SBI Block
            </button>
          </div>
          {crossBankResult && (
            <div className={`cross-bank-result ${crossBankResult.decision.toLowerCase()}`}>
              <strong>{crossBankResult.bankId} · {crossBankResult.decision}</strong>
              <span>Blocked by central privacy-preserving risk score</span>
            </div>
          )}
        </div>
        <div className="panel">
          <h2>Central Risk Registry</h2>
          <div className="registry-list">
            <strong>Shared payee risk scores</strong>
            {(centralRegistry?.payeeRiskSignals || []).length ? (
              centralRegistry.payeeRiskSignals.map((signal) => (
                <div className="risk-score-card registry-card" key={signal.token}>
                  <span>payee risk score</span>
                  <strong>{Math.round(signal.riskScore * 100)}%</strong>
                  <small>{signal.token}</small>
                  <div className="risk-bar"><i style={{ width: `${Math.round(signal.riskScore * 100)}%` }} /></div>
                </div>
              ))
            ) : (
              <p className="muted">No shared risk scores yet.</p>
            )}
            <strong>Recent federated events</strong>
            {(centralRegistry?.recentEvents || []).slice(0, 3).map((event, index) => (
              <small key={`${event.bankId}-${index}`}>
                {event.bankId}: {(event.propagatedEntities || []).length} anonymized risk score updates shared
              </small>
            ))}
          </div>
        </div>
      </section>

      <section className="workspace lower">
        <div className="panel">
          <div className="panel-title">
            <Bot />
            <h2>Humo Bot Scam Check</h2>
          </div>
          <textarea value={botText} onChange={(event) => setBotText(event.target.value)} />
          <button className="primary" onClick={runBot} type="button">Check Message</button>
          {botResult && (
            <div className="bot-result">
              <strong>{botResult.decision} - {Math.round(botResult.scamScore * 100)}%</strong>
              {botResult.recommendedAction && <p className="risk">{botResult.recommendedAction}</p>}
              <ul>{botResult.warnings.map((warning) => <li key={warning}>{warning}</li>)}</ul>
            </div>
          )}
        </div>

        <div className="panel table-panel">
          <h2>Recent Decisions</h2>
          <table>
            <thead>
              <tr><th>ID</th><th>User</th><th>Amount</th><th>Decision</th><th>Risk</th></tr>
            </thead>
            <tbody>
              {(summary?.recentTransactions ?? []).map((tx) => (
                <tr key={tx.transactionId} onClick={() => setResult(tx)}>
                  <td>{tx.transactionId}</td>
                  <td>{tx.userId}</td>
                  <td>Rs {tx.amount}</td>
                  <td><span className={`pill ${tx.decision.toLowerCase()}`}>{tx.decision}</span></td>
                  <td>{Math.round(tx.riskScore * 100)}%</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
    </main>
  );
}

createRoot(document.getElementById("root")).render(<App />);
