import { useState } from "react";
import { api } from "../api.js";
import { Campo, Mensagem, Ocupacao, Selo, Vazio, useLoad, useMensagem } from "../ui.jsx";

const abas = ["Semestres", "Cursos", "Disciplinas", "Professores", "Alunos"];

export default function Secretaria() {
  const [aba, setAba] = useState("Semestres");
  return (
    <>
      <nav className="abas" aria-label="Seções">
        {abas.map((a) => <button key={a} className={a === aba ? "ativa" : ""} onClick={() => setAba(a)}>{a}</button>)}
      </nav>
      {aba === "Semestres" && <Semestres />}
      {aba === "Cursos" && <Cursos />}
      {aba === "Disciplinas" && <Disciplinas />}
      {aba === "Professores" && <Usuarios tipo="professores" />}
      {aba === "Alunos" && <Usuarios tipo="alunos" />}
    </>
  );
}

function useForm(inicial) {
  const [f, setF] = useState(inicial);
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });
  return [f, set, () => setF(inicial)];
}

const data = (iso) => new Date(iso + "T00:00").toLocaleDateString("pt-BR");

function Semestres() {
  const [lista, rec] = useLoad("/api/semestres");
  const [f, set, limpar] = useForm({ rotulo: "", inicioMatricula: "", fimMatricula: "" });
  const [msg, ok, erro] = useMensagem();

  const criar = async (e) => {
    e.preventDefault();
    try { await api("/api/semestres", { method: "POST", body: f }); ok("Semestre criado."); limpar(); rec(); } catch (x) { erro(x); }
  };
  const encerrar = async (s) => {
    if (!window.confirm(`Encerrar as matrículas de ${s.rotulo}? Disciplinas com menos de 3 inscritos serão canceladas.`)) return;
    try { await api(`/api/semestres/${s.id}/encerrar-matriculas`, { method: "POST" }); ok("Período encerrado. Disciplinas avaliadas."); rec(); } catch (x) { erro(x); }
  };

  return (
    <div className="duas">
      <form className="painel" onSubmit={criar}>
        <h3>Novo semestre</h3>
        <Campo label="Rótulo (ex.: 2027/1)"><input value={f.rotulo} onChange={set("rotulo")} required /></Campo>
        <Campo label="Início das matrículas"><input type="date" value={f.inicioMatricula} onChange={set("inicioMatricula")} required /></Campo>
        <Campo label="Fim das matrículas"><input type="date" value={f.fimMatricula} onChange={set("fimMatricula")} required /></Campo>
        <Mensagem msg={msg} />
        <button>Criar semestre</button>
      </form>
      <section className="painel">
        <h3>Semestres</h3>
        {lista.length === 0 ? <Vazio>Nenhum semestre cadastrado. Crie o primeiro ao lado.</Vazio> : (
          <ul className="lista">
            {lista.map((s) => (
              <li key={s.id}>
                <div><strong>{s.rotulo}</strong><br /><small>{data(s.inicioMatricula)} a {data(s.fimMatricula)}</small></div>
                <div className="acoes">
                  <span className={`selo ${s.periodoAberto ? "ABERTA" : "CANCELADA"}`}>{s.periodoAberto ? "Matrículas abertas" : "Matrículas fechadas"}</span>
                  {!s.matriculasEncerradas && <button className="perigo" onClick={() => encerrar(s)}>Encerrar matrículas</button>}
                </div>
              </li>
            ))}
          </ul>
        )}
      </section>
    </div>
  );
}

function Cursos() {
  const [lista, rec] = useLoad("/api/cursos");
  const [f, set, limpar] = useForm({ nome: "", creditos: 240 });
  const [msg, ok, erro] = useMensagem();

  const criar = async (e) => {
    e.preventDefault();
    try { await api("/api/cursos", { method: "POST", body: { ...f, creditos: Number(f.creditos) } }); ok("Curso criado."); limpar(); rec(); } catch (x) { erro(x); }
  };
  const remover = async (c) => { try { await api(`/api/cursos/${c.id}`, { method: "DELETE" }); rec(); } catch (x) { erro(x); } };

  return (
    <div className="duas">
      <form className="painel" onSubmit={criar}>
        <h3>Novo curso</h3>
        <Campo label="Nome"><input value={f.nome} onChange={set("nome")} required /></Campo>
        <Campo label="Total de créditos"><input type="number" min="1" value={f.creditos} onChange={set("creditos")} required /></Campo>
        <Mensagem msg={msg} />
        <button>Criar curso</button>
      </form>
      <section className="painel">
        <h3>Cursos</h3>
        {lista.length === 0 ? <Vazio>Nenhum curso cadastrado.</Vazio> : (
          <ul className="lista">{lista.map((c) => (
            <li key={c.id}><div><strong>{c.nome}</strong><br /><small>{c.creditos} créditos</small></div>
              <button className="perigo" onClick={() => remover(c)}>Excluir</button></li>
          ))}</ul>
        )}
      </section>
    </div>
  );
}

