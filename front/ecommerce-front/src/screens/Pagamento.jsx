import { useState, useRef } from "react";
import { ROTAS } from "../routes/paths";
import { Link, useNavigate } from "react-router-dom";
import { useCarrinho } from "../context/CarrinhoContext";
import { useAuth } from "../context/AuthContext";
import { criarPedido } from "../services/pedidoservice";
import { USAR_MOCK } from "../services/config";
import Campo from "../components/Campo/Campo";
import Button from "../components/Button/Button";
import ResumoPedido from "../components/ResumoPedido/ResumoPedido";
import "./Pagamento.css";

const formas = [{ valor: "cartao", texto: "Cartão de crédito" }, { valor: "pix", texto: "Pix" }, { valor: "boleto", texto: "Boleto" }];
const inicial = { cep: "", endereco: "", cidade: "" };
export default function Pagamento() {
  const { itens, total, limpar } = useCarrinho();
  const { usuario } = useAuth();
  const navigate = useNavigate();
  const [forma, setForma] = useState(USAR_MOCK ? "cartao" : "pix");
  const [form, setForm] = useState(inicial);
  const [erros, setErros] = useState({});
  const [erroGeral, setErroGeral] = useState("");
  const [enviando, setEnviando] = useState(false);
  const bloqueio = useRef(false);
  function aoDigitar(e) { const { name, value } = e.target; setForm((atual) => ({ ...atual, [name]: value })); }
  async function aoEnviar(e) {
    e.preventDefault();
    if (bloqueio.current || !itens.length) return;
    if (!USAR_MOCK && (!usuario?.id || usuario.perfil !== "CLIENTE")) { setErroGeral("Entre com uma conta de cliente para comprar."); return; }
    const novos = {};
    if (USAR_MOCK) {
      if (!/^\d{5}-?\d{3}$/.test(form.cep.trim())) novos.cep = "Informe um CEP válido.";
      if (!form.endereco.trim()) novos.endereco = "Informe o endereço.";
      if (!form.cidade.trim()) novos.cidade = "Informe a cidade.";
    }
    setErros(novos);
    if (Object.keys(novos).length) return;
    bloqueio.current = true; setEnviando(true); setErroGeral("");
    try {
      const resposta = await criarPedido({ clienteId: usuario?.id,
        itens: itens.map((i) => ({ produtoId: i.produto.id, quantidade: i.quantidade })), formaPagamento: forma, total });
      const pedidoConfirmado = { id: resposta.id, numero: resposta.numero, itens,
        total: USAR_MOCK ? total : resposta.total ?? resposta.valorTotal ?? null,
        situacao: resposta.situacao, formaPagamento: forma,
        endereco: USAR_MOCK ? { ...form } : null, mock: USAR_MOCK };
      navigate(ROTAS.confirmacao, { state: { pedido: pedidoConfirmado }, replace: true });
      limpar();
    } catch (erro) { setErroGeral(erro.message || "Não foi possível finalizar o pedido."); }
    finally { bloqueio.current = false; setEnviando(false); }
  }
  if (!itens.length) return <section className="pagamento-ok"><h1>Seu carrinho está vazio</h1><Link to={ROTAS.catalogo} className="botao botao--primario">Ver catálogo</Link></section>;
  if (!USAR_MOCK && (!usuario?.id || usuario.perfil !== "CLIENTE")) return <section className="pagamento-ok"><h1>Identifique-se para continuar</h1><p>O pedido precisa estar associado a um cliente cadastrado.</p><Link to={ROTAS.login} state={{ voltar: ROTAS.pagamento }} className="botao botao--primario">Entrar</Link><Link to={ROTAS.carrinho} className="botao botao--secundario">Voltar</Link></section>;
  return <form className="pagamento" onSubmit={aoEnviar} noValidate>
    <div className="pagamento__dados">
      {erroGeral && <p className="mensagem-erro" role="alert">{erroGeral}</p>}
      <section className="pagamento__bloco cartao">
        <h2>Entrega</h2>
        {USAR_MOCK ? <><Campo label="CEP" name="cep" value={form.cep} onChange={aoDigitar} erro={erros.cep} />
          <Campo label="Endereço" name="endereco" value={form.endereco} onChange={aoDigitar} erro={erros.endereco} />
          <Campo label="Cidade" name="cidade" value={form.cidade} onChange={aoDigitar} erro={erros.cidade} />
          <p className="pagamento__aviso">Use dados fictícios; frete zero apenas nesta demonstração.</p></> : <p className="pagamento__aviso">Cliente: {usuario.nome}. O endereço cadastrado será a referência. O back-end ainda não oferece cálculo de frete ou endereço de entrega por pedido.</p>}
      </section>
      <section className="pagamento__bloco cartao">
        <h2>Forma de pagamento</h2>
        <div className="pagamento__formas">{formas.map((opcao) => <label key={opcao.valor} className={`pagamento__forma ${forma === opcao.valor ? "pagamento__forma--ativa" : ""}`}>
          <input type="radio" name="forma" value={opcao.valor} checked={forma === opcao.valor} disabled={!USAR_MOCK && opcao.valor === "cartao"} onChange={() => setForma(opcao.valor)} />{opcao.texto}</label>)}</div>
        {USAR_MOCK ? <p className="pagamento__aviso">Pagamento simulado. Não informe dados de cartão e nenhum valor será cobrado.</p> : <p className="pagamento__aviso">O servidor deve retornar a situação do pedido. Cartão indisponível até integração com gateway. Pix e boleto dependem da implementação da API; nenhum código ou cobrança é gerado pelo front.</p>}
      </section>
    </div>
    <ResumoPedido><Button tipo="submit" disabled={enviando}>{enviando ? "Processando..." : "Finalizar pedido"}</Button><Link to={ROTAS.carrinho} className="botao botao--secundario">Voltar ao carrinho</Link></ResumoPedido>
  </form>;
}
