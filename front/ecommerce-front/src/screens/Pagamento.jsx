import { useState } from "react";

import { ROTAS } from "../routes/paths";
import { Link, useNavigate } from "react-router-dom";
import { useCarrinho } from "../context/CarrinhoContext";
import { criarPedido } from "../services/pedidoservice";
import Campo from "../components/Campo/Campo";
import Button from "../components/Button/Button";
import ResumoPedido from "../components/ResumoPedido/ResumoPedido";
import "./Pagamento.css";

const formas = [
  { valor: "cartao", texto: "Cartão de crédito" },
  { valor: "pix", texto: "Pix" },
  { valor: "boleto", texto: "Boleto" },
];

const formInicial = {
  cep: "",
  endereco: "",
  cidade: "",
  numeroCartao: "",
  nomeCartao: "",
  validade: "",
  cvv: "",
};

export default function Pagamento() {
  const { itens, total, limpar } = useCarrinho();

  const [forma, setForma] = useState("cartao");
  const [form, setForm] = useState(formInicial);
  const [erros, setErros] = useState({});
  const [erroGeral, setErroGeral] = useState("");
  const [enviando, setEnviando] = useState(false);
  const [pedido, setPedido] = useState(null); // preenchido quando o pedido é criado

  function aoDigitar(e) {
    const { name, value } = e.target;
    setForm((atual) => ({ ...atual, [name]: value }));
  }

  function validar() {
    const novos = {};
    if (!form.cep.trim()) novos.cep = "Informe o CEP.";
    if (!form.endereco.trim()) novos.endereco = "Informe o endereço.";
    if (!form.cidade.trim()) novos.cidade = "Informe a cidade.";

    // os dados do cartão só são cobrados se a forma escolhida for cartão
    if (forma === "cartao") {
      if (form.numeroCartao.replace(/\s/g, "").length < 13) novos.numeroCartao = "Número de cartão inválido.";
      if (!form.nomeCartao.trim()) novos.nomeCartao = "Informe o nome impresso no cartão.";
      if (!/^\d{2}\/\d{2}$/.test(form.validade)) novos.validade = "Use o formato MM/AA.";
      if (!/^\d{3,4}$/.test(form.cvv)) novos.cvv = "CVV inválido.";
    }
    return novos;
  }

  async function aoEnviar(e) {
    e.preventDefault();

    const novos = validar();
    setErros(novos);
    if (Object.keys(novos).length > 0) return;

    setEnviando(true);
    setErroGeral("");

    try {
      // ajuste este objeto ao que o seu backend espera em /pedidos
      // (dados do cartão NÃO são enviados: em um sistema real isso fica com o gateway de pagamento)
      const resposta = await criarPedido({
        itens: itens.map((i) => ({
          produtoId: i.produto.id,
          quantidade: i.quantidade,
          cor: i.cor,
          armazenamento: i.armazenamento,
        })),
        endereco: { cep: form.cep, endereco: form.endereco, cidade: form.cidade },
        formaPagamento: forma,
        total,
      });

      // guarda uma cópia do pedido para a tela de confirmação, porque o carrinho vai ser esvaziado
      const pedidoConfirmado = {
        id: resposta?.id,
        itens,
        total,
        formaPagamento: forma,
        endereco: { cep: form.cep, endereco: form.endereco, cidade: form.cidade },
      };
      navigate(ROTAS.confirmacao, { state: { pedido: pedidoConfirmado }, replace: true });
      limpar(); // esvazia o carrinho
    } catch {
      setErroGeral("Não foi possível finalizar o pedido. Tente novamente.");
    } finally {
      setEnviando(false);
    }
  }

   // 1) nada no carrinho: não há o que pagar
  if (itens.length === 0) {
    return (
      <section className="pagamento-ok">
        <h1>Seu carrinho está vazio</h1>
        <Link to={ROTAS.catalogo} className="botao botao--primario">
          Ver catálogo
        </Link>
      </section>
    );
  }




      
  // 1) pedido criado: tela de confirmação (precisa vir antes do teste do carrinho vazio)
  if (pedido) {
    return (
      <section className="pagamento-ok">
        <h1>Pedido realizado!</h1>
        {pedido.id && <p>Número do pedido: <strong>{pedido.id}</strong></p>}
        <p>Obrigado pela compra no EletroShop.</p>
        <Link to={ROTAS.catalogo} className="botao botao--primario">
          Voltar ao catálogo
        </Link>
      </section>
    );
  }

  // 2) nada no carrinho: não há o que pagar
  if (itens.length === 0) {
    return (
      <section className="pagamento-ok">
        <h1>Seu carrinho está vazio</h1>
        <Link to={ROTAS.catalogo} className="botao botao--primario">
          Ver catálogo
        </Link>
      </section>
    );
  }

  // 3) formulário de pagamento
  return (
    <form className="pagamento" onSubmit={aoEnviar} noValidate>
      <div className="pagamento__dados">
        {erroGeral && <p className="mensagem-erro">{erroGeral}</p>}

        <section className="pagamento__bloco cartao">
          <h2>Entrega</h2>
          <Campo label="CEP" name="cep" value={form.cep} onChange={aoDigitar} erro={erros.cep} />
          <Campo label="Endereço" name="endereco" value={form.endereco} onChange={aoDigitar} erro={erros.endereco} />
          <Campo label="Cidade" name="cidade" value={form.cidade} onChange={aoDigitar} erro={erros.cidade} />
        </section>

        <section className="pagamento__bloco cartao">
          <h2>Forma de pagamento</h2>

          <div className="pagamento__formas">
            {formas.map((opcao) => (
              <label
                key={opcao.valor}
                className={`pagamento__forma ${forma === opcao.valor ? "pagamento__forma--ativa" : ""}`}
              >
                <input
                  type="radio"
                  name="forma"
                  value={opcao.valor}
                  checked={forma === opcao.valor}
                  onChange={() => setForma(opcao.valor)}
                />
                {opcao.texto}
              </label>
            ))}
          </div>

          {forma === "cartao" && (
            <>
              <Campo label="Número do cartão" name="numeroCartao" inputMode="numeric" value={form.numeroCartao} onChange={aoDigitar} erro={erros.numeroCartao} />
              <Campo label="Nome no cartão" name="nomeCartao" value={form.nomeCartao} onChange={aoDigitar} erro={erros.nomeCartao} />
              <div className="pagamento__grade">
                <Campo label="Validade (MM/AA)" name="validade" placeholder="12/28" value={form.validade} onChange={aoDigitar} erro={erros.validade} />
                <Campo label="CVV" name="cvv" inputMode="numeric" value={form.cvv} onChange={aoDigitar} erro={erros.cvv} />
              </div>
            </>
          )}

          {forma === "pix" && (
            <p className="pagamento__aviso">O código Pix será exibido após a confirmação do pedido.</p>
          )}
          {forma === "boleto" && (
            <p className="pagamento__aviso">O boleto será gerado após a confirmação do pedido.</p>
          )}
        </section>
      </div>

      <ResumoPedido>
        <Button tipo="submit" disabled={enviando}>
          {enviando ? "Processando..." : "Finalizar pedido"}
        </Button>
        <Link to={ROTAS.carrinho} className="botao botao--secundario">
          Voltar ao carrinho
        </Link>
      </ResumoPedido>
    </form>
  );
}
