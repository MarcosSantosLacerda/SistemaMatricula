import { useState } from "react";
import { api } from "../api.js";
import { Mensagem, Selo, Vazio, useLoad, useMensagem } from "../ui.jsx";

export default function Professor() {
  const [disciplinas] = useLoad("/api/professores/me/disciplinas");
  const [aberta, setAberta] = useState(null);
  const [alunos, setAlunos] = useState([]);
  const [msg, , erro] = useMensagem();

  const ver = async (d) => {
    try { setAlunos(await api(`/api/disciplinas/${d.id}/alunos`)); setAberta(d); }
    catch (e) { erro(e); }
  };

  return (
    <>
      <h2>Minhas disciplinas</h2>
      <Mensagem msg={msg} />
      <div className="duas">
        <section className="painel">
          {disciplinas.length === 0 ? <Vazio>Nenhuma disciplina atribuída a você neste momento.</Vazio> : (
            <ul className="lista">
              {disciplinas.map((d) => (
                <li key={d.id} className={aberta?.id === d.id ? "sel" : ""}>
                  <div><strong>{d.codigo}</strong> {d.nome}<br /><small>{d.inscritos} aluno(s) matriculado(s)</small></div>
                  <div className="acoes"><Selo status={d.status} /><button className="sec" onClick={() => ver(d)}>Ver alunos</button></div>
                </li>
              ))}
            </ul>
          )}
        </section>
        <section className="painel">
          <h3>{aberta ? `Alunos de ${aberta.nome}` : "Alunos"}</h3>
          {!aberta ? <Vazio>Escolha uma disciplina para ver a lista de alunos.</Vazio>
            : alunos.length === 0 ? <Vazio>Nenhum aluno matriculado ainda.</Vazio> : (
            <table>
              <thead><tr><th>Matrícula</th><th>Nome</th><th>Tipo</th></tr></thead>
              <tbody>{alunos.map((a) => (
                <tr key={a.alunoId}><td>{a.matricula}</td><td>{a.nome}</td><td>{a.tipo === "OBRIGATORIA" ? "Obrigatória" : "Optativa"}</td></tr>
              ))}</tbody>
            </table>
          )}
        </section>
      </div>
    </>
  );
}
