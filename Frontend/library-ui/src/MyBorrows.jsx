import { useEffect, useState } from "react";
import api from "./api";

export default function MyBorrows({ refresh, onAction }) {
  const [borrows, setBorrows] = useState([]);
  const [error, setError] = useState("");

  const load = async () => {
    const res = await api.get("/borrows/me");
    setBorrows(res.data);
  };

  const returnBook = async (id) => {
    try {
      await api.put(`/borrows/${id}/return`);
      setError("");
      load();
      onAction();
    } catch (err) {
      setError(err.response?.data?.message || "Return failed");
    }
  };

useEffect(() => {
  load();
}, [refresh]);

  return (
    <div>
      <h2>My Borrows</h2>

      {error && <p style={{ color: "red" }}>{error}</p>}

      {borrows.map((b) => (
        <div key={b.borrowId}>
          <b>{b.bookTitle}</b>
          <button onClick={() => returnBook(b.borrowId)}>Return</button>
        </div>
      ))}
    </div>
  );
}