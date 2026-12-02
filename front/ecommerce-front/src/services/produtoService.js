import { api } from "./api";
import { produtos } from "../data/produtos";
import { USAR_MOCK } from "./config";
import { produtos as produtosIniciais } from "../data/produtos";
import { lerLocal, salvarLocal } from "../utils/armazenamento";


const USAR_MOCK = true; // vire false quando o backend estiver pronto

export async function listarProdutos() {
  if (USAR_MOCK) return produtos;
  return api("/produtos");
}

export async function buscarProduto(id) {
  if (USAR_MOCK) return produtos.find((p) => p.id === Number(id));
  return api(`/produtos/${id}`);
}
const CHAVE = "eletroshop:produtos";

// --- modo mock: a lista fica no localStorage; na primeira vez parte de data/produtos.js ---
export function lerProdutosMock() {
  return lerLocal(CHAVE, null) ?? produtosIniciais.map((p) => ({ estoque: 20, ...p }));
}

export function salvarProdutosMock(lista) {
  salvarLocal(CHAVE, lista);
}

export async function listarProdutos() {
  if (USAR_MOCK) return lerProdutosMock();
  return api("/produtos");
}

export async function buscarProduto(id) {
  if (USAR_MOCK) return lerProdutosMock().find((p) => p.id === Number(id));
  return api(`/produtos/${id}`);
}

// ADMIN: cadastrar produto  (backend: POST /produtos)
export async function criarProduto(dados) {
  if (USAR_MOCK) {
    const lista = lerProdutosMock();
    const novo = { ...dados, id: Math.max(0, ...lista.map((p) => p.id)) + 1 };
    salvarProdutosMock([...lista, novo]);
    return novo;
  }
  return api("/produtos", { method: "POST", body: JSON.stringify(dados) });
}

// ADMIN: remover produto  (backend: DELETE /produtos/:id)
export async function removerProduto(id) {
  if (USAR_MOCK) {
    salvarProdutosMock(lerProdutosMock().filter((p) => p.id !== Number(id)));
    return null;
  }
  return api(`/produtos/${id}`, { method: "DELETE" });
}
