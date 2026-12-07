// Descobre a "época" de uma data: estação do ano e época comercial.
// Para mudar as datas comerciais, edite só a lista EPOCAS (formato mês*100 + dia: 1120 = 20/nov).

export const PERIODO_NORMAL = "Período normal";

export const EPOCAS = [
  { nome: "Volta às aulas", de: 115, ate: 215 },
  { nome: "Dia das Mães", de: 501, ate: 514 },
  { nome: "Dia dos Namorados", de: 601, ate: 612 },
  { nome: "Dia dos Pais", de: 801, ate: 814 },
  { nome: "Dia das Crianças", de: 1001, ate: 1012 },
  { nome: "Black Friday", de: 1120, ate: 1130 },
  { nome: "Natal", de: 1201, ate: 1225 },
];

const pad = (n) => String(n).padStart(2, "0");

// "2026-11-27" -> { mes: 11, dia: 27, md: 1127 } (sem usar Date, para não sofrer com fuso horário)
function partes(dataISO) {
  const [, mes, dia] = dataISO.split("-").map(Number);
  return { mes, dia, md: mes * 100 + dia };
}

export function dataISOHoje() {
  const d = new Date();
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
}

// Estações do Hemisfério Sul (datas aproximadas)
function estacaoDoAno(md) {
  if (md >= 1221 || md <= 320) return "Verão";
  if (md <= 620) return "Outono";
  if (md <= 922) return "Inverno";
  return "Primavera";
}

export function descobrirEpoca(dataISO) {
  const { md } = partes(dataISO);
  const comercial = EPOCAS.find((e) => md >= e.de && md <= e.ate);
  return {
    epoca: comercial ? comercial.nome : PERIODO_NORMAL,
    estacao: estacaoDoAno(md),
  };
}

// lista todos os dias entre duas datas (inclusive)
export function listarDias(inicioISO, fimISO) {
  const [a1, m1, d1] = inicioISO.split("-").map(Number);
  const [a2, m2, d2] = fimISO.split("-").map(Number);
  const fim = Date.UTC(a2, m2 - 1, d2);
  const dias = [];
  for (let t = Date.UTC(a1, m1 - 1, d1); t <= fim; t += 86400000) {
    const d = new Date(t);
    dias.push(`${d.getUTCFullYear()}-${pad(d.getUTCMonth() + 1)}-${pad(d.getUTCDate())}`);
  }
  return dias;
}
