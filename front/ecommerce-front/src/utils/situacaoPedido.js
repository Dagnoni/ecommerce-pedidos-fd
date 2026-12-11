// A API devolve a situação do pedido como ABERTO, PAGO ou CANCELADO.
// "Enviado" e "entregue" fazem parte da linha do tempo do projeto, mas o back ainda não
// as informa: elas aparecem como etapas futuras.
export const SITUACOES = [
  { valor: "ABERTO", rotulo: "Pendente" },
  { valor: "PAGO", rotulo: "Pago" },
  { valor: "CANCELADO", rotulo: "Cancelado" },
];

export function rotuloSituacao(situacao) {
  return SITUACOES.find((s) => s.valor === situacao)?.rotulo ?? situacao ?? "—";
}

const ETAPAS_NORMAIS = ["Pendente", "Pago", "Enviado", "Entregue"];
const ETAPA_ATUAL = { ABERTO: 0, PAGO: 1 };

// Etapas da linha do tempo, cada uma com o estado: "concluida", "atual" ou "futura".
// Pedido cancelado mostra só o caminho percorrido até o cancelamento.
export function etapasDoPedido(situacao) {
  if (situacao === "CANCELADO") {
    return [
      { rotulo: "Pendente", estado: "concluida" },
      { rotulo: "Cancelado", estado: "atual", cancelada: true },
    ];
  }
  const atual = ETAPA_ATUAL[situacao] ?? 0;
  return ETAPAS_NORMAIS.map((rotulo, i) => ({
    rotulo,
    estado: i < atual ? "concluida" : i === atual ? "atual" : "futura",
  }));
}
