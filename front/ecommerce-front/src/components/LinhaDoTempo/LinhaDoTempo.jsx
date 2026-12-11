import { etapasDoPedido } from "../../utils/situacaoPedido";
import "./LinhaDoTempo.css";

// Linha do tempo da situação do pedido. A etapa atual leva aria-current="step".
export default function LinhaDoTempo({ situacao }) {
  const etapas = etapasDoPedido(situacao);

  return (
    <ol className="linha-do-tempo" aria-label="Situação do pedido">
      {etapas.map((etapa) => (
        <li
          key={etapa.rotulo}
          className={`linha-do-tempo__etapa linha-do-tempo__etapa--${etapa.estado}${etapa.cancelada ? " linha-do-tempo__etapa--cancelada" : ""}`}
          aria-current={etapa.estado === "atual" ? "step" : undefined}
        >
          <span className="linha-do-tempo__marca" aria-hidden="true" />
          <span>{etapa.rotulo}</span>
        </li>
      ))}
    </ol>
  );
}
