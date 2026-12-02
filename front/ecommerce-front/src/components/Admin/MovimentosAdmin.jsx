import { useEffect, useState } from "react";
import { listarProdutos } from "../../services/produtoService";
import {
  listarMovimentos,
  registrarMovimento,
  carregarDadosDemo,
  limparMovimentos,
} from "../../services/vendaService";
import { USAR_MOCK } from "../../services/config";
import { descobrirEpoca, dataISOHoje } from "../../utils/epocas.js";
import { formatarPreco } from "../../utils/formatarPreco";
import { mensagemDeErro } from "../../utils/erros";
import Campo from "../Campo/Campo";
import Button from "../Button/Button";
import "./MovimentosAdmin.css";

const TIPOS = {
  venda: "Venda (saída com receita)",
  baixa: "Baixa (perda, brinde, avaria)",
  entrada: "Entrada (reposição de estoque)",
};

export default function MovimentosAdmin() {
  const [produtos, setProdutos] = useState([]);
  const [movimentos, setMovimentos] = useState([]);
  const [form, setForm] = useState({ tipo: "venda", produtoId: "", quantidade: "1", data: dataISOHoje(), motivo: "" });
  const [erros, setErros] = useState({});
  const [mensagem, setMensagem] = useState({ tipo: "", texto: "" });
  const [salvando, setSalvando] = useState(false);

  async function carregar() {
    try {
      const [p, m] = await Promise.all([listarProdutos(), listarMovimentos()]);
      setProdutos(p);
      setMovimentos(m);
    } catch (erro) {
      setMensagem({ tipo: "erro", texto: mensagemDeErro(erro, "Não foi possível carregar os dados.") });
    }
  }

  useEffect(() => {
    carregar();
  }, []);

  function aoDigitar(e) {
    const { name, value } = e.target;
    setForm((atual) => ({ ...atual, [name]: value }));
  }

  async function aoEnviar(e) {
    e.preventDefault();

    const novos = {};
    if (!form.produtoId) novos.produtoId = "Escolha o produto.";
    if (!Number.isInteger(Number(form.quantidade)) || Number(form.quantidade) < 1) novos.quantidade = "Quantidade inteira, mínimo 1.";
    if (!form.data) novos.data = "Informe a data.";
    setErros(novos);
    if (Object.keys(novos).length > 0) return;

    setSalvando(true);
    setMensagem({ tipo: "", texto: "" });
    try {
      await registrarMovimento(form);
      setMensagem({ tipo: "ok", texto: "Movimento registrado e estoque atualizado." });
      setForm((atual) => ({ ...atual, quantidade: "1", motivo: "" }));
      await carregar();
    } catch (erro) {
      setMensagem({ tipo: "erro", texto: mensagemDeErro(erro, "Não foi possível registrar o movimento.") });
    } finally {
      setSalvando(false);
    }
  }

  async function aoCarregarDemo() {
    if (movimentos.length > 0 && !window.confirm("Isso substitui todas as movimentações atuais por dados fictícios. Continuar?")) return;
    try {
      carregarDadosDemo();
      setMensagem({ tipo: "ok", texto: "Dados de demonstração carregados (36 meses). Veja no Dashboard." });
      await carregar();
    } catch (erro) {
      setMensagem({ tipo: "erro", texto: mensagemDeErro(erro, "Não foi possível carregar a demonstração.") });
    }
  }

  async function aoLimpar() {
    if (!window.confirm("Apagar TODAS as movimentações? O estoque dos produtos não é alterado.")) return;
    try {
      limparMovimentos();
      setMensagem({ tipo: "ok", texto: "Movimentações apagadas." });
      await carregar();
    } catch (erro) {
      setMensagem({ tipo: "erro", texto: mensagemDeErro(erro, "Não foi possível apagar.") });
    }
  }

  const { epoca, estacao } = form.data ? descobrirEpoca(form.data) : { epoca: "-", estacao: "-" };
  const recentes = [...movimentos].sort((a, b) => b.data.localeCompare(a.data) || b.id - a.id).slice(0, 30);

  return (
    <div className="movimentos-admin">
      {mensagem.texto && (
        <p className={mensagem.tipo === "ok" ? "mensagem-ok" : "mensagem-erro"}>{mensagem.texto}</p>
      )}

      <form className="movimentos-admin__form cartao" onSubmit={aoEnviar} noValidate>
        <h2>Registrar movimentação</h2>

        <div className="movimentos-admin__grade">
          <div className="campo">
            <label htmlFor="tipo">Tipo</label>
            <select id="tipo" name="tipo" value={form.tipo} onChange={aoDigitar}>
              {Object.entries(TIPOS).map(([valor, texto]) => (
                <option key={valor} value={valor}>{texto}</option>
              ))}
            </select>
          </div>

          <div className="campo">
            <label htmlFor="produtoId">Produto</label>
            <select id="produtoId" name="produtoId" value={form.produtoId} onChange={aoDigitar}>
              <option value="">Selecione...</option>
              {produtos.map((p) => (
                <option key={p.id} value={p.id}>{p.nome} (estoque: {p.estoque ?? 0})</option>
              ))}
            </select>
            {erros.produtoId && <span className="campo__erro">{erros.produtoId}</span>}
          </div>

          <Campo label="Quantidade" name="quantidade" type="number" min="1" step="1" value={form.quantidade} onChange={aoDigitar} erro={erros.quantidade} />
          <Campo label="Data" name="data" type="date" value={form.data} onChange={aoDigitar} erro={erros.data} />
          <Campo label="Motivo / observação (opcional)" name="motivo" value={form.motivo} onChange={aoDigitar} />
        </div>

        <p className="movimentos-admin__epoca">
          Época registrada: <strong>{epoca}</strong> · <strong>{estacao}</strong>
          {form.tipo === "venda" && " · a venda usa o preço atual do produto"}
        </p>

        <Button tipo="submit" disabled={salvando}>
          {salvando ? "Registrando..." : "Registrar"}
        </Button>
      </form>

      <div className="cartao">
        <h2>Últimas movimentações</h2>
        <div className="tabela-rolagem">
          <table className="tabela">
            <thead>
              <tr>
                <th>Data</th>
                <th>Tipo</th>
                <th>Produto</th>
                <th>Qtd.</th>
                <th>Valor</th>
                <th>Época</th>
              </tr>
            </thead>
            <tbody>
              {recentes.map((m) => (
                <tr key={m.id}>
                  <td>{m.data.split("-").reverse().join("/")}</td>
                  <td><span className={`selo ${m.tipo === "baixa" ? "selo--alerta" : ""}`}>{m.tipo}</span></td>
                  <td>{m.produtoNome}</td>
                  <td>{m.quantidade}</td>
                  <td>{m.tipo === "venda" ? formatarPreco(m.quantidade * m.valorUnitario) : "-"}</td>
                  <td className="tabela__suave">{m.epoca} · {m.estacao}</td>
                </tr>
              ))}
              {recentes.length === 0 && (
                <tr><td colSpan="6" className="tabela__suave">Nenhuma movimentação ainda.</td></tr>
              )}
            </tbody>
          </table>
        </div>
      </div>

      {USAR_MOCK && (
        <div className="cartao movimentos-admin__demo">
          <div>
            <h2>Ferramentas de demonstração</h2>
            <p className="tabela__suave">
              Gera 36 meses de vendas fictícias (com pico em Black Friday e Natal) para testar o dashboard.
            </p>
          </div>
          <div className="movimentos-admin__botoes">
            <Button variante="secundario" onClick={aoCarregarDemo}>Carregar dados de demonstração</Button>
            <Button variante="secundario" onClick={aoLimpar}>Apagar movimentações</Button>
          </div>
        </div>
      )}
    </div>
  );
}
