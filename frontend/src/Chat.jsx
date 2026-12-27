import { useState } from "react";

export default function Chat({ api, accounts, current }) {
  const [text, setText] = useState("");
  const [reply, setReply] = useState("");

  async function ask() {
    setReply("Thinking...");
    try {
      const { action, account } = await api("/chat", { message: text });
      const number = account
        ? accounts.find((n) => n.endsWith(account))
        : current;
      if (action === "UNKNOWN")
        return setReply("I can only show balances and history.");
      if (!number) return setReply("Open an account or mention its number.");

      if (action === "BALANCE") {
        const a = await api(`/accounts/${number}`);
        setReply(`Balance of ${number}: ₹${a.balance}`);
      } else {
        const list = await api(`/accounts/${number}/transactions`);
        setReply(
          list
            .slice(0, 5)
            .map((t) => `${t.type} ₹${t.amount}`)
            .join(", ") || "No transactions yet.",
        );
      }
    } catch (e) {
      setReply(e.message);
    }
  }

  return (
    <div>
      <h3>Assistant</h3>
      <input
        value={text}
        onChange={(e) => setText(e.target.value)}
        placeholder="What's my balance?"
      />
      <button onClick={ask}>Ask</button>
      <p>{reply}</p>
    </div>
  );
}
