const API_BASE =
  window.location.origin.startsWith("http") && !window.location.origin.includes("63342")
    ? window.location.origin
    : "http://localhost:8081";

const state = {
  selectedUser: null,
  activeAccountId: 1,
  activeBalance: null,
  boxes: [],
};

function pushLog(text, isError = false) {
  const list = document.getElementById("feed-list");
  const row = document.createElement("div");
  row.className = isError ? "log-err" : "log-ok";
  const time = new Date().toLocaleTimeString("ru-RU");
  row.textContent = `[${time}] ${text}`;
  list.prepend(row);
}

function updateContextHeader() {
  const userEl = document.getElementById("ctx-user");
  const accEl = document.getElementById("ctx-account");
  const balEl = document.getElementById("ctx-balance");

  if (state.selectedUser) {
    const id = state.selectedUser.id ?? state.selectedUser.userId ?? "—";
    const fullName = `${state.selectedUser.firstName || ""} ${state.selectedUser.lastName || ""}`.trim();
    userEl.textContent = `${fullName || "Клиент"} #${id}`;
  } else {
    userEl.textContent = "Не выбран";
  }

  accEl.textContent = state.activeAccountId ? `Счёт #${state.activeAccountId}` : "Не выбран";
  balEl.textContent =
    state.activeBalance !== null && state.activeBalance !== undefined
      ? `${state.activeBalance} ₽`
      : "—";
}

async function callApi(method, path, body) {
  const opts = {
    method,
    headers: { "Content-Type": "application/json" },
  };
  if (body !== undefined) {
    opts.body = JSON.stringify(body);
  }

  try {
    const res = await fetch(`${API_BASE}${path}`, opts);
    const raw = await res.text();
    let parsed = raw;
    try {
      parsed = raw ? JSON.parse(raw) : null;
    } catch (_) {}

    if (!res.ok) {
      const msg =
        typeof parsed === "string"
          ? parsed
          : parsed?.message || parsed?.error || `HTTP ${res.status}`;
      pushLog(`${method} ${path} -> [${res.status}] ${msg}`, true);
      return { ok: false, status: res.status, data: parsed };
    }

    return { ok: true, status: res.status, data: parsed };
  } catch (err) {
    pushLog(`Связь с ${API_BASE} прервана: ${err.message}`, true);
    return { ok: false, status: 0, data: null };
  }
}

function syncAccountInputs(accountId) {
  state.activeAccountId = accountId;
  document.getElementById("acc-active-id").value = accountId;
  document.getElementById("card-acc-id").value = accountId;
  document.getElementById("mb-acc-id").value = accountId;
  document.getElementById("mb-op-acc").value = accountId;
  document.getElementById("tr-from").value = accountId;
  updateContextHeader();
}

async function refreshBalance(accountId = state.activeAccountId) {
  if (!accountId) return;
  const res = await callApi("GET", `/api/accounts/${accountId}/balance`);
  if (res.ok) {
    state.activeAccountId = accountId;
    state.activeBalance = res.data;
    updateContextHeader();
    pushLog(`Баланс счёта #${accountId}: ${res.data} ₽`);
  } else {
    state.activeBalance = null;
    updateContextHeader();
  }
}

function renderUsers(users) {
  const container = document.getElementById("users-container");
  if (!Array.isArray(users) || users.length === 0) {
    container.innerHTML = `<div class="user-meta-sub">Клиентов пока нет.</div>`;
    return;
  }

  container.innerHTML = users
    .map((u) => {
      const id = u.id ?? u.userId;
      const isSelected = state.selectedUser && (state.selectedUser.id ?? state.selectedUser.userId) === id;
      return `
        <div class="user-row ${isSelected ? "selected" : ""}" data-user-id="${id}">
          <div>
            <div><strong>${u.firstName || ""} ${u.lastName || ""}</strong></div>
            <div class="user-meta-sub">${u.email || ""}</div>
          </div>
          <span class="badge-id">ID ${id}</span>
        </div>
      `;
    })
    .join("");

  container.querySelectorAll(".user-row").forEach((row) => {
    row.addEventListener("click", () => {
      const uid = Number(row.dataset.userId);
      const found = users.find((item) => (item.id ?? item.userId) === uid);
      if (found) {
        state.selectedUser = found;
        document.getElementById("acc-user-id").value = uid;
        updateContextHeader();
        renderUsers(users);
        pushLog(`Выбран клиент #${uid}: ${found.firstName || ""} ${found.lastName || ""}`);
      }
    });
  });
}

async function loadUsers() {
  const res = await callApi("GET", "/api/users");
  if (res.ok && Array.isArray(res.data)) {
    if (!state.selectedUser && res.data.length > 0) {
      state.selectedUser = res.data[0];
      const firstId = res.data[0].id ?? res.data[0].userId;
      if (firstId) document.getElementById("acc-user-id").value = firstId;
      updateContextHeader();
    }
    renderUsers(res.data);
  }
}

function formatCardNumber(num) {
  return String(num || "").replace(/(\d{4})(?=\d)/g, "$1 ");
}

async function loadCards() {
  const res = await callApi("GET", "/api/cards");
  const grid = document.getElementById("cards-grid");
  const countEl = document.getElementById("cards-count");

  if (!res.ok || !Array.isArray(res.data)) return;

  countEl.textContent = `${res.data.length} карт`;
  if (res.data.length === 0) {
    grid.innerHTML = `<div class="user-meta-sub">Карты не найдены.</div>`;
    return;
  }

  grid.innerHTML = res.data
    .map(
      (card) => `
      <div class="ark-card">
        <div class="ark-card-top">
          <span>VANCE // LUHN</span>
          <span>${card.status || "ACTIVE"}</span>
        </div>
        <div class="ark-card-num">${formatCardNumber(card.cardNumber)}</div>
        <div class="ark-card-foot">
          <div>EXP<strong>${card.expiryDate || "—"}</strong></div>
          <div>CVV<strong>${card.cvv || "***"}</strong></div>
          <div>ID<strong>#${card.id ?? "—"}</strong></div>
        </div>
      </div>
    `
    )
    .join("");
}

function renderBoxesPreview() {
  const wrap = document.getElementById("boxes-visual");
  if (!state.boxes.length) {
    wrap.innerHTML = `<div class="user-meta-sub">Созданные копилки появятся здесь.</div>`;
    return;
  }

  wrap.innerHTML = state.boxes
    .map((b) => {
      const goal = Number(b.goal) || 1;
      const current = Number(b.currentAmount) || 0;
      const pct = Math.min(100, Math.round((current / goal) * 100));
      return `
        <div class="box-item">
          <div style="display:flex; justify-content:space-between;">
            <strong>${b.name}</strong>
            <span>${current} / ${goal} ₽ (${pct}%)</span>
          </div>
          <div class="user-meta-sub">${b.description || ""}</div>
          <div class="progress-bar">
            <div class="progress-fill" style="width:${pct}%;"></div>
          </div>
        </div>
      `;
    })
    .join("");
}

// Clock
const clockEl = document.getElementById("nc-clock");
function updateClock() {
  const now = new Date();
  const h = String(now.getHours()).padStart(2, "0");
  const m = String(now.getMinutes()).padStart(2, "0");
  const s = String(now.getSeconds()).padStart(2, "0");
  clockEl.textContent = `${h}:${m}:${s} NC`;
}
updateClock();
setInterval(updateClock, 1000);

// Tabs
document.querySelectorAll(".tab-btn").forEach((btn) => {
  btn.addEventListener("click", () => {
    document.querySelectorAll(".tab-btn").forEach((b) => b.classList.remove("active"));
    document.querySelectorAll(".section-panel").forEach((p) => p.classList.remove("active"));
    btn.classList.add("active");
    document.getElementById(btn.dataset.panel).classList.add("active");

    if (btn.dataset.panel === "panel-users") loadUsers();
    if (btn.dataset.panel === "panel-cards") loadCards();
    if (btn.dataset.panel === "panel-accounts") refreshBalance();
  });
});

// Users
document.getElementById("btn-user-create").addEventListener("click", async () => {
  const payload = {
    firstName: document.getElementById("u-first").value.trim(),
    lastName: document.getElementById("u-last").value.trim(),
    email: document.getElementById("u-email").value.trim(),
    password: document.getElementById("u-pass").value,
  };
  const res = await callApi("POST", "/api/users/create", payload);
  if (res.ok) {
    pushLog(`Клиент ${payload.firstName} ${payload.lastName} создан`);
    loadUsers();
  }
});

document.getElementById("btn-user-refresh").addEventListener("click", loadUsers);

// Accounts
document.getElementById("btn-acc-create").addEventListener("click", async () => {
  const userId = Number(document.getElementById("acc-user-id").value);
  const res = await callApi("POST", "/api/accounts", { userId });
  if (res.ok) {
    pushLog(`Открыт счёт для клиента #${userId}`);
    refreshBalance(state.activeAccountId);
  }
});

document.getElementById("btn-acc-select").addEventListener("click", async () => {
  const accId = Number(document.getElementById("acc-active-id").value);
  syncAccountInputs(accId);
  await refreshBalance(accId);
});

document.getElementById("btn-deposit").addEventListener("click", async () => {
  const amount = Number(document.getElementById("op-amount").value);
  const res = await callApi("POST", `/api/accounts/${state.activeAccountId}/deposit`, { amount });
  if (res.ok) {
    pushLog(`+${amount} ₽ на счёт #${state.activeAccountId}`);
    refreshBalance(state.activeAccountId);
  }
});

document.getElementById("btn-withdraw").addEventListener("click", async () => {
  const amount = Number(document.getElementById("op-amount").value);
  const res = await callApi("POST", `/api/accounts/${state.activeAccountId}/withdraw`, { amount });
  if (res.ok) {
    pushLog(`-${amount} ₽ со счёта #${state.activeAccountId}`);
    refreshBalance(state.activeAccountId);
  }
});

document.getElementById("btn-transfer").addEventListener("click", async () => {
  const fromId = Number(document.getElementById("tr-from").value);
  const toId = Number(document.getElementById("tr-to").value);
  const amount = Number(document.getElementById("tr-amount").value);
  const res = await callApi("POST", "/api/accounts/transfer", { fromId, toId, amount });
  if (res.ok) {
    pushLog(`Перевод ${amount} ₽: счёт #${fromId} -> #${toId}`);
    refreshBalance(state.activeAccountId);
  }
});

// Cards
document.getElementById("btn-card-issue").addEventListener("click", async () => {
  const accountId = Number(document.getElementById("card-acc-id").value);
  syncAccountInputs(accountId);
  const res = await callApi("POST", "/api/cards", accountId);
  if (res.ok) {
    pushLog(`Выпущена карта для счёта #${accountId}`);
    loadCards();
  }
});

document.getElementById("btn-card-refresh").addEventListener("click", loadCards);

// MoneyBoxes
document.getElementById("btn-mb-create").addEventListener("click", async () => {
  const accountId = Number(document.getElementById("mb-acc-id").value);
  const name = document.getElementById("mb-name").value.trim();
  const description = document.getElementById("mb-desc").value.trim();
  const goal = Number(document.getElementById("mb-goal").value);

  const res = await callApi("POST", `/api/accounts/${accountId}/moneyboxes`, {
    name,
    description,
    goal,
  });
  if (res.ok) {
    const nextId = state.boxes.length + 1;
    state.boxes.push({ id: nextId, name, description, goal, currentAmount: 0 });
    document.getElementById("mb-op-acc").value = accountId;
    document.getElementById("mb-op-id").value = nextId;
    renderBoxesPreview();
    pushLog(`Создана копилка «${name}» (цель ${goal} ₽)`);
  }
});

document.getElementById("btn-mb-deposit").addEventListener("click", async () => {
  const accountId = Number(document.getElementById("mb-op-acc").value);
  const boxId = Number(document.getElementById("mb-op-id").value);
  const amount = Number(document.getElementById("mb-op-amount").value);

  const res = await callApi("POST", `/api/accounts/${accountId}/moneyboxes/${boxId}/deposit`, {
    amount,
  });
  if (res.ok) {
    const target = state.boxes.find((b) => b.id === boxId);
    if (target) target.currentAmount = Number(target.currentAmount || 0) + amount;
    renderBoxesPreview();
    refreshBalance(accountId);
    pushLog(`Копилка #${boxId} пополнена на ${amount} ₽`);
  }
});

document.getElementById("btn-mb-return").addEventListener("click", async () => {
  const accountId = Number(document.getElementById("mb-op-acc").value);
  const boxId = Number(document.getElementById("mb-op-id").value);

  const res = await callApi("POST", `/api/accounts/${accountId}/moneyboxes/${boxId}/return`);
  if (res.ok) {
    const target = state.boxes.find((b) => b.id === boxId);
    if (target) target.currentAmount = 0;
    renderBoxesPreview();
    refreshBalance(accountId);
    pushLog(`Средства из копилки #${boxId} возвращены на счёт #${accountId}`);
  }
});

// Vault decryption
const requestBtn = document.getElementById("request-access-btn");
const codeInput = document.getElementById("access-code");
const statusEl = document.getElementById("decrypt-status");
const dossierEl = document.getElementById("classified-dossier");
const glyphs = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789/#*+=-";
let decryptTimer = null;

function runDecryption(label) {
  clearInterval(decryptTimer);
  dossierEl.classList.remove("open");
  let step = 0;
  decryptTimer = setInterval(() => {
    step += 1;
    let scrambled = "";
    for (let i = 0; i < 24; i++) {
      scrambled += glyphs[Math.floor(Math.random() * glyphs.length)];
    }
    statusEl.textContent = `ДЕШИФРОВКА: ${scrambled}`;
    if (step >= 14) {
      clearInterval(decryptTimer);
      statusEl.textContent = `ДОСТУП ОТКРЫТ [${label}]`;
      dossierEl.classList.add("open");
    }
  }, 45);
}

requestBtn.addEventListener("click", () => {
  const code = codeInput.value.trim().toUpperCase() || "ARK-04";
  runDecryption(code);
});

codeInput.addEventListener("keydown", (e) => {
  if (e.key === "Enter") requestBtn.click();
});

document.getElementById("btn-clear-feed").addEventListener("click", () => {
  document.getElementById("feed-list").innerHTML = "";
});

// Init
updateContextHeader();
loadUsers();
refreshBalance(state.activeAccountId);
renderBoxesPreview();