import { useEffect, useState } from "react";
import api from "./api";

export default function Books() {
  const [books, setBooks] = useState([]);

  const load = async () => {
    const res = await api.get("/books");
    setBooks(res.data);
  };

  const borrow = async (id) => {
    await api.post(`/borrows/${id}`);
    load();
  };

  const reserve = async (id) => {
    await api.post(`/reservations/${id}`);
    load();
  };

  useEffect(() => {
    load();
  }, []);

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
    </div>
  );
}