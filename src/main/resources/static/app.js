const tokenKey = "phonepe_token";

function byId(id) {
  return document.getElementById(id);
}

function getToken() {
  return localStorage.getItem(tokenKey) || "";
}

function setToken(token) {
  const value = token || "";
  localStorage.setItem(tokenKey, value);
  const input = byId("tokenInput");
  if (input) {
    input.value = value;
  }
}

function authHeaders() {
  const token = getToken();
  if (!token) {
    return {};
  }
  return { Authorization: `Bearer ${token}` };
}

async function requestJson(url, options) {
  const response = await fetch(url, options);
  const raw = await response.text();
  let payload = raw;
  try {
    payload = raw ? JSON.parse(raw) : null;
  } catch (e) {
    payload = { parseError: true, raw };
  }
  return { ok: response.ok, status: response.status, payload };
}

function writeOutput(id, data) {
  const el = byId(id);
  if (!el) return;
  el.textContent = typeof data === "string" ? data : JSON.stringify(data, null, 2);
}

function readForm(form) {
  const data = new FormData(form);
  return Object.fromEntries(data.entries());
}

function toNumber(value) {
  if (value === "" || value === null || value === undefined) {
    return null;
  }
  const num = Number(value);
  return Number.isNaN(num) ? null : num;
}

function initToken() {
  setToken(getToken());
}

async function handleRegister(event) {
  event.preventDefault();
  const formData = readForm(event.target);
  const body = {
    name: formData.name,
    phoneNumber: formData.phoneNumber,
    upiId: formData.upiId,
    pin: formData.pin,
  };
  const result = await requestJson("/api/auth/register", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
  if (result.payload && result.payload.token) {
    setToken(result.payload.token);
  }
  writeOutput("registerOut", result);
}

async function handleLogin(event) {
  event.preventDefault();
  const formData = readForm(event.target);
  const body = {
    phoneNumber: formData.phoneNumber,
    pin: formData.pin,
  };
  const result = await requestJson("/api/auth/login", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
  if (result.payload && result.payload.token) {
    setToken(result.payload.token);
  }
  writeOutput("loginOut", result);
}

async function handleProfileLookup(event) {
  event.preventDefault();
  const formData = readForm(event.target);
  if (!formData.upiId) {
    writeOutput("profileOut", "Enter a UPI ID first.");
    return;
  }
  const result = await requestJson(`/api/user/profile/${encodeURIComponent(formData.upiId)}`, {
    method: "GET",
  });
  writeOutput("profileOut", result);
}

async function handleMe() {
  const result = await requestJson("/api/auth/me", {
    method: "GET",
    headers: { ...authHeaders() },
  });
  writeOutput("profileOut", result);
}

async function handleBalance() {
  const result = await requestJson("/api/user/balance", {
    method: "GET",
    headers: { ...authHeaders() },
  });
  writeOutput("profileOut", result);
}

async function handleAddMoney(event) {
  event.preventDefault();
  const formData = readForm(event.target);
  const body = {
    amount: toNumber(formData.amount),
    paymentMethod: formData.paymentMethod || "",
  };
  const result = await requestJson("/api/wallet/add-money", {
    method: "POST",
    headers: { "Content-Type": "application/json", ...authHeaders() },
    body: JSON.stringify(body),
  });
  writeOutput("addMoneyOut", result);
}

async function handleSendMoney(event) {
  event.preventDefault();
  const formData = readForm(event.target);
  const body = {
    senderUpi: formData.senderUpi || "",
    receiverUpi: formData.receiverUpi,
    amount: toNumber(formData.amount),
  };
  const result = await requestJson("/api/transaction/send", {
    method: "POST",
    headers: { "Content-Type": "application/json", ...authHeaders() },
    body: JSON.stringify(body),
  });
  writeOutput("sendMoneyOut", result);
}

async function handleHistory(event) {
  event.preventDefault();
  const formData = readForm(event.target);
  const params = new URLSearchParams();
  const limit = toNumber(formData.limit);
  const offset = toNumber(formData.offset);
  if (limit !== null) params.set("limit", String(limit));
  if (offset !== null) params.set("offset", String(offset));
  const query = params.toString();
  const url = query ? `/api/transaction/history?${query}` : "/api/transaction/history";
  const result = await requestJson(url, {
    method: "GET",
    headers: { ...authHeaders() },
  });
  writeOutput("historyOut", result);
}

function setQrView(data) {
  const img = byId("qrImage");
  const qrId = byId("qrId");
  const qrKey = byId("qrKey");
  const issuedAt = byId("qrIssuedAt");
  const payload = byId("qrPayload");
  if (!img || !qrId || !qrKey || !issuedAt || !payload) return;

  if (!data) {
    img.removeAttribute("src");
    img.style.display = "none";
    qrId.textContent = "-";
    qrKey.textContent = "-";
    issuedAt.textContent = "-";
    payload.textContent = "-";
    return;
  }

  img.src = "";
  img.src = data.dataUrl || "";
  img.style.display = data.dataUrl ? "block" : "none";
  qrId.textContent = data.qrId || "-";
  qrKey.textContent = data.key || data.qrId || "-";
  issuedAt.textContent = data.issuedAt || "-";
  payload.textContent = data.payload || "-";
}

async function handleGenerateQr(event) {
  event.preventDefault();
  const formData = readForm(event.target);
  const params = new URLSearchParams();
  const amount = toNumber(formData.amount);
  if (amount !== null) {
    params.set("amount", String(amount));
  }
  params.set("nonce", String(Date.now()));
  const query = params.toString();
  const url = query ? `/api/qr/generate?${query}` : "/api/qr/generate";
  const result = await requestJson(url, {
    method: "GET",
    headers: { ...authHeaders() },
    cache: "no-store",
  });
  if (result.ok && result.payload && result.payload.data) {
    setQrView(result.payload.data);
  } else {
    setQrView(null);
  }
  writeOutput("qrOut", result);
}

function clearOutputs() {
  document.querySelectorAll(".output").forEach((el) => {
    el.textContent = "";
  });
  setQrView(null);
}

async function pingApi() {
  const result = await requestJson("/api/auth/me", {
    method: "GET",
    headers: { ...authHeaders() },
  });
  writeOutput("debugOut", result);
}

function copyToken() {
  const token = getToken();
  if (!token) {
    writeOutput("debugOut", "No token to copy.");
    return;
  }
  if (navigator.clipboard && navigator.clipboard.writeText) {
    navigator.clipboard.writeText(token).then(() => {
      writeOutput("debugOut", "Token copied.");
    }).catch(() => {
      writeOutput("debugOut", token);
    });
  } else {
    writeOutput("debugOut", token);
  }
}

function clearToken() {
  setToken("");
  writeOutput("debugOut", "Token cleared.");
}

function wireUp() {
  initToken();
  byId("registerForm").addEventListener("submit", handleRegister);
  byId("loginForm").addEventListener("submit", handleLogin);
  byId("profileForm").addEventListener("submit", handleProfileLookup);
  byId("meBtn").addEventListener("click", handleMe);
  byId("balanceBtn").addEventListener("click", handleBalance);
  byId("addMoneyForm").addEventListener("submit", handleAddMoney);
  byId("sendMoneyForm").addEventListener("submit", handleSendMoney);
  byId("qrForm").addEventListener("submit", handleGenerateQr);
  byId("historyForm").addEventListener("submit", handleHistory);
  const clearBtn = byId("clearOutputs");
  if (clearBtn) {
    clearBtn.addEventListener("click", clearOutputs);
  }
  const pingBtn = byId("pingApi");
  if (pingBtn) {
    pingBtn.addEventListener("click", pingApi);
  }
  byId("copyToken").addEventListener("click", copyToken);
  byId("clearToken").addEventListener("click", clearToken);
  setQrView(null);
}

document.addEventListener("DOMContentLoaded", wireUp);
