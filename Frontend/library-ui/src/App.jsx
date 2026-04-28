import { useState } from "react";
import Login from "./Login";
import Books from "./Books";
import MyBorrows from "./MyBorrows";

function App() {
  const [logged, setLogged] = useState(false);
   const [refresh, setRefresh] = useState(false);

     const triggerRefresh = () => {
       setRefresh(!refresh);
     };

  if (!logged) {
    return <Login onLogin={() => setLogged(true)} />;
  }

  return (
    <div>
    <Books refresh={refresh} onAction={triggerRefresh} />
    <MyBorrows onAction={triggerRefresh} refresh={refresh} />
    </div>
  );
}

export default App;