// Mock por padrão. Para testar o servidor, configure VITE_USAR_MOCK=false em .env.local.
export const USAR_MOCK = import.meta.env.VITE_USAR_MOCK !== "false";
export const API_URL = (import.meta.env.VITE_API_URL || "/api").replace(/\/$/, "");
export const CHAVE_SESSAO = USAR_MOCK ? "eletroshop:mock:sessao" : "eletroshop:api:sessao";

// Contrato REST proposto: ajuste aqui quando os controllers forem publicados.
export const ENDPOINTS = {
  produtos: "/produtos",
  clientes: "/clientes",
  login: "/login",
  pedidos: "/pedidos",
  movimentos: "/movimentos",
};
