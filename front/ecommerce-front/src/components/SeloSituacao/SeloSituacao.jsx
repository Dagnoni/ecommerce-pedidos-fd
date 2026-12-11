import { rotuloSituacao } from "../../utils/situacaoPedido";

// Selo com a situação do pedido. Usa as classes globais .selo (index.css).
export default function SeloSituacao({ situacao }) {
  const classe = situacao === "CANCELADO" ? "selo selo--alerta" : "selo";
  return <span className={classe}>{rotuloSituacao(situacao)}</span>;
}
