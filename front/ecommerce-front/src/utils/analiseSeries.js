// Análise de séries temporais das vendas, feita no próprio navegador (sem bibliotecas).
// Passos: série mensal -> média móvel -> decomposição clássica (tendência + sazonalidade + resíduo)
//         -> previsão -> validação (backtest) -> autocorrelação -> comparação por época.
import { descobrirEpoca, dataISOHoje, listarDias, PERIODO_NORMAL } from "./epocas.js";

export const NOMES_MES = [
  "janeiro", "fevereiro", "março", "abril", "maio", "junho",
  "julho", "agosto", "setembro", "outubro", "novembro", "dezembro",
];
const ABREV_MES = ["jan", "fev", "mar", "abr", "mai", "jun", "jul", "ago", "set", "out", "nov", "dez"];

// "2026-03" -> "mar/26"
export function rotuloMes(chave) {
  const [ano, mes] = chave.split("-");
  return `${ABREV_MES[Number(mes) - 1]}/${ano.slice(2)}`;
}

function proximaChave(chave) {
  let [ano, mes] = chave.split("-").map(Number);
  mes += 1;
  if (mes > 12) {
    mes = 1;
    ano += 1;
  }
  return `${ano}-${String(mes).padStart(2, "0")}`;
}

export function proximosMeses(ultimaChave, quantidade) {
  const lista = [];
  let chave = ultimaChave;
  for (let i = 0; i < quantidade; i++) {
    chave = proximaChave(chave);
    lista.push(chave);
  }
  return lista;
}

const media = (v) => v.reduce((s, x) => s + x, 0) / v.length;
const variancia = (v) => {
  const m = media(v);
  return v.reduce((s, x) => s + (x - m) ** 2, 0) / v.length;
};

// ---------- 1. série mensal ----------
// metrica: "receita" (R$) ou "unidades". O mês em andamento fica de fora (está incompleto e distorceria a análise).
export function serieMensal(movimentos, metrica = "receita") {
  const mesAtual = dataISOHoje().slice(0, 7);
  const somas = new Map();

  for (const m of movimentos) {
    if (m.tipo !== "venda") continue;
    const chave = m.data.slice(0, 7);
    if (chave >= mesAtual) continue;
    const valor = metrica === "receita" ? m.quantidade * m.valorUnitario : m.quantidade;
    somas.set(chave, (somas.get(chave) ?? 0) + valor);
  }

  if (somas.size === 0) return { rotulos: [], valores: [], mesInicial: 0 };

  const chaves = [...somas.keys()].sort();
  const rotulos = [];
  for (let c = chaves[0]; c <= chaves[chaves.length - 1]; c = proximaChave(c)) rotulos.push(c);

  return {
    rotulos,
    valores: rotulos.map((c) => somas.get(c) ?? 0), // mês sem venda vale 0
    mesInicial: Number(rotulos[0].split("-")[1]) - 1, // 0 = janeiro
  };
}

// ---------- 2. média móvel (usa os últimos N meses) ----------
export function mediaMovel(valores, janela = 3) {
  return valores.map((_, i) =>
    i < janela - 1 ? null : media(valores.slice(i - janela + 1, i + 1))
  );
}

// ---------- 3. regressão linear (tendência em linha reta) ----------
export function regressaoLinear(y) {
  const n = y.length;
  const mx = (n - 1) / 2;
  const my = media(y);
  let sxy = 0;
  let sxx = 0;
  for (let i = 0; i < n; i++) {
    sxy += (i - mx) * (y[i] - my);
    sxx += (i - mx) ** 2;
  }
  const b = sxx ? sxy / sxx : 0; // inclinação: quanto a série muda por mês
  const a = my - b * mx;

  let sse = 0;
  let sst = 0;
  for (let i = 0; i < n; i++) {
    sse += (y[i] - (a + b * i)) ** 2;
    sst += (y[i] - my) ** 2;
  }
  return { a, b, r2: sst ? 1 - sse / sst : 0, sigma: n > 2 ? Math.sqrt(sse / (n - 2)) : 0 };
}

// ---------- 4. decomposição clássica ----------
// Modelo multiplicativo (valor = tendência × sazonal × resíduo) quando todos os meses são > 0;
// senão aditivo (valor = tendência + sazonal + resíduo). Exige pelo menos 24 meses (2 ciclos anuais).
export function decompor(valores, mesInicial) {
  const n = valores.length;
  if (n < 24) return null;

  const multiplicativo = valores.every((v) => v > 0);

  // tendência = média móvel centrada de 12 meses (2x12)
  const tendencia = Array(n).fill(null);
  for (let t = 6; t < n - 6; t++) {
    let soma = 0.5 * (valores[t - 6] + valores[t + 6]);
    for (let k = t - 5; k <= t + 5; k++) soma += valores[k];
    tendencia[t] = soma / 12;
  }

  // sem a tendência, sobra sazonal + resíduo: agrupa por mês do calendário e tira a média
  const destendenciado = (t) => (multiplicativo ? valores[t] / tendencia[t] : valores[t] - tendencia[t]);
  const grupos = Array.from({ length: 12 }, () => []);
  for (let t = 0; t < n; t++) {
    if (tendencia[t] != null) grupos[(mesInicial + t) % 12].push(destendenciado(t));
  }
  let indice = grupos.map(media);
  const mediaIndices = media(indice);
  indice = indice.map((x) => (multiplicativo ? x / mediaIndices : x - mediaIndices)); // indice[0] = janeiro

  const sazonal = valores.map((_, t) => indice[(mesInicial + t) % 12]);
  const dessazonalizada = valores.map((v, t) => (multiplicativo ? v / sazonal[t] : v - sazonal[t]));
  const residuo = valores.map((v, t) => {
    if (tendencia[t] == null) return null;
    return multiplicativo ? v / (tendencia[t] * sazonal[t]) : v - tendencia[t] - sazonal[t];
  });

  // força da sazonalidade (0 a 1): 1 - Var(resíduo) / Var(sazonal + resíduo)
  const posicoes = tendencia.map((_, t) => t).filter((t) => tendencia[t] != null);
  const varTotal = variancia(posicoes.map(destendenciado));
  const forcaSazonal = varTotal ? Math.max(0, 1 - variancia(posicoes.map((t) => residuo[t])) / varTotal) : 0;

  return { multiplicativo, tendencia, sazonal, indice, dessazonalizada, residuo, forcaSazonal };
}

// ---------- 5. previsão ----------
// tendência em linha reta da série dessazonalizada, reaplicando o índice sazonal de cada mês.
export function preverSerie(valores, mesInicial, horizonte = 6) {
  const dec = decompor(valores, mesInicial);
  if (!dec) return null;

  const reg = regressaoLinear(dec.dessazonalizada);
  const n = valores.length;
  const previsao = [];
  const inferior = [];
  const superior = [];

  for (let h = 1; h <= horizonte; h++) {
    const t = n - 1 + h;
    const nivel = reg.a + reg.b * t;
    const s = dec.indice[(mesInicial + t) % 12];
    const ponto = dec.multiplicativo ? nivel * s : nivel + s;
    const margem = 1.96 * reg.sigma * (dec.multiplicativo ? s : 1); // ~95% de confiança
    previsao.push(Math.max(0, ponto));
    inferior.push(Math.max(0, ponto - margem));
    superior.push(ponto + margem);
  }
  return { previsao, inferior, superior, regressao: reg, decomposicao: dec };
}

// ---------- 6. backtest: esconde os últimos meses, prevê e compara com o que aconteceu ----------
export function backtest(valores, mesInicial, horizonte = 6) {
  if (valores.length - horizonte < 24) return null;
  const reais = valores.slice(-horizonte);
  const previsto = preverSerie(valores.slice(0, -horizonte), mesInicial, horizonte);
  if (!previsto) return null;

  const erros = reais
    .map((real, i) => (real > 0 ? Math.abs(real - previsto.previsao[i]) / real : null))
    .filter((e) => e != null);
  return erros.length ? { mape: media(erros), reais, previstos: previsto.previsao } : null;
}

// ---------- 7. autocorrelação (tira a tendência em linha reta antes) ----------
// Se o lag 12 for alto, o padrão se repete a cada 12 meses (sazonalidade anual).
export function autocorrelacao(valores, maxLag = 14) {
  const n = valores.length;
  if (n < maxLag + 2) return null;

  const reg = regressaoLinear(valores);
  const x = valores.map((v, i) => v - (reg.a + reg.b * i));
  const mx = media(x);
  const denominador = x.reduce((s, v) => s + (v - mx) ** 2, 0);
  if (!denominador) return null;

  const acf = [];
  for (let lag = 1; lag <= maxLag; lag++) {
    let soma = 0;
    for (let t = lag; t < n; t++) soma += (x[t] - mx) * (x[t - lag] - mx);
    acf.push(soma / denominador);
  }
  return { acf, banda: 1.96 / Math.sqrt(n) }; // fora da banda = correlação significativa
}

// ---------- 8. comparação por época ----------
// Compara a receita MÉDIA POR DIA de cada época (não a total, porque as épocas têm durações diferentes).
// campo: "epoca" (comercial) ou "estacao" (do ano). indice = média diária ÷ média do período normal (ou geral).
export function resumoPorEpoca(movimentos, campo = "epoca") {
  const mesAtual = dataISOHoje().slice(0, 7);
  const vendas = movimentos.filter((m) => m.tipo === "venda" && m.data.slice(0, 7) < mesAtual);
  if (vendas.length === 0) return [];

  const meses = vendas.map((m) => m.data.slice(0, 7)).sort();
  const primeiro = meses[0];
  const ultimo = meses[meses.length - 1];
  const [anoU, mesU] = ultimo.split("-").map(Number);
  const dias = listarDias(`${primeiro}-01`, `${ultimo}-${String(new Date(anoU, mesU, 0).getDate()).padStart(2, "0")}`);

  const grupos = new Map();
  const grupo = (nome) => {
    if (!grupos.has(nome)) grupos.set(nome, { nome, dias: 0, receita: 0, unidades: 0 });
    return grupos.get(nome);
  };

  for (const dia of dias) grupo(descobrirEpoca(dia)[campo]).dias++;
  for (const m of vendas) {
    const g = grupo(descobrirEpoca(m.data)[campo]);
    g.receita += m.quantidade * m.valorUnitario;
    g.unidades += m.quantidade;
  }

  const lista = [...grupos.values()]
    .filter((g) => g.dias > 0)
    .map((g) => ({ ...g, mediaDiaria: g.receita / g.dias }));

  const base =
    campo === "epoca"
      ? lista.find((g) => g.nome === PERIODO_NORMAL)?.mediaDiaria
      : lista.reduce((s, g) => s + g.receita, 0) / lista.reduce((s, g) => s + g.dias, 0);

  return lista
    .map((g) => ({ ...g, indice: base ? g.mediaDiaria / base : null }))
    .sort((a, b) => b.mediaDiaria - a.mediaDiaria);
}

// ---------- 9. indicadores gerais e rankings ----------
export function calcularIndicadores(movimentos) {
  const vendas = movimentos.filter((m) => m.tipo === "venda");
  const baixas = movimentos.filter((m) => m.tipo === "baixa");

  const receita = vendas.reduce((s, m) => s + m.quantidade * m.valorUnitario, 0);
  const pedidos = new Set(vendas.map((m) => m.pedidoId ?? `avulso-${m.id}`)).size;

  return {
    receita,
    pedidos,
    unidadesVendidas: vendas.reduce((s, m) => s + m.quantidade, 0),
    unidadesBaixa: baixas.reduce((s, m) => s + m.quantidade, 0),
    ticketMedio: pedidos ? receita / pedidos : 0,
  };
}

// agrupa as vendas por "produtoNome" ou "categoria"
export function rankingVendas(movimentos, campo = "produtoNome") {
  const mapa = new Map();
  for (const m of movimentos) {
    if (m.tipo !== "venda") continue;
    const item = mapa.get(m[campo]) ?? { nome: m[campo], receita: 0, unidades: 0 };
    item.receita += m.quantidade * m.valorUnitario;
    item.unidades += m.quantidade;
    mapa.set(m[campo], item);
  }
  return [...mapa.values()].sort((a, b) => b.receita - a.receita);
}
