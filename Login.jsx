import { useState } from "react";
import { api } from "../api.js";
import { Campo, Mensagem, useMensagem } from "../ui.jsx";

export default function Login({ onLogin }) {
  const [login, setLogin] = useState("");
  const [senha, setSenha] = useState("");
  const [msg, , erro] = useMensagem();

  const enviar = async (e) => {
    e.preventDefault();
    try {
      onLogin(await api("/api/auth/login", { method: "POST", body: { login, senha } }));
    } catch (err) {
      erro(err);
    }
  };

  return (
    <div className="login">
      <form onSubmit={enviar} className="painel">
        <h1>Sistema de Matrículas</h1>
        <p className="sub">Entre com seu usuário e senha para continuar.</p>
        <Campo label="Usuário"><input value={login} onChange={(e) => setLogin(e.target.value)} autoFocus required /></Campo>
        <Campo label="Senha"><input type="password" value={senha} onChange={(e) => setSenha(e.target.value)} required /></Campo>
        <Mensagem msg={msg} />
        <button type="submit">Entrar</button>
        <p className="dica">Demonstração: <code>secretaria</code>, <code>professor</code> ou <code>aluno</code> · senha <code>123456</code></p>
      </form>
    </div>
  );
}
