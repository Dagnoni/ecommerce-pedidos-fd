import { createContext, useContext, useState } from "react";

const CarrinhoContext = createContext();

export function CarrinhoProvider({ children }) {
  const [itens, setItens] = useState([]);

  function adicionar(produto, opcoes = {}) {
    // cada combinação produto + cor + armazenamento é um item diferente
    const chave = `${produto.id}-${opcoes.cor ?? ""}-${opcoes.armazenamento ?? ""}`;

    setItens((atual) => {
      const existente = atual.find((i) => i.chave === chave);
      if (existente) {
        return atual.map((i) =>
          i.chave === chave ? { ...i, quantidade: i.quantidade + 1 } : i
        );
      }
      return [...atual, { chave, produto, ...opcoes, quantidade: 1 }];
    });
  }

  function remover(chave) {
    setItens((atual) => atual.filter((i) => i.chave !== chave));
  }

  function alterarQuantidade(chave, quantidade) {
    if (quantidade < 1) return remover(chave);
    setItens((atual) =>
      atual.map((i) => (i.chave === chave ? { ...i, quantidade } : i))
    );
  }

  function limpar() {
    setItens([]);
  }

  const subtotal = itens.reduce((soma, i) => soma + i.produto.preco * i.quantidade, 0);

  // mesma regra do back (PedidosUtils): frete grátis a partir de R$ 300, senão o frete mínimo de R$ 15
  const FRETE_MINIMO = 15;
  const VALOR_FRETE_GRATIS = 300;
  const frete = itens.length === 0 || subtotal >= VALOR_FRETE_GRATIS ? 0 : FRETE_MINIMO;
  const total = subtotal + frete;

  return (
    <CarrinhoContext.Provider
      value={{ itens, subtotal, frete, total, adicionar, remover, alterarQuantidade, limpar }}
    >
      {children}
    </CarrinhoContext.Provider>
  );
}

export function useCarrinho() {
  return useContext(CarrinhoContext);
}