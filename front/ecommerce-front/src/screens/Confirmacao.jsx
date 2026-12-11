import { Link, useLocation } from "react-router-dom";
import { ROTAS, rotaPedido } from "../routes/paths";
import { formatarPreco } from "../utils/formatarPreco";
import "./Confirmacao.css";

const nomesForma = {
  cartao: "Cartão de crédito",
  pix: "Pix",
  boleto: "Boleto",
};

const avisosSituacao = {
  PAGO: "Pagamento aprovado na simulação.",
  ABERTO: "Pagamento simulado pendente.",
};

export default function Confirmacao() {
  // o Pagamento envia o pedido pelo "state" da navegação
  const { state } = useLocation();
  const pedido = state?.pedido;

  // abriu /confirmacao direto (ou recarregou a página): não há pedido para mostrar
  if (!pedido) {
    return (
      <section className="confirmacao confirmacao--vazia">
        <h1>Nenhum pedido para mostrar</h1>
        <Link to={ROTAS.catalogo} className="botao botao--primario">
          Ver catálogo
        </Link>
      </section>
    );
  }

  return (
    <section className="confirmacao">
      <div className="confirmacao__topo">
        <span className="confirmacao__icone">✓</span>
        <h1>Pedido realizado!</h1>
        {pedido.id && (
          <p>
            Número do pedido: <strong>#{pedido.id}</strong>
          </p>
        )}
        <p className="confirmacao__sub">Obrigado pela compra no EletroShop.</p>
      </div>

      <div className="confirmacao__bloco cartao">
        <h2>Itens</h2>
        {pedido.itens.map((item) => (
          <div key={item.chave} className="confirmacao__item">
            <div>
              <strong>{item.produto.nome}</strong>
              <span>{[item.armazenamento, item.cor].filter(Boolean).join(" · ")}</span>
            </div>
            <span>
              {item.quantidade} × {formatarPreco(item.produto.preco)}
            </span>
          </div>
        ))}

        <div className="confirmacao__total">
          <span>Total (com frete)</span>
          <span>{formatarPreco(pedido.total)}</span>
        </div>
      </div>

      <div className="confirmacao__bloco cartao">
        <h2>Entrega</h2>
        <p>{pedido.endereco.endereco}</p>
        <p>
          {pedido.endereco.cidade} · CEP {pedido.endereco.cep}
        </p>
      </div>

      <div className="confirmacao__bloco cartao">
        <h2>Pagamento</h2>
        <p>{nomesForma[pedido.formaPagamento]}</p>
        {avisosSituacao[pedido.situacao] && (
          <p className="confirmacao__aviso">{avisosSituacao[pedido.situacao]}</p>
        )}
      </div>

      <Link to={ROTAS.catalogo} className="botao botao--primario">
        Continuar comprando
      </Link>
      {pedido.id && (
        <Link to={rotaPedido(pedido.id)} className="botao botao--secundario">
          Acompanhar pedido
        </Link>
      )}
    </section>
  );
}
