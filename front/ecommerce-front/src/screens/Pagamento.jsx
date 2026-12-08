import { useState } from "react";

import { ROTAS } from "../routes/paths";
import { Link, useNavigate } from "react-router-dom";
import { useCarrinho } from "../context/carrinhoStore";
import { criarPedido, montarPedido } from "../services/pedidoservice";
import { useAuth } from "../context/authStore";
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
};

export default function Pagamento() {
  const navigate = useNavigate();
  const { itens, limpar } = useCarrinho();
  const { usuario } = useAuth();

  const [forma, setForma] = useState("cartao");
  const [form, setForm] = useState(formInicial);
  const [erros, setErros] = useState({});
  const [erroGeral, setErroGeral] = useState("");
  const [enviando, setEnviando] = useState(false);

  function aoDigitar(e) {
    const { name, value } = e.target;
    setForm((atual) => ({ ...atual, [name]: value }));
  }

  function validar() {
    const novos = {};
    if (!form.cep.trim()) novos.cep = "Informe o CEP.";
    if (!form.endereco.trim()) novos.endereco = "Informe o endereço.";
    if (!form.cidade.trim()) novos.cidade = "Informe a cidade.";

    return novos;
  }

  async function aoEnviar(e) {
    e.preventDefault();
    if (enviando) return;

    const novos = validar();
    setErros(novos);
    if (Object.keys(novos).length > 0) return;

    setEnviando(true);
    setErroGeral("");

    if (!usuario?.token) {
      setErroGeral("Não foi possível identificar o cliente. Entre na sua conta novamente.");
      setEnviando(false);
      return;
    }

    try {
      const resposta = await criarPedido(montarPedido({ itens, forma }));

      // guarda uma cópia do pedido para a tela de confirmação, porque o carrinho vai ser esvaziado
      // (endereço e cor/armazenamento aparecem só na confirmação; o back não guarda)
      const pedidoConfirmado = {
        id: resposta.numero ?? resposta.id,
        itens: itens.map((item) => ({
          ...item,
          produto: {
            ...item.produto,
            preco: resposta.itens.find((linha) => linha.produtoId === item.produto.id).precoUnitario,
          },
        })),
        total: resposta.total,
        situacao: resposta.situacao,
        formaPagamento: forma,
        endereco: { cep: form.cep, endereco: form.endereco, cidade: form.cidade },
      };
      navigate(ROTAS.confirmacao, { state: { pedido: pedidoConfirmado }, replace: true });
      limpar(); // esvazia o carrinho
    } catch (erro) {
      setErroGeral(erro.message || "Não foi possível finalizar o pedido. Tente novamente.");
    } finally {
      setEnviando(false);
    }
  }

  // nada no carrinho: não há o que pagar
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

  // formulário de pagamento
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
            <p className="pagamento__aviso">Cartão simulado. Nenhum dado de cartão é necessário.</p>
          )}

          {forma === "pix" && (
            <p className="pagamento__aviso">O Pix será aprovado na simulação.</p>
          )}
          {forma === "boleto" && (
            <p className="pagamento__aviso">O boleto simulado ficará pendente.</p>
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
