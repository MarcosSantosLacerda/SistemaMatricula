import { useCallback, useEffect, useState } from "react";
import { api } from "./api.js";

/** Carrega dados de uma rota e permite recarregar. */
export function useLoad(path) {
  const [data, setData] = useState([]);
  const [erro, setErro] = useState("");
  const reload = useCallback(async () => {
    if (!path) return setData([]);
    try {
      setData(await api(path));
      setErro("");
    } catch (e) {
      setErro(e.message);
    }
  }, [path]);
  useEffect(() => { reload(); }, [reload]);
  return [data, reload, erro];
}

export function Mensagem({ msg }) {
  if (!msg) return null;
  return <p className={`msg ${msg.tipo}`} role="status">{msg.texto}</p>;
}

export function useMensagem() {
  const [msg, setMsg] = useState(null);
  const ok = (texto) => setMsg({ tipo: "ok", texto });
  const erro = (e) => setMsg({ tipo: "erro", texto: e.message ?? String(e) });
  return [msg, ok, erro];
}

export function Campo({ label, children }) {
  return <label className="campo"><span>{label}</span>{children}</label>;
}

export function Vazio({ children }) {
  return <p className="vazio">{children}</p>;
}

const rotulos = { ABERTA: "Aberta", LOTADA: "Lotada", ATIVA: "Confirmada", CANCELADA: "Cancelada" };
export function Selo({ status }) {
  return <span className={`selo ${status}`}>{rotulos[status] ?? status}</span>;
}

export function Ocupacao({ inscritos, minimo, maximo }) {
  const pct = Math.min(100, Math.round((inscritos / maximo) * 100));
  const falta = Math.max(0, minimo - inscritos);
  return (
    <div className="ocupacao" title={`${inscritos} de ${maximo} vagas`}>
      <div className="barra"><i style={{ width: `${pct}%` }} /><b style={{ left: `${(minimo / maximo) * 100}%` }} /></div>
      <small>{inscritos}/{maximo}{falta > 0 ? ` · faltam ${falta} para abrir` : ""}</small>
    </div>
  );
}
