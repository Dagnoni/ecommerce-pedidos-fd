// pedidoService.js
import { api } from "./api";
import { USAR_MOCK } from "./config";
import { registrarPedidoMock } from "./vendaService";


//export const criarPedido = (pedido) =>
 // api("/pedidos", { method: "POST", body: JSON.stringify(pedido) });
export async function criarPedido(pedido) {
  // modo mock: registra as vendas no painel admin e baixa o estoque
  if (USAR_MOCK) return registrarPedidoMock(pedido.itens);
  return api("/pedidos", { method: "POST", body: JSON.stringify(pedido) });
}
