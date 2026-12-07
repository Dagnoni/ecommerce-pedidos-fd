import { useState } from "react";
import { useAuth } from "../context/authStore";
import DashboardAdmin from "../components/Admin/DashboardAdmin";
import ProdutosAdmin from "../components/Admin/ProdutosAdmin";
import MovimentosAdmin from "../components/Admin/MovimentosAdmin";
import "./Admin.css";

const ABAS = [
  { id: "dashboard", texto: "Dashboard", Tela: DashboardAdmin },
  { id: "produtos", texto: "Produtos", Tela: ProdutosAdmin },
  { id: "movimentos", texto: "Movimentações", Tela: MovimentosAdmin },
];

export default function Admin() {
  const { usuario } = useAuth();
  const [aba, setAba] = useState("dashboard");
  const { Tela } = ABAS.find((a) => a.id === aba);

  return (
    <section className="admin">
      <div className="admin__topo">
        <h1>Painel administrativo</h1>
        <p>Logado como {usuario.nome || usuario.email}</p>
      </div>

      <div className="admin__abas" role="tablist">
        {ABAS.map((item) => (
          <button
            key={item.id}
            type="button"
            role="tab"
            aria-selected={aba === item.id}
            className={aba === item.id ? "admin__aba admin__aba--ativa" : "admin__aba"}
            onClick={() => setAba(item.id)}
          >
            {item.texto}
          </button>
        ))}
      </div>

      {/* a "key" faz a aba recarregar os dados toda vez que é aberta */}
      <Tela key={aba} />
    </section>
  );
}
