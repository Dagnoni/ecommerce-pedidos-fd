import { useCallback } from "react";
import { Link, useParams } from "react-router-dom";
import { useCarregar } from "../hooks/useCarregar";
import { buscarPedido } from "../services/pedidoservice";
import { ROTAS } from "../routes/paths";
import { formatarPreco } from "../utils/formatarPreco";
import SeloSituacao from "../components/SeloSituacao/SeloSituacao";
import LinhaDoTempo from "../components/LinhaDoTempo/LinhaDoTempo";

export default function PedidoDetalhe() {
  const { id } = useParams();
  const carregar = useCallback(() => buscarPedido(id), [id]);
  const { dados: pedido, erro, carregando } = useCarregar(carregar);

  if (carregando) return <p role="status">Carregando pedido...</p>;

  if (erro) {
    return (
      <section>
        <h1>Pedido</h1>
        <p className="mensagem-erro" role="alert">{erro.message}</p>
        <Link to={ROTAS.pedidos}>Voltar aos pedidos</Link>
      </section>
    );
  }

  if (!pedido) {
    return (
      <section>
        <h1>Pedido não encontrado</h1>
        <Link to={ROTAS.pedidos} className="botao botao--primario">Voltar aos pedidos</Link>
      </section>
    );
  }

  const subtotal = pedido.itens.reduce((soma, i) => soma + i.precoUnitario * i.quantidade, 0);

  return (
    <section style={{ display: "grid", gap: 16 }}>
      <div>
        <Link to={ROTAS.pedidos}>← Voltar aos pedidos</Link>
        <h1>Pedido #{pedido.id}</h1>
        <p>{pedido.numero} · <SeloSituacao situacao={pedido.situacao} /></p>
      </div>

      <div className="cartao">
        <h2>Acompanhamento</h2>
        <LinhaDoTempo situacao={pedido.situacao} />
      </div>

      <div className="cartao">
        <h2>Itens</h2>
        <div className="tabela-rolagem">
          <table className="tabela">
            <thead>
              <tr>
                <th scope="col">Produto</th>
                <th scope="col">Quantidade</th>
                <th scope="col">Preço unitário</th>
                <th scope="col">Subtotal</th>
              </tr>
            </thead>
            <tbody>
              {pedido.itens.map((item) => (
                <tr key={item.produtoId}>
                  <td>{item.nome}</td>
                  <td>{item.quantidade}</td>
                  <td>{formatarPreco(item.precoUnitario)}</td>
                  <td>{formatarPreco(item.precoUnitario * item.quantidade)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        <p>Produtos: {formatarPreco(subtotal)}</p>
        <p>Frete: {formatarPreco(pedido.frete)}</p>
        <p><strong>Total: {formatarPreco(pedido.total)}</strong></p>
      </div>
    </section>
  );
}
