import { Link } from "react-router-dom";
import { ROTAS } from "../routes/paths";

export default function NaoEncontrado() {
  return (
    <section>
      <h1>Página não encontrada</h1>
      <p>O endereço que você abriu não existe.</p>
      <Link to={ROTAS.home} className="botao botao--primario">
        Voltar ao início
      </Link>
    </section>
  );
}
