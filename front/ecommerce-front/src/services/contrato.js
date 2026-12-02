// Adaptadores entre o domínio Java e o formato usado nas telas React.
export function normalizarProduto(p) {
  if (!p || p.id == null || p.preco == null || !Number.isFinite(Number(p.preco))) throw new Error("Produto retornado pela API é inválido.");
  const estoque = Number(p.quantidadeEmEstoque ?? p.estoque);
  if (!Number.isInteger(estoque) || estoque < 0) throw new Error("Estoque retornado pela API é inválido.");
  return { ...p, nome: p.nome ?? "", preco: Number(p.preco), estoque,
    categoria: p.categoria || "Produtos", descricao: p.descricao ?? "", descricaoCurta: p.descricaoCurta ?? "",
    cores: Array.isArray(p.cores) ? p.cores : [], armazenamentos: Array.isArray(p.armazenamentos) ? p.armazenamentos : [],
    imagem: p.imagem ?? "", ativo: p.ativo !== false };
}

export function extrairLista(dados) {
  const lista = Array.isArray(dados) ? dados : dados?.content;
  if (!Array.isArray(lista)) throw new Error("A API não retornou uma lista válida.");
  return lista;
}

export function produtoParaApi(dados) {
  return { codigo: String(dados.codigo ?? "").trim(), nome: dados.nome.trim(), descricao: dados.descricao ?? "",
    preco: Number(dados.preco), quantidadeEmEstoque: Number(dados.estoque) };
}

// O Java não admite dois itens com o mesmo código de produto no mesmo pedido.
export function agruparItens(itens) {
  const mapa = new Map();
  for (const item of itens) {
    const produtoId = Number(item.produtoId ?? item.produto?.id);
    const quantidade = Number(item.quantidade);
    if (!Number.isSafeInteger(produtoId) || produtoId <= 0 || !Number.isSafeInteger(quantidade) || quantidade <= 0) throw new Error("Item de pedido inválido.");
    mapa.set(produtoId, (mapa.get(produtoId) ?? 0) + quantidade);
  }
  if (!mapa.size) throw new Error("O carrinho está vazio.");
  return [...mapa].map(([produtoId, quantidade]) => ({ produtoId, quantidade }));
}

export function pedidoParaApi(pedido) {
  const clienteId = Number(pedido.clienteId);
  if (!Number.isSafeInteger(clienteId) || clienteId <= 0) throw new Error("Entre com uma conta de cliente válida para comprar.");
  const formas = { pix: "PIX", boleto: "BOLETO", cartao: "CARTAO_CREDITO" };
  if (!formas[pedido.formaPagamento]) throw new Error("Forma de pagamento inválida.");
  if (pedido.formaPagamento === "cartao") throw new Error("O gateway de cartão ainda não está configurado.");
  return { clienteId, itens: agruparItens(pedido.itens), formaPagamento: formas[pedido.formaPagamento] };
}
