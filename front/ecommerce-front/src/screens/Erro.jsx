import { Link, useRouteError } from "react-router-dom";
import { ROTAS } from "../routes/paths";

// Aparece quando um loader ou uma tela lança erro (ex.: falha ao carregar os produtos).
export default function Erro() {
  const erro = useRouteError();

  return (
    <section>
      <h1>Algo deu errado</h1>
      <p className="mensagem-erro">{erro?.message || "Não foi possível carregar esta página."}</p>
      <Link to={ROTAS.home} className="botao botao--primario">
        Voltar ao início
      </Link>
    </section>
  );
}
