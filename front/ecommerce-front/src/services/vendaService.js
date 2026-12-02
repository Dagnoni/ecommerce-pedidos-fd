import { api } from "./api";
import { USAR_MOCK, ENDPOINTS } from "./config";
import { extrairLista } from "./contrato";
import { lerProdutosMock, salvarProdutosMock } from "./produtoService";
import { gerarVendasDemo } from "../data/vendasDemo.js";
import { descobrirEpoca, dataISOHoje } from "../utils/epocas.js";
import { lerLocal, salvarLocal } from "../utils/armazenamento";

// Um "movimento" é uma linha de estoque:
// { id, pedidoId?, data, tipo: "venda" | "baixa" | "entrada", produtoId, produtoNome, categoria,
//   quantidade, valorUnitario, epoca, estacao, motivo? }
// venda = saída com receita | baixa = saída sem receita (perda, brinde...) | entrada = reposição
const CHAVE = "eletroshop:movimentos";

const lerMovimentosMock = () => lerLocal(CHAVE, []);

// Valida tudo, atualiza o estoque e grava os movimentos. Se algo falhar, nada é gravado.
function lancar(linhas) {
  const produtos = lerProdutosMock().map((p) => ({ ...p }));
  const existentes = lerMovimentosMock();
  let proximoId = Math.max(0, ...existentes.map((m) => m.id)) + 1;
  const novos = [];

  for (const linha of linhas) {
    const produto = produtos.find((p) => p.id === Number(linha.produtoId));
    if (!produto) throw new Error("Produto não encontrado (ele pode ter sido removido).");

    const quantidade = Number(linha.quantidade);
    if (!Number.isInteger(quantidade) || quantidade < 1) throw new Error("Informe uma quantidade inteira maior que zero.");
    if (!/^\d{4}-\d{2}-\d{2}$/.test(linha.data)) throw new Error("Data inválida.");

    produto.estoque += linha.tipo === "entrada" ? quantidade : -quantidade;
    if (produto.estoque < 0) {
      throw new Error(`Estoque insuficiente de ${produto.nome}.`);
    }

    const { epoca, estacao } = descobrirEpoca(linha.data);
    novos.push({
      id: proximoId++,
      pedidoId: linha.pedidoId,
      data: linha.data,
      tipo: linha.tipo,
      produtoId: produto.id,
      produtoNome: produto.nome,
      categoria: produto.categoria,
      quantidade,
      valorUnitario: produto.preco,
      epoca,
      estacao,
      motivo: linha.motivo || undefined,
    });
  }

  salvarProdutosMock(produtos);
  salvarLocal(CHAVE, [...existentes, ...novos]);
  return novos;
}

export async function listarMovimentos() {
  if (USAR_MOCK) return lerMovimentosMock();
  return extrairLista(await api(ENDPOINTS.movimentos));
}

// ADMIN: registrar venda, baixa ou entrada de estoque (backend: POST /movimentos)
export async function registrarMovimento({ tipo, produtoId, quantidade, data, motivo }) {
  if (USAR_MOCK) return lancar([{ tipo, produtoId, quantidade, data, motivo }]);
  return api(ENDPOINTS.movimentos, {
    method: "POST",
    body: JSON.stringify({ tipo, produtoId: Number(produtoId), quantidade: Number(quantidade), data, motivo }),
  });
}

// Chamado pelo criarPedido no modo mock: cada item do pedido vira uma venda (e baixa o estoque).
// Com backend real o próprio POST /pedidos deve registrar a venda e baixar o estoque.
export function registrarPedidoMock(itens) {
  const pedidoId = Math.max(1000, ...lerMovimentosMock().map((m) => m.pedidoId ?? 0)) + 1;
  const data = dataISOHoje();
  lancar(itens.map((i) => ({ tipo: "venda", produtoId: i.produtoId, quantidade: i.quantidade, data, pedidoId })));
  return { id: pedidoId };
}

// --- ferramentas de demonstração (só no modo mock) ---
export function carregarDadosDemo() {
  if (!USAR_MOCK) throw new Error("Os dados de demonstração só existem no modo mock.");
  salvarLocal(CHAVE, gerarVendasDemo(lerProdutosMock()));
}

export function limparMovimentos() {
  if (!USAR_MOCK) throw new Error("Disponível só no modo mock.");
  salvarLocal(CHAVE, []);
}
