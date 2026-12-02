import { Link, useLocation } from "react-router-dom";
import { ROTAS } from "../routes/paths";
import { formatarPreco } from "../utils/formatarPreco";
import "./Confirmacao.css";
const nomes = { cartao: "Cartão de crédito", pix: "Pix", boleto: "Boleto" };
export default function Confirmacao() {
  const { state } = useLocation();
  const pedido = state?.pedido;
  if (!pedido) return <section className="confirmacao confirmacao--vazia"><h1>Nenhum pedido para mostrar</h1><Link to={ROTAS.catalogo} className="botao botao--primario">Ver catálogo</Link></section>;
  const pago = !pedido.mock && String(pedido.situacao).toUpperCase() === "PAGO";
  return <section className="confirmacao">
    <div className="confirmacao__topo"><span className="confirmacao__icone">{pedido.mock || pago ? "✓" : "i"}</span>
      <h1>{pedido.mock ? "Pedido simulado!" : pago ? "Pagamento aprovado!" : "Pedido registrado"}</h1>
      <p>Número do pedido: <strong>#{pedido.numero ?? pedido.id}</strong></p><p className="confirmacao__sub">{pedido.mock ? "Demonstração: nenhum pagamento foi realizado." : `Situação informada pelo servidor: ${pedido.situacao}`}</p></div>
    <div className="confirmacao__bloco cartao"><h2>Itens</h2>{pedido.itens.map((item) => <div key={item.chave} className="confirmacao__item"><div><strong>{item.produto.nome}</strong><span>{[item.armazenamento, item.cor].filter(Boolean).join(" · ")}</span></div><span>{item.quantidade} × {formatarPreco(item.produto.preco)}</span></div>)}
      <div className="confirmacao__total"><span>{pedido.mock ? "Total simulado" : "Total informado pela API"}</span><span>{formatarPreco(pedido.total)}</span></div></div>
    {pedido.endereco && <div className="confirmacao__bloco cartao"><h2>Entrega (simulada)</h2><p>{pedido.endereco.endereco}</p><p>{pedido.endereco.cidade} · CEP {pedido.endereco.cep}</p></div>}
    <div className="confirmacao__bloco cartao"><h2>Pagamento</h2><p>{nomes[pedido.formaPagamento]}</p>{!pedido.mock && !pago && <p className="confirmacao__aviso">O pedido foi registrado; aguarde a confirmação do servidor. Não há código de pagamento emitido por esta tela.</p>}</div>
    <Link to={ROTAS.catalogo} className="botao botao--primario">Continuar comprando</Link>
  </section>;
}
