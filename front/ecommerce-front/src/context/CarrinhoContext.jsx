import { createContext, useContext, useState } from "react";
const CarrinhoContext = createContext();
function quantidadeProduto(itens, produtoId, ignorarChave) {
  return itens.filter((i) => String(i.produto.id) === String(produtoId) && i.chave !== ignorarChave).reduce((soma, i) => soma + i.quantidade, 0);
}
export function CarrinhoProvider({ children }) {
  const [itens, setItens] = useState([]);
  const disponivel = (produto) => produto.ativo !== false && Number.isInteger(produto.estoque) && quantidadeProduto(itens, produto.id) < produto.estoque;
  function adicionar(produto, opcoes = {}) {
    if (!disponivel(produto)) return false;
    const chave = `${produto.id}-${opcoes.cor ?? ""}-${opcoes.armazenamento ?? ""}`;
    setItens((atual) => {
      if (quantidadeProduto(atual, produto.id) >= produto.estoque) return atual;
      if (atual.some((i) => i.chave === chave)) return atual.map((i) => i.chave === chave ? { ...i, quantidade: i.quantidade + 1 } : i);
      return [...atual, { chave, produto, ...opcoes, quantidade: 1 }];
    });
    return true;
  }
  function remover(chave) { setItens((atual) => atual.filter((i) => i.chave !== chave)); }
  function alterarQuantidade(chave, quantidade) {
    if (!Number.isInteger(quantidade)) return;
    if (quantidade < 1) return remover(chave);
    setItens((atual) => atual.map((i) => {
      if (i.chave !== chave) return i;
      const maximo = Math.max(0, i.produto.estoque - quantidadeProduto(atual, i.produto.id, chave));
      return quantidade <= maximo ? { ...i, quantidade } : i;
    }));
  }
  function limpar() { setItens([]); }
  const subtotal = Math.round(itens.reduce((soma, i) => soma + i.produto.preco * i.quantidade, 0) * 100) / 100;
  // Sem regra de frete no projeto Java: zero é apenas uma premissa de demonstração.
  const frete = 0;
  const total = subtotal + frete;
  return <CarrinhoContext.Provider value={{ itens, subtotal, frete, total, adicionar, remover, alterarQuantidade, limpar, disponivel }}>{children}</CarrinhoContext.Provider>;
}
export function useCarrinho() { return useContext(CarrinhoContext); }
