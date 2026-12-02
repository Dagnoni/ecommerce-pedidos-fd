// Gera 36 meses de vendas FICTÍCIAS, com sazonalidade e tendência de crescimento,
// para o dashboard ter o que analisar. Os números são sempre os mesmos (semente fixa).
import { descobrirEpoca, dataISOHoje } from "../utils/epocas.js";

// multiplicador por mês (jan..dez): pico na Black Friday (nov) e no Natal (dez)
const SAZONAL = [0.85, 0.8, 0.9, 0.9, 1.15, 1.05, 0.9, 1.0, 0.9, 1.05, 1.8, 1.5];

// gerador de números pseudoaleatórios com semente (mulberry32)
function criarAleatorio(semente) {
  return function () {
    semente = (semente + 0x6d2b79f5) | 0;
    let t = Math.imul(semente ^ (semente >>> 15), 1 | semente);
    t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t;
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}

const pad = (n) => String(n).padStart(2, "0");

export function gerarVendasDemo(produtos, meses = 36) {
  if (produtos.length === 0) return [];

  const rand = criarAleatorio(2026);
  const [anoHoje, mesHoje] = dataISOHoje().split("-").map(Number);

  // produtos mais baratos vendem mais vezes
  const pesos = produtos.map((p) => 1 / Math.sqrt(Math.max(p.preco, 1)));
  const somaPesos = pesos.reduce((s, p) => s + p, 0);
  function sortearProduto() {
    let r = rand() * somaPesos;
    for (let i = 0; i < produtos.length; i++) {
      r -= pesos[i];
      if (r <= 0) return produtos[i];
    }
    return produtos[produtos.length - 1];
  }

  const movimentos = [];
  let id = 1;
  let pedidoId = 1000;

  function lancar(tipo, data, produto, quantidade, extra = {}) {
    const { epoca, estacao } = descobrirEpoca(data);
    movimentos.push({
      id: id++,
      data,
      tipo,
      produtoId: produto.id,
      produtoNome: produto.nome,
      categoria: produto.categoria,
      quantidade,
      valorUnitario: produto.preco,
      epoca,
      estacao,
      ...extra,
    });
  }

  // do mês mais antigo até o último mês completo
  for (let k = meses; k >= 1; k--) {
    const ref = new Date(anoHoje, mesHoje - 1 - k, 1);
    const ano = ref.getFullYear();
    const mes = ref.getMonth() + 1;
    const diasNoMes = new Date(ano, mes, 0).getDate();

    const crescimento = Math.pow(1.012, meses - k); // ~1,2% ao mês
    const pedidos = Math.round(35 * crescimento * SAZONAL[mes - 1] * (0.92 + rand() * 0.16));

    for (let p = 0; p < pedidos; p++) {
      let dia = 1 + Math.floor(rand() * diasNoMes);
      if (mes === 11 && rand() < 0.6) dia = 20 + Math.floor(rand() * 11); // semana da Black Friday
      if (mes === 12 && rand() < 0.7) dia = 1 + Math.floor(rand() * 23); // corrida de Natal

      const data = `${ano}-${pad(mes)}-${pad(dia)}`;
      pedidoId++;
      const linhas = 1 + Math.floor(rand() * 2.2);
      for (let l = 0; l < linhas; l++) {
        lancar("venda", data, sortearProduto(), rand() < 0.8 ? 1 : 2, { pedidoId });
      }
    }

    // algumas baixas por mês (avaria, perda...)
    const baixas = 1 + Math.floor(rand() * 3);
    for (let b = 0; b < baixas; b++) {
      const data = `${ano}-${pad(mes)}-${pad(1 + Math.floor(rand() * diasNoMes))}`;
      lancar("baixa", data, sortearProduto(), 1, { motivo: "Avaria / perda" });
    }
  }

  return movimentos;
}