function Disciplinas() {
  const [semestres] = useLoad("/api/semestres");
  const [cursos] = useLoad("/api/cursos");
  const [professores] = useLoad("/api/professores");
  const [semestreId, setSemestreId] = useState("");
  const filtro = semestreId || semestres[semestres.length - 1]?.id || "";
  const [lista, rec] = useLoad(filtro ? `/api/disciplinas?semestreId=${filtro}` : null);
  const [f, set, limpar] = useForm({ codigo: "", nome: "", creditos: 4, cursoId: "", professorId: "" });
  const [msg, ok, erro] = useMensagem();

  const criar = async (e) => {
    e.preventDefault();
    try {
      await api("/api/disciplinas", { method: "POST", body: { ...f, creditos: Number(f.creditos), semestreId: filtro } });
      ok("Disciplina adicionada ao currículo."); limpar(); rec();
    } catch (x) { erro(x); }
  };
  const remover = async (d) => { try { await api(`/api/disciplinas/${d.id}`, { method: "DELETE" }); rec(); } catch (x) { erro(x); } };

  return (
    <div className="duas">
      <form className="painel" onSubmit={criar}>
        <h3>Nova disciplina</h3>
        <Campo label="Semestre">
          <select value={filtro} onChange={(e) => setSemestreId(e.target.value)} required>
            {semestres.map((s) => <option key={s.id} value={s.id}>{s.rotulo}</option>)}
          </select>
        </Campo>
        <Campo label="Código"><input value={f.codigo} onChange={set("codigo")} required /></Campo>
        <Campo label="Nome"><input value={f.nome} onChange={set("nome")} required /></Campo>
        <Campo label="Créditos"><input type="number" min="1" value={f.creditos} onChange={set("creditos")} required /></Campo>
        <Campo label="Curso">
          <select value={f.cursoId} onChange={set("cursoId")} required>
            <option value="">Selecione</option>{cursos.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
          </select>
        </Campo>
        <Campo label="Professor">
          <select value={f.professorId} onChange={set("professorId")}>
            <option value="">Sem professor</option>{professores.map((p) => <option key={p.id} value={p.id}>{p.nome}</option>)}
          </select>
        </Campo>
        <Mensagem msg={msg} />
        <button disabled={!filtro}>Adicionar ao currículo</button>
      </form>
      <section className="painel">
        <h3>Currículo do semestre</h3>
        {lista.length === 0 ? <Vazio>Nenhuma disciplina neste semestre.</Vazio> : (
          <table>
            <thead><tr><th>Disciplina</th><th>Professor</th><th>Ocupação</th><th>Situação</th><th></th></tr></thead>
            <tbody>{lista.map((d) => (
              <tr key={d.id}>
                <td><strong>{d.codigo}</strong> {d.nome}</td><td>{d.professorNome ?? "—"}</td>
                <td><Ocupacao inscritos={d.inscritos} minimo={d.minimo} maximo={d.maximo} /></td>
                <td><Selo status={d.status} /></td>
                <td><button className="perigo" onClick={() => remover(d)}>Excluir</button></td>
              </tr>
            ))}</tbody>
          </table>
        )}
      </section>
    </div>
  );
}

function Usuarios({ tipo }) {
  const aluno = tipo === "alunos";
  const [lista, rec] = useLoad(`/api/${tipo}`);
  const [cursos] = useLoad("/api/cursos");
  const [f, set, limpar] = useForm({ nome: "", login: "", senha: "", matricula: "", cursoId: "", departamento: "" });
  const [msg, ok, erro] = useMensagem();

  const criar = async (e) => {
    e.preventDefault();
    try { await api(`/api/${tipo}`, { method: "POST", body: f }); ok("Cadastro realizado."); limpar(); rec(); } catch (x) { erro(x); }
  };
  const remover = async (u) => { try { await api(`/api/${tipo}/${u.id}`, { method: "DELETE" }); rec(); } catch (x) { erro(x); } };

  return (
    <div className="duas">
      <form className="painel" onSubmit={criar}>
        <h3>{aluno ? "Novo aluno" : "Novo professor"}</h3>
        <Campo label="Nome"><input value={f.nome} onChange={set("nome")} required /></Campo>
        <Campo label="Usuário (login)"><input value={f.login} onChange={set("login")} required /></Campo>
        <Campo label="Senha inicial (mín. 6 caracteres)"><input type="password" value={f.senha} onChange={set("senha")} minLength={6} required /></Campo>
        {aluno ? (
          <>
            <Campo label="Matrícula"><input value={f.matricula} onChange={set("matricula")} required /></Campo>
            <Campo label="Curso">
              <select value={f.cursoId} onChange={set("cursoId")} required>
                <option value="">Selecione</option>{cursos.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
              </select>
            </Campo>
          </>
        ) : <Campo label="Departamento"><input value={f.departamento} onChange={set("departamento")} /></Campo>}
        <Mensagem msg={msg} />
        <button>Cadastrar</button>
      </form>
      <section className="painel">
        <h3>{aluno ? "Alunos" : "Professores"}</h3>
        {lista.length === 0 ? <Vazio>Nenhum cadastro ainda.</Vazio> : (
          <ul className="lista">{lista.map((u) => (
            <li key={u.id}><div><strong>{u.nome}</strong><br /><small>{u.login}{aluno ? ` · matrícula ${u.matricula}` : u.departamento ? ` · ${u.departamento}` : ""}</small></div>
              <button className="perigo" onClick={() => remover(u)}>Excluir</button></li>
          ))}</ul>
        )}
      </section>
    </div>
  );
}
