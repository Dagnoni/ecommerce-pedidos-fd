import { useCallback } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { useCarregar } from "../hooks/useCarregar";
import { listarPedidos } from "../services/pedidoservice";
import { rotaPedido } from "../routes/paths";
import { SITUACOES } from "../utils/situacaoPedido";
import { formatarPreco } from "../utils/formatarPreco";
import SeloSituacao from "../components/SeloSituacao/SeloSituacao";

export default function Pedidos() {
  const carregar = useCallback(() => listarPedidos(), []);
  const { dados: pedidos, erro, carregando } = useCarregar(carregar);
  const [params, setParams] = useSearchParams();
  const filtro = params.get("situacao") ?? "";

  function aoFiltrar(e) {
    const valor = e.target.value;
    setParams(valor ? { situacao: valor } : {});
  }

  if (carregando) return <p role="status">Carregando pedidos...</p>;
  if (erro) {
    return (
      <section>
        <h1>Pedidos</h1>
        <p className="mensagem-erro" role="alert">{erro.message}</p>
      </section>
    );
  }

  const lista = filtro ? pedidos.filter((p) => p.situacao === filtro) : pedidos;

  return (
    <section>
      <h1>Pedidos</h1>

      <div className="campo" style={{ maxWidth: 240, margin: "16px 0" }}>
        <label htmlFor="filtro-situacao">Filtrar por situação</label>
        <select id="filtro-situacao" value={filtro} onChange={aoFiltrar}>
          <option value="">Todas</option>
          {SITUACOES.map((s) => (
            <option key={s.valor} value={s.valor}>{s.rotulo}</option>
          ))}
        </select>
      </div>

      {lista.length === 0 ? (
        <p>{filtro ? "Nenhum pedido com essa situação." : "Você ainda não fez nenhum pedido."}</p>
      ) : (
        <div className="tabela-rolagem cartao">
          <table className="tabela">
            <caption className="sr-only">Lista de pedidos</caption>
            <thead>
              <tr>
                <th scope="col">Pedido</th>
                <th scope="col">Itens</th>
                <th scope="col">Total</th>
                <th scope="col">Situação</th>
                <th scope="col"><span className="sr-only">Ações</span></th>
              </tr>
            </thead>
            <tbody>
              {lista.map((pedido) => (
                <tr key={pedido.id}>
                  <td>#{pedido.id}</td>
                  <td>{pedido.itens.length}</td>
                  <td>{formatarPreco(pedido.total)}</td>
                  <td><SeloSituacao situacao={pedido.situacao} /></td>
                  <td>
                    <Link to={rotaPedido(pedido.id)}>
                      Ver detalhes<span className="sr-only"> do pedido #{pedido.id}</span>
                    </Link>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  );
}
