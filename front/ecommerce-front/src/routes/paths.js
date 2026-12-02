export const ROTAS = {
  home: "/", catalogo: "/catalogo", produto: "/produto/:id", carrinho: "/carrinho",
  pagamento: "/pagamento", cadastro: "/cadastro", login: "/entrar", admin: "/admin", confirmacao: "/confirmacao",
};
export const rotaProduto = (id) => `/produto/${id}`;
