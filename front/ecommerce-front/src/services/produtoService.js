import { api } from "./api";
import { produtos } from "../data/produtos";

// para usar os dados fixos sem o back, defina VITE_USAR_MOCK=true
const USAR_MOCK = import.meta.env.VITE_USAR_MOCK === "true";

export async function listarProdutos() {
  if (USAR_MOCK) return produtos;
  return api("/produtos");
}

export async function buscarProduto(id) {
  if (USAR_MOCK) return produtos.find((p) => p.id === Number(id));
  try {
    return await api(`/produtos/${id}`);
  } catch (erro) {
    // produto inexistente ou id inválido: a tela mostra "Produto não encontrado"
    if (erro.status === 404 || erro.status === 400) return undefined;
    throw erro;
  }
}

// --- painel (só administrador; sempre usam o back) ---

// inclui os produtos inativos
export const listarProdutosAdmin = () => api("/admin/produtos");

export const criarProduto = (dados) =>
  api("/produtos", { method: "POST", body: JSON.stringify(dados) });

export const atualizarProduto = (id, dados) =>
  api(`/produtos/${id}`, { method: "PUT", body: JSON.stringify(dados) });

// o back não apaga o produto, apenas o inativa
export const inativarProduto = (id) => api(`/produtos/${id}`, { method: "DELETE" });

export const reativarProduto = (id) => api(`/produtos/${id}/reativar`, { method: "POST" });
