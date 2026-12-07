import { useEffect, useState } from "react";
import { api } from "../api.js";
import { Mensagem, Ocupacao, Selo, Vazio, useLoad, useMensagem } from "../ui.jsx";

export default function Aluno() {
  const [semestres] = useLoad("/api/semestres");
  const [semestreId, setSemestreId] = useState("");
  const [msg, ok, erro] = useMensagem();

  useEffect(() => {
    if (!semestreId && semestres.length) {
      setSemestreId((semestres.find((s) => s.periodoAberto) ?? semestres[semestres.length - 1]).id);
    }
  }, [semestres, semestreId]);

  const [disciplinas, recDisc] = useLoad(semestreId ? `/api/disciplinas?semestreId=${semestreId}` : null);
  const [minhas, recMinhas] = useLoad(semestreId ? `/api/matriculas/minhas?semestreId=${semestreId}` : null);
  const semestre = semestres.find((s) => s.id === semestreId);
  const aberto = semestre?.periodoAberto;

  const recarregar = () => { recDisc(); recMinhas(); };
  const agir = async (fn, texto) => {
    try { await fn(); if (texto) ok(texto); } catch (e) { erro(e); }
    recarregar();
  };

  const obrig = minhas.filter((m) => m.tipo === "OBRIGATORIA").length;
  const optat = minhas.filter((m) => m.tipo === "OPTATIVA").length;
  const matriculadas = new Set(minhas.map((m) => m.disciplinaId));

  const matricular = (d, tipo) =>
    agir(() => api("/api/matriculas", { method: "POST", body: { disciplinaId: d.id, tipo } }), `Matrícula em ${d.nome} realizada.`);
  const cancelar = (m) =>
    agir(() => api(`/api/matriculas/${m.id}`, { method: "DELETE" }), `Matrícula em ${m.disciplinaNome} cancelada.`);
  const confirmar = () =>
    agir(async () => { const r = await api(`/api/matriculas/confirmar?semestreId=${semestreId}`, { method: "POST" }); ok(r.mensagem); }, "");

  return (
    <>
      <div className="barra-topo">
        <h2>Minha matrícula</h2>
        <select value={semestreId} onChange={(e) => setSemestreId(e.target.value)} aria-label="Semestre">
          {semestres.map((s) => <option key={s.id} value={s.id}>{s.rotulo}</option>)}
        </select>
      </div>

      {semestre && (
        <p className={`faixa ${aberto ? "aberta" : "fechada"}`}>
          {aberto
            ? `Matrículas abertas até ${new Date(semestre.fimMatricula + "T00:00").toLocaleDateString("pt-BR")}.`
            : "Fora do período de matrículas: você pode apenas consultar."}
        </p>
      )}
      <Mensagem msg={msg} />

      <section className="painel">
        <h3>Disciplinas escolhidas</h3>
        <p className="sub">Obrigatórias {obrig}/4 · Optativas {optat}/2</p>
        {minhas.length === 0 ? <Vazio>Você ainda não escolheu disciplinas. Escolha abaixo.</Vazio> : (
          <ul className="lista">
            {minhas.map((m) => (
              <li key={m.id}>
                <div><strong>{m.codigo}</strong> {m.disciplinaNome}<br /><small>{m.tipo === "OBRIGATORIA" ? "Obrigatória" : "Optativa"}</small></div>
                <div className="acoes"><Selo status={m.statusDisciplina} />
                  {aberto && <button className="perigo" onClick={() => cancelar(m)}>Cancelar</button>}
                </div>
              </li>
            ))}
          </ul>
        )}
        {aberto && minhas.length > 0 && <button onClick={confirmar}>Confirmar inscrição do semestre</button>}
      </section>

      <section className="painel">
        <h3>Disciplinas do semestre</h3>
        {disciplinas.length === 0 ? <Vazio>A secretaria ainda não publicou o currículo deste semestre.</Vazio> : (
          <table>
            <thead><tr><th>Disciplina</th><th>Professor</th><th>Ocupação</th><th>Situação</th><th></th></tr></thead>
            <tbody>
              {disciplinas.map((d) => (
                <tr key={d.id}>
                  <td><strong>{d.codigo}</strong> {d.nome}</td>
                  <td>{d.professorNome ?? "—"}</td>
                  <td><Ocupacao inscritos={d.inscritos} minimo={d.minimo} maximo={d.maximo} /></td>
                  <td><Selo status={d.status} /></td>
                  <td className="acoes">
                    {aberto && d.status === "ABERTA" && !matriculadas.has(d.id) && (
                      <>
                        <button onClick={() => matricular(d, "OBRIGATORIA")}>Obrigatória</button>
                        <button className="sec" onClick={() => matricular(d, "OPTATIVA")}>Optativa</button>
                      </>
                    )}
                    {matriculadas.has(d.id) && <small>Matriculado</small>}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </section>
    </>
  );
}
