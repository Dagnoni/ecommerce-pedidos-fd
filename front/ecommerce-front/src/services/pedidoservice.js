import { api } from "./api";

// valores que o back espera para a forma de pagamento
const FORMAS_DO_BACK = {
  cartao: "CARTAO_CREDITO",
  pix: "PIX",
  boleto: "BOLETO",
};

// Monta o corpo do POST /pedidos no formato do back:
// O cliente vem do token Bearer adicionado pelo cliente HTTP.
// - itens: só produtoId e quantidade; o preço vem do banco
// - formaPagamento: o enum do back
// Cor, armazenamento, endereço e total NÃO são enviados: o back não guarda os três primeiros
// e calcula o total sozinho.
export function montarPedido({ itens, forma }) {
  // o banco não aceita o mesmo produto duas vezes no pedido (UNIQUE pedido_id + produto_id),
  // então variações de cor/armazenamento do mesmo produto viram uma linha só
  const quantidades = new Map();
  for (const item of itens) {
    quantidades.set(item.produto.id, (quantidades.get(item.produto.id) ?? 0) + item.quantidade);
  }

  return {
    itens: [...quantidades].map(([produtoId, quantidade]) => ({ produtoId, quantidade })),
    formaPagamento: FORMAS_DO_BACK[forma],
  };
}

export const criarPedido = (pedido) =>
  api("/pedidos", { method: "POST", body: JSON.stringify(pedido) });

// Administrador recebe todos os pedidos; cliente recebe só os seus.
export const listarPedidos = () => api("/pedidos");

export async function buscarPedido(id) {
  try {
    return await api(`/pedidos/${id}`);
  } catch (erro) {
    // pedido inexistente ou id inválido: a tela mostra "Pedido não encontrado"
    if (erro.status === 404 || erro.status === 400) return undefined;
    throw erro;
  }
}
