import { api } from "./api";
import { descobrirEpoca } from "../utils/epocas.js";

// Um "movimento" é uma linha de estoque:
// { id, pedidoId?, data, tipo: "venda" | "baixa" | "entrada", produtoId, produtoNome, categoria,
//   quantidade, valorUnitario, epoca, estacao, motivo? }
// venda = saída com receita | baixa = saída sem receita (perda, brinde...) | entrada = reposição
// As vendas do site vêm dos pedidos pagos; as demais são registradas no painel.

export async function listarMovimentos() {
  const lista = await api("/movimentos");
  return lista.map((m) => ({ ...m, valorUnitario: Number(m.valorUnitario), ...descobrirEpoca(m.data) }));
}

export const registrarMovimento = ({ tipo, produtoId, quantidade, data, motivo }) =>
  api("/movimentos", {
    method: "POST",
    body: JSON.stringify({ tipo, produtoId: Number(produtoId), quantidade: Number(quantidade), data, motivo }),
  });
