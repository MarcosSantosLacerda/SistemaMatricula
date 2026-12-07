import { useState } from "react";
import { api } from "./api.js";
import Login from "./pages/Login.jsx";
import Secretaria from "./pages/Secretaria.jsx";
import Aluno from "./pages/Aluno.jsx";
import Professor from "./pages/Professor.jsx";

const titulos = { SECRETARIA: "Secretaria", ALUNO: "Aluno", PROFESSOR: "Professor" };

export default function App() {
  const [user, setUser] = useState(() => JSON.parse(localStorage.getItem("user") ?? "null"));

  const entrar = (resp) => {
    localStorage.setItem("token", resp.token);
    localStorage.setItem("user", JSON.stringify(resp));
    setUser(resp);
  };
  const sair = async () => {
    await api("/api/auth/logout", { method: "POST" }).catch(() => {});
    localStorage.clear();
    setUser(null);
  };

  if (!user) return <Login onLogin={entrar} />;

  const Tela = { SECRETARIA: Secretaria, ALUNO: Aluno, PROFESSOR: Professor }[user.papel];
  return (
    <>
      <header className="topo">
        <h1>Matrículas</h1>
        <div>
          <span>{user.nome} · {titulos[user.papel]}</span>
          <button className="sec" onClick={sair}>Sair</button>
        </div>
      </header>
      <main><Tela user={user} /></main>
    </>
  );
}
