import { useRef, useState } from "react";
import Chat from "./Chat";

export default function App() {
  const [token, setToken] = useState("");
  const [form, setForm] = useState({});
  const [accounts, setAccounts] = useState([]);
  const [account, setAccount] = useState(null);
  const [history, setHistory] = useState([]);
  const [message, setMessage] = useState("");
  const transferKey = useRef(null);

  async function api(path, body, headers = {}, auth = token) {
    const res = await fetch("/api" + path, {
      method: body ? "POST" : "GET",
      headers: {
        "Content-Type": "application/json",
        ...(auth && { Authorization: `Bearer ${auth}` }),
        ...headers,
      },
      body: body && JSON.stringify(body),
    });
    if (!res.ok) {
      const err = await res.json().catch(() => ({}));
      throw new Error(err.message || `Request failed (${res.status})`);
    }
    return res.json();
  }

  const run = (fn) => async () => {
    setMessage("");
    try {
      await fn();
    } catch (e) {
      setMessage(e.message);
    }
  };

  const set = (name, value) => {
    setForm({ ...form, [name]: value });
    if (name === "to" || name === "amount") transferKey.current = null;
  };

  const input = (name, placeholder, type = "text") => (
    <input
      type={type}
      placeholder={placeholder}
      value={form[name] || ""}
      onChange={(e) => set(name, e.target.value)}
    />
  );

  async function refresh(number) {
    setAccount(await api(`/accounts/${number}`));
    setHistory(await api(`/accounts/${number}/transactions`));
  }

  async function open(number) {
    transferKey.current = null;
    setForm({ ...form, to: "" });
    await refresh(number);
  }

  const credentials = () => ({
    username: form.username,
    password: form.password,
  });

  const login = run(async () => {
    const { token: t } = await api("/auth/login", credentials());
    setToken(t);
    setAccounts(await api("/accounts", null, {}, t));
  });

  const register = run(async () => {
    await api("/auth/register", credentials());
    setMessage("Registered. Now log in.");
  });

  const create = run(async () => {
    const a = await api("/accounts", { holderName: form.holder });
    setAccounts([...accounts, a.accountNumber]);
    await open(a.accountNumber);
  });

  const move = (action) =>
    run(async () => {
      await api(`/accounts/${account.accountNumber}/${action}`, {
        amount: form.amount,
      });
      await refresh(account.accountNumber);
    });

  const transfer = run(async () => {
    if (!form.to) throw new Error("Select a receiver account");
    transferKey.current ||= crypto.randomUUID();
    const result = await api(
      "/transfers",
      {
        fromAccount: account.accountNumber,
        toAccount: form.to,
        amount: form.amount,
      },
      { "Idempotency-Key": transferKey.current },
    );
    await refresh(account.accountNumber);
    setMessage(result.message);
  });

  if (!token)
    return (
      <main>
        <h1>Core Banking</h1>
        {input("username", "Username")}
        {input("password", "Password (8+ characters)", "password")}
        <button onClick={login}>Log in</button>
        <button onClick={register}>Register</button>
        <p>{message}</p>
      </main>
    );

  return (
    <main>
      <h1>My accounts</h1>
      <button onClick={() => window.location.reload()}>Log out</button>
      <ul>
        {accounts.map((n) => (
          <li key={n}>
            <button onClick={run(() => open(n))}>{n}</button>
          </li>
        ))}
      </ul>
      {input("holder", "Holder name")}
      <button onClick={create}>New account</button>

      {account && (
        <>
          <h2>
            {account.holderName} ({account.accountNumber}): ₹{account.balance}
          </h2>
          {input("amount", "Amount", "number")}
          <button onClick={move("deposit")}>Deposit</button>
          <button onClick={move("withdraw")}>Withdraw</button>
          <select
            value={form.to || ""}
            onChange={(e) => set("to", e.target.value)}
          >
            <option value="">Send to...</option>
            {accounts
              .filter((n) => n !== account.accountNumber)
              .map((n) => (
                <option key={n} value={n}>
                  {n}
                </option>
              ))}
          </select>
          <button onClick={transfer}>Transfer</button>
          <h3>History</h3>
          <ul>
            {history.map((t, i) => (
              <li key={i}>
                {t.type} ₹{t.amount}, balance ₹{t.balanceAfter}
              </li>
            ))}
          </ul>
        </>
      )}
      <p>{message}</p>
      <Chat api={api} accounts={accounts} current={account?.accountNumber} />
    </main>
  );
}
