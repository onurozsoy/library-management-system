import { useEffect, useState } from "react";
import api from "./api";

export default function Books({ refresh, onAction }) {
  const [books, setBooks] = useState([]);
  const [error, setError] = useState("");

  const load = async () => {
    const res = await api.get("/books");
    setBooks(res.data);
  };

const borrow = async (id) => {
  try {
    await api.post(`/borrows/${id}`);
    setError("");
    load();
     onAction();
  } catch (err) {
    setError(err.response?.data?.message || "Borrow failed");
  }
};

const reserve = async (id) => {
  try {
    await api.post(`/reservations/${id}`);
    setError("");
    load();
     onAction();
  } catch (err) {
    setError(err.response?.data?.message || "Reservation failed");
  }
};

useEffect(() => {
  load();
}, [refresh]);

  return (
    <div>
      <h2>Books</h2>

      {books.map((b) => (
        <div key={b.id}>
          <b>{b.title}</b> (Available: {b.availableCopies})
          <button onClick={() => borrow(b.id)}>Borrow</button>
          <button onClick={() => reserve(b.id)}>Reserve</button>

        </div>
      ))}
  {error && <p style={{ color: "red" }}>{error}</p>}
    </div>
  );
}