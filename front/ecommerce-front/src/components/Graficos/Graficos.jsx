// Gráficos simples feitos com SVG puro (sem biblioteca).
import { rotuloMes } from "../../utils/analiseSeries.js";
import "./Graficos.css";

const LARGURA = 800;
const ALTURA = 280;
const M = { topo: 16, direita: 16, baixo: 34, esquerda: 64 }; // margens

const compacto = new Intl.NumberFormat("pt-BR", { notation: "compact", maximumFractionDigits: 1 });
const eixoPadrao = (v) => compacto.format(v);

// transforma um valor dos dados em posição na tela
function criarEscala(d0, d1, r0, r1) {
  const amplitude = d1 - d0 || 1;
  return (v) => r0 + ((v - d0) / amplitude) * (r1 - r0);
}

// linhas horizontais de grade + números do eixo Y
function EixoY({ yMin, yMax, y, formatarEixo }) {
  const marcas = Array.from({ length: 5 }, (_, i) => yMin + ((yMax - yMin) * i) / 4);
  return marcas.map((v) => (
    <g key={v}>
      <line className="grafico__grade" x1={M.esquerda} x2={LARGURA - M.direita} y1={y(v)} y2={y(v)} />
      <text x={M.esquerda - 8} y={y(v) + 4} textAnchor="end">{formatarEixo(v)}</text>
    </g>
  ));
}

// quebra a linha onde o valor é null
function caminho(valores, x, y) {
  let d = "";
  let aberto = false;
  valores.forEach((v, i) => {
    if (v == null) {
      aberto = false;
      return;
    }
    d += `${aberto ? "L" : "M"}${x(i).toFixed(1)},${y(v).toFixed(1)} `;
    aberto = true;
  });
  return d;
}

function Legenda({ itens }) {
  return (
    <div className="grafico__legenda">
      {itens.map((item) => (
        <span key={item.nome}>
          <i style={{ background: item.cor }} />
          {item.nome}
        </span>
      ))}
    </div>
  );
}

// ---------- linhas ao longo do tempo ----------
// rotulos: ["2024-01", ...] | series: [{ nome, valores, cor, tracejado, pontos }] (null = sem valor)
// faixa: { inferior: [], superior: [] } desenha a margem de erro da previsão
export function GraficoLinhas({ rotulos, series, faixa, formatarEixo = eixoPadrao, formatarValor = String }) {
  const n = rotulos.length;
  const todos = [...series.flatMap((s) => s.valores), ...(faixa ? faixa.superior : [])].filter((v) => v != null);
  const yMax = Math.max(...todos, 1) * 1.08;
  const y = criarEscala(0, yMax, ALTURA - M.baixo, M.topo);
  const x = (i) => M.esquerda + (n <= 1 ? 0 : (i * (LARGURA - M.esquerda - M.direita)) / (n - 1));
  const passo = Math.ceil(n / 12);

  let poligono = "";
  if (faixa) {
    const indices = rotulos.map((_, i) => i).filter((i) => faixa.superior[i] != null && faixa.inferior[i] != null);
    poligono = [
      ...indices.map((i) => `${x(i)},${y(faixa.superior[i])}`),
      ...[...indices].reverse().map((i) => `${x(i)},${y(faixa.inferior[i])}`),
    ].join(" ");
  }

  return (
    <div className="grafico">
      <div className="grafico__rolagem">
        <svg viewBox={`0 0 ${LARGURA} ${ALTURA}`} role="img">
          <EixoY yMin={0} yMax={yMax} y={y} formatarEixo={formatarEixo} />

          {rotulos.map((r, i) =>
            i % passo === 0 ? (
              <text key={r} x={x(i)} y={ALTURA - 12} textAnchor="middle">{rotuloMes(r)}</text>
            ) : null
          )}

          {poligono && <polygon points={poligono} fill="#16a34a" opacity="0.12" />}

          {series.map((s) => (
            <g key={s.nome}>
              <path
                d={caminho(s.valores, x, y)}
                fill="none"
                stroke={s.cor}
                strokeWidth="2"
                strokeDasharray={s.tracejado ? "6 4" : undefined}
              />
              {s.pontos &&
                s.valores.map((v, i) =>
                  v == null ? null : (
                    <circle key={i} cx={x(i)} cy={y(v)} r="3" fill={s.cor}>
                      <title>{`${s.nome} · ${rotuloMes(rotulos[i])}: ${formatarValor(v)}`}</title>
                    </circle>
                  )
                )}
            </g>
          ))}
        </svg>
      </div>
      <Legenda itens={series.map((s) => ({ nome: s.nome, cor: s.cor }))} />
    </div>
  );
}

// ---------- barras ----------
// referencia: linha horizontal (ex.: 1 = média no índice sazonal) | banda: limites ±banda (autocorrelação)
export function GraficoBarras({ rotulos, valores, referencia = null, banda = null, cores, formatarEixo = eixoPadrao, formatarValor = String }) {
  const n = valores.length;
  const yMax = Math.max(...valores, referencia ?? 0, banda ?? 0, 0) * 1.1 || 1;
  const yMin = Math.min(...valores, banda != null ? -banda : 0, 0) * 1.1;
  const y = criarEscala(yMin, yMax, ALTURA - M.baixo, M.topo);
  const largura = (LARGURA - M.esquerda - M.direita) / n;
  const zero = y(0);

  return (
    <div className="grafico">
      <div className="grafico__rolagem">
        <svg viewBox={`0 0 ${LARGURA} ${ALTURA}`} role="img">
          <EixoY yMin={yMin} yMax={yMax} y={y} formatarEixo={formatarEixo} />

          {valores.map((v, i) => {
            const x0 = M.esquerda + i * largura + largura * 0.2;
            return (
              <g key={rotulos[i]}>
                <rect
                  x={x0}
                  y={v >= 0 ? y(v) : zero}
                  width={largura * 0.6}
                  height={Math.abs(y(v) - zero)}
                  fill={cores?.[i] ?? "#3f3d9b"}
                  rx="2"
                >
                  <title>{`${rotulos[i]}: ${formatarValor(v)}`}</title>
                </rect>
                <text x={x0 + largura * 0.3} y={ALTURA - 12} textAnchor="middle">{rotulos[i]}</text>
              </g>
            );
          })}

          {referencia != null && (
            <line x1={M.esquerda} x2={LARGURA - M.direita} y1={y(referencia)} y2={y(referencia)} stroke="#f59e0b" strokeWidth="1.5" strokeDasharray="6 4" />
          )}
          {banda != null && (
            <>
              <line x1={M.esquerda} x2={LARGURA - M.direita} y1={y(banda)} y2={y(banda)} stroke="#ef4444" strokeWidth="1" strokeDasharray="4 4" />
              <line x1={M.esquerda} x2={LARGURA - M.direita} y1={y(-banda)} y2={y(-banda)} stroke="#ef4444" strokeWidth="1" strokeDasharray="4 4" />
            </>
          )}
        </svg>
      </div>
    </div>
  );
}
