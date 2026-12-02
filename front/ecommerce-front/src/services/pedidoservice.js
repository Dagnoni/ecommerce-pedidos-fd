import { api } from "./api";
import { USAR_MOCK, ENDPOINTS } from "./config";
import { registrarPedidoMock } from "./vendaService";
import { agruparItens, pedidoParaApi } from "./contrato";

export async function criarPedido(pedido) {
  if (USAR_MOCK) return { ...registrarPedidoMock(agruparItens(pedido.itens)), situacao: "SIMULADO", total: pedido.total };
  const resposta = await api(ENDPOINTS.pedidos, { method: "POST", body: JSON.stringify(pedidoParaApi(pedido)) });
  if (resposta?.id == null || !resposta.situacao) throw new Error("Resposta do pedido incompleta. Consulte o servidor antes de tentar novamente.");
  return resposta;
}
