export const ROTAS = {
  home: "/",
  catalogo: "/catalogo",
  produto: "/produto/:id",
  carrinho: "/carrinho",
  pedidos: "/pedidos",
  pedido: "/pedido/:id",
  pagamento: "/pagamento",
  confirmacao: "/confirmacao",
  cadastro: "/cadastro",
  login: "/entrar",
  admin: "/admin",
};

// monta o link de um pedido específico: /pedido/7
export const rotaPedido = (id) => `/pedido/${id}`;

// monta o link de um produto específico: /produto/3
export const rotaProduto = (id) => `/produto/${id}`;