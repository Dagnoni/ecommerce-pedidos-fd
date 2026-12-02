import { api } from "./api";
import { USAR_MOCK, ENDPOINTS } from "./config";
import { produtos as produtosIniciais } from "../data/produtos";
import { lerLocal, salvarLocal } from "../utils/armazenamento";
import { normalizarProduto, extrairLista, produtoParaApi } from "./contrato";

const CHAVE = "eletroshop:produtos";
export function lerProdutosMock() {
  return (lerLocal(CHAVE, null) ?? produtosIniciais.map((p) => ({ estoque: 20, ...p }))).map(normalizarProduto);
}
export function salvarProdutosMock(lista) { salvarLocal(CHAVE, lista); }
export async function listarProdutos() {
  if (USAR_MOCK) return lerProdutosMock();
  return extrairLista(await api(ENDPOINTS.produtos)).map(normalizarProduto);
}
export async function buscarProduto(id) {
  if (USAR_MOCK) return lerProdutosMock().find((p) => String(p.id) === String(id) && p.ativo);
  try {
    const produto = normalizarProduto(await api(`${ENDPOINTS.produtos}/${encodeURIComponent(id)}`));
    return produto.ativo ? produto : null;
  } catch (erro) { if (erro.status === 404) return null; throw erro; }
}
export async function criarProduto(dados) {
  if (USAR_MOCK) {
    const lista = lerProdutosMock();
    const novo = normalizarProduto({ ...dados, id: Math.max(0, ...lista.map((p) => Number(p.id))) + 1 });
    salvarProdutosMock([...lista, novo]);
    return novo;
  }
  const corpo = produtoParaApi(dados);
  if (!corpo.codigo) throw new Error("Informe o código do produto.");
  return api(ENDPOINTS.produtos, { method: "POST", body: JSON.stringify(corpo) });
}
export async function removerProduto(id) {
  if (USAR_MOCK) { salvarProdutosMock(lerProdutosMock().filter((p) => String(p.id) !== String(id))); return null; }
  return api(`${ENDPOINTS.produtos}/${encodeURIComponent(id)}`, { method: "DELETE" });
}
