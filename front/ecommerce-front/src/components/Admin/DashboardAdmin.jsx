import { useEffect, useMemo, useState } from "react";
import { listarProdutos } from "../../services/produtoService";
import { listarMovimentos, carregarDadosDemo } from "../../services/vendaService";
import { USAR_MOCK } from "../../services/config";
import { formatarPreco } from "../../utils/formatarPreco";
import { mensagemDeErro } from "../../utils/erros";
import {
  NOMES_MES,
  serieMensal,
  mediaMovel,
  preverSerie,
  backtest,
  autocorrelacao,
  resumoPorEpoca,
  calcularIndicadores,
  rankingVendas,
  proximosMeses,
  rotuloMes,
} from "../../utils/analiseSeries.js";
import { GraficoLinhas, GraficoBarras } from "../Graficos/Graficos";
import Button from "../Button/Button";
import "./DashboardAdmin.css";

const HORIZONTE = 6; // meses de previsão
const inteiro = new Intl.NumberFormat("pt-BR");
const decimal = new Intl.NumberFormat("pt-BR", { maximumFractionDigits: 2 });
const percentual = (v) => `${v >= 0 ? "+" : "-"}${decimal.format(Math.abs(v * 100))}%`;
const ABREV = ["jan", "fev", "mar", "abr", "mai", "jun", "jul", "ago", "set", "out", "nov", "dez"];

function Indicador({ titulo, valor, detalhe }) {
  return (
    <div className="indicador cartao">
      <span className="indicador__titulo">{titulo}</span>
      <strong className="indicador__valor">{valor}</strong>
      {detalhe && <span className="indicador__detalhe">{detalhe}</span>}
    </div>
  );
}

export default function DashboardAdmin() {
  const [dados, setDados] = useState(null); // { movimentos, produtos }
  const [erro, setErro] = useState("");
  const [metrica, setMetrica] = useState("receita"); // "receita" | "unidades"
  const [campoEpoca, setCampoEpoca] = useState("epoca"); // "epoca" | "estacao"

  async function carregar() {
    try {
      const [movimentos, produtos] = await Promise.all([listarMovimentos(), listarProdutos()]);
      setDados({ movimentos, produtos });
      setErro("");
    } catch (e) {
      setErro(mensagemDeErro(e, "Não foi possível carregar os dados do painel."));
    }
  }

  useEffect(() => {
    carregar();
  }, []);

  function aoCarregarDemo() {
    try {
      carregarDadosDemo();
      carregar();
    } catch (e) {
      setErro(mensagemDeErro(e, "Não foi possível carregar a demonstração."));
    }
  }

  // todas as contas pesadas ficam aqui e só rodam quando os dados ou a métrica mudam
  const analise = useMemo(() => {
    if (!dados) return null;
    const { movimentos, produtos } = dados;

    const serie = serieMensal(movimentos, metrica);
    const previsto = preverSerie(serie.valores, serie.mesInicial, HORIZONTE);
    const n = serie.valores.length;

    return {
      serie,
      previsto,
      testeHistorico: backtest(serie.valores, serie.mesInicial, HORIZONTE),
      correlacao: autocorrelacao(serie.valores, 14),
      epocas: resumoPorEpoca(movimentos, campoEpoca),
      indicadores: calcularIndicadores(movimentos),
      topProdutos: rankingVendas(movimentos, "produtoNome").slice(0, 5),
      porCategoria: rankingVendas(movimentos, "categoria"),
      estoqueBaixo: produtos.filter((p) => (p.estoque ?? 0) <= 5).sort((a, b) => (a.estoque ?? 0) - (b.estoque ?? 0)),
      media3: mediaMovel(serie.valores, 3),
      variacaoAnual:
        n >= 24
          ? serie.valores.slice(-12).reduce((s, v) => s + v, 0) /
              serie.valores.slice(-24, -12).reduce((s, v) => s + v, 0) - 1
          : null,
    };
  }, [dados, metrica, campoEpoca]);

  if (erro) return <p className="mensagem-erro">{erro}</p>;
  if (!analise) return <p>Carregando...</p>;

  const { serie, previsto, testeHistorico, correlacao, epocas, indicadores, topProdutos, porCategoria, estoqueBaixo, media3, variacaoAnual } = analise;
  const n = serie.valores.length;
  const ehReceita = metrica === "receita";
  const formatarValor = ehReceita ? formatarPreco : (v) => `${inteiro.format(Math.round(v))} un.`;
  const formatarEixo = ehReceita
    ? (v) => `R$ ${new Intl.NumberFormat("pt-BR", { notation: "compact", maximumFractionDigits: 1 }).format(v)}`
    : (v) => new Intl.NumberFormat("pt-BR", { notation: "compact" }).format(v);

  // ---- sem nenhuma venda ----
  if (dados.movimentos.length === 0) {
    return (
      <div className="cartao dashboard__vazio">
        <h2>Ainda não há vendas registradas</h2>
        <p>
          As vendas feitas no site, e as registradas na aba Movimentações, aparecem aqui.
          {USAR_MOCK && " Para ver o painel funcionando, carregue dados fictícios de 36 meses."}
        </p>
        {USAR_MOCK && <Button onClick={aoCarregarDemo}>Carregar dados de demonstração</Button>}
      </div>
    );
  }

  // ---- monta as séries do gráfico principal ----
  const ultimo = serie.rotulos[n - 1];
  const rotulosGrafico = previsto ? [...serie.rotulos, ...proximosMeses(ultimo, HORIZONTE)] : serie.rotulos;
  const vazios = (qtd) => Array(qtd).fill(null);
  const seriesPrincipal = [
    { nome: "Vendas do mês", valores: [...serie.valores, ...vazios(rotulosGrafico.length - n)], cor: "#3f3d9b", pontos: true },
    { nome: "Média móvel (3 meses)", valores: [...media3, ...vazios(rotulosGrafico.length - n)], cor: "#94a3b8", tracejado: true },
  ];
  let faixa;
  if (previsto) {
    const dec = previsto.decomposicao;
    seriesPrincipal.push({ nome: "Tendência", valores: [...dec.tendencia, ...vazios(HORIZONTE)], cor: "#f59e0b" });
    // a previsão começa no último valor real, para a linha ficar emendada
    const inicio = [...vazios(n - 1), serie.valores[n - 1]];
    seriesPrincipal.push({ nome: "Previsão", valores: [...inicio, ...previsto.previsao], cor: "#16a34a", tracejado: true, pontos: true });
    faixa = {
      inferior: [...inicio, ...previsto.inferior],
      superior: [...inicio, ...previsto.superior],
    };
  }

  // ---- textos de interpretação ----
  const dec = previsto?.decomposicao;
  let mesForte = null;
  let mesFraco = null;
  if (dec) {
    const ordem = dec.indice.map((valor, mes) => ({ valor, mes })).sort((a, b) => b.valor - a.valor);
    mesForte = ordem[0];
    mesFraco = ordem[ordem.length - 1];
  }
  const descreverIndice = (valor) =>
    dec.multiplicativo
      ? `${percentual(valor - 1)} em relação à média`
      : `${valor >= 0 ? "+" : "-"}${formatarValor(Math.abs(valor))} em relação à média`;
  const forca = dec ? dec.forcaSazonal : 0;
  const classeForca = forca >= 0.64 ? "forte" : forca >= 0.3 ? "moderada" : "fraca";
  const lag12 = correlacao ? correlacao.acf[11] : null;

  return (
    <div className="dashboard">
      {/* ---------- indicadores ---------- */}
      <div className="dashboard__indicadores">
        <Indicador titulo="Receita total" valor={formatarPreco(indicadores.receita)} />
        <Indicador titulo="Pedidos" valor={inteiro.format(indicadores.pedidos)} detalhe={`ticket médio ${formatarPreco(indicadores.ticketMedio)}`} />
        <Indicador titulo="Unidades vendidas" valor={inteiro.format(indicadores.unidadesVendidas)} />
        <Indicador titulo="Baixas de estoque" valor={`${inteiro.format(indicadores.unidadesBaixa)} un.`} detalhe="perdas, brindes, avarias" />
        <Indicador
          titulo="Últimos 12 meses"
          valor={variacaoAnual == null ? "-" : percentual(variacaoAnual)}
          detalhe={variacaoAnual == null ? "precisa de 24 meses" : "vs. 12 meses anteriores"}
        />
        <Indicador titulo="Estoque baixo" valor={inteiro.format(estoqueBaixo.length)} detalhe="produtos com 5 ou menos" />
      </div>

      {/* ---------- série temporal ---------- */}
      <section className="cartao dashboard__bloco">
        <div className="dashboard__titulo">
          <h2>Vendas por mês e previsão</h2>
          <div className="alternador">
            <button type="button" className={ehReceita ? "ativo" : ""} onClick={() => setMetrica("receita")}>Receita</button>
            <button type="button" className={!ehReceita ? "ativo" : ""} onClick={() => setMetrica("unidades")}>Unidades</button>
          </div>
        </div>

        {n === 0 ? (
          <p className="tabela__suave">Ainda não há nenhum mês completo com vendas. O mês em andamento não entra na análise.</p>
        ) : (
          <GraficoLinhas rotulos={rotulosGrafico} series={seriesPrincipal} faixa={faixa} formatarEixo={formatarEixo} formatarValor={formatarValor} />
        )}

        {n > 0 && !previsto && (
          <p className="dashboard__aviso">
            A análise sazonal precisa de pelo menos 24 meses completos de vendas (agora há {n}).
            O mês em andamento fica de fora porque está incompleto.
          </p>
        )}

        {previsto && (
          <ul className="dashboard__leitura">
            <li>
              <strong>Tendência:</strong> {previsto.regressao.b >= 0 ? "alta" : "queda"} média de {formatarValor(Math.abs(previsto.regressao.b))} por mês
              {" "}(R² = {decimal.format(previsto.regressao.r2)}, quanto mais perto de 1, mais a linha reta explica a série).
            </li>
            <li>
              <strong>Modelo:</strong> {dec.multiplicativo ? "multiplicativo (a sazonalidade cresce junto com o nível das vendas)" : "aditivo (a sazonalidade é um valor fixo somado)"}.
            </li>
            {testeHistorico && (
              <li>
                <strong>Teste do modelo:</strong> escondendo os últimos {HORIZONTE} meses e prevendo, o erro médio foi de {decimal.format(testeHistorico.mape * 100)}%.
                Use a previsão como referência, não como certeza.
              </li>
            )}
          </ul>
        )}
      </section>

      {/* ---------- previsão em tabela ---------- */}
      {previsto && (
        <section className="cartao dashboard__bloco">
          <h2>Próximos {HORIZONTE} meses</h2>
          <div className="tabela-rolagem">
            <table className="tabela">
              <thead>
                <tr><th>Mês</th><th>Previsão</th><th>Intervalo de ~95%</th></tr>
              </thead>
              <tbody>
                {proximosMeses(ultimo, HORIZONTE).map((mes, i) => (
                  <tr key={mes}>
                    <td>{rotuloMes(mes)}</td>
                    <td><strong>{formatarValor(previsto.previsao[i])}</strong></td>
                    <td className="tabela__suave">{formatarValor(previsto.inferior[i])} a {formatarValor(previsto.superior[i])}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      )}

      {/* ---------- sazonalidade ---------- */}
      {previsto && (
        <section className="dashboard__duas">
          <div className="cartao dashboard__bloco">
            <h2>Índice sazonal por mês</h2>
            <p className="tabela__suave">
              {dec.multiplicativo ? "1,00 = mês na média. Acima de 1 vende mais que o normal; abaixo, menos." : "0 = mês na média. Valores positivos vendem mais que o normal."}
            </p>
            <GraficoBarras
              rotulos={ABREV}
              valores={dec.indice}
              referencia={dec.multiplicativo ? 1 : 0}
              cores={dec.indice.map((v) => (v >= (dec.multiplicativo ? 1 : 0) ? "#3f3d9b" : "#cbd5e1"))}
              formatarEixo={(v) => decimal.format(v)}
              formatarValor={(v) => decimal.format(v)}
            />
            <ul className="dashboard__leitura">
              <li>
                <strong>Mês mais forte:</strong> {NOMES_MES[mesForte.mes]} ({descreverIndice(mesForte.valor)}).
              </li>
              <li>
                <strong>Mês mais fraco:</strong> {NOMES_MES[mesFraco.mes]} ({descreverIndice(mesFraco.valor)}).
              </li>
              <li>
                <strong>Força da sazonalidade:</strong> {decimal.format(forca)} ({classeForca}). Vai de 0 (sem padrão) a 1 (padrão muito forte).
              </li>
            </ul>
          </div>

          {correlacao && (
            <div className="cartao dashboard__bloco">
              <h2>Autocorrelação (defasagens de 1 a 14 meses)</h2>
              <p className="tabela__suave">
                Mostra o quanto cada mês se parece com o mês de N meses antes (sem a tendência em linha reta). Barras fora das linhas vermelhas são significativas.
              </p>
              <GraficoBarras
                rotulos={correlacao.acf.map((_, i) => String(i + 1))}
                valores={correlacao.acf}
                banda={correlacao.banda}
                cores={correlacao.acf.map((v, i) => (i === 11 ? "#f59e0b" : "#3f3d9b"))}
                formatarEixo={(v) => decimal.format(v)}
                formatarValor={(v) => decimal.format(v)}
              />
              <p className="dashboard__aviso">
                Defasagem 12 (barra laranja): {decimal.format(lag12)} para um limite de ±{decimal.format(correlacao.banda)}.{" "}
                {Math.abs(lag12) > correlacao.banda
                  ? "Passou do limite: o padrão se repete a cada 12 meses."
                  : "Não passou do limite. Com poucos anos de histórico o teste é pouco sensível; olhe também o índice sazonal."}
              </p>
            </div>
          )}
        </section>
      )}

      {/* ---------- épocas ---------- */}
      <section className="cartao dashboard__bloco">
        <div className="dashboard__titulo">
          <h2>Desempenho por época</h2>
          <div className="alternador">
            <button type="button" className={campoEpoca === "epoca" ? "ativo" : ""} onClick={() => setCampoEpoca("epoca")}>Datas comerciais</button>
            <button type="button" className={campoEpoca === "estacao" ? "ativo" : ""} onClick={() => setCampoEpoca("estacao")}>Estações do ano</button>
          </div>
        </div>
        <p className="tabela__suave">
          Compara a receita média por dia (e não o total, porque as épocas têm durações diferentes).
          Índice 1,00× = {campoEpoca === "epoca" ? "média do período normal" : "média geral"}.
          Como as vendas também crescem com o tempo, épocas no fim do ano saem um pouco favorecidas.
        </p>
        {epocas.length === 0 ? (
          <p className="tabela__suave">Sem meses completos para comparar.</p>
        ) : (
          <div className="tabela-rolagem">
            <table className="tabela">
              <thead>
                <tr><th>Época</th><th>Dias</th><th>Receita</th><th>Média por dia</th><th>Índice</th></tr>
              </thead>
              <tbody>
                {epocas.map((e) => (
                  <tr key={e.nome}>
                    <td><strong>{e.nome}</strong></td>
                    <td>{inteiro.format(e.dias)}</td>
                    <td>{formatarPreco(e.receita)}</td>
                    <td>{formatarPreco(e.mediaDiaria)}</td>
                    <td><span className={e.indice >= 1 ? "selo" : "selo selo--alerta"}>{e.indice == null ? "-" : `${decimal.format(e.indice)}×`}</span></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>

      {/* ---------- produtos e estoque ---------- */}
      <section className="dashboard__tres">
        <div className="cartao dashboard__bloco">
          <h2>Mais vendidos</h2>
          <ol className="dashboard__lista">
            {topProdutos.map((p) => (
              <li key={p.nome}><span>{p.nome}</span><strong>{inteiro.format(p.unidades)} un. · {formatarPreco(p.receita)}</strong></li>
            ))}
          </ol>
        </div>

        <div className="cartao dashboard__bloco">
          <h2>Receita por categoria</h2>
          <ol className="dashboard__lista">
            {porCategoria.map((c) => (
              <li key={c.nome}><span>{c.nome}</span><strong>{formatarPreco(c.receita)}</strong></li>
            ))}
          </ol>
        </div>

        <div className="cartao dashboard__bloco">
          <h2>Estoque baixo</h2>
          {estoqueBaixo.length === 0 ? (
            <p className="tabela__suave">Nenhum produto com estoque baixo.</p>
          ) : (
            <ol className="dashboard__lista">
              {estoqueBaixo.map((p) => (
                <li key={p.id}><span>{p.nome}</span><span className="selo selo--alerta">{p.estoque ?? 0}</span></li>
              ))}
            </ol>
          )}
        </div>
      </section>
    </div>
  );
}
