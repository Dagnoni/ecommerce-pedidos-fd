import { useCarrinho } from "../../context/CarrinhoContext";
import { formatarPreco } from "../../utils/formatarPreco";
import "./ResumoPedido.css";

// Caixa com subtotal, frete e total. O que vier dentro (children) aparece embaixo: o botão.
export default function ResumoPedido({ children }) {
  const { subtotal, frete, total } = useCarrinho();

  return (
    <aside className="resumo cartao">
      <h2>Resumo do pedido</h2>

      <div className="resumo__linha">
        <span>Subtotal</span>
        <span>{formatarPreco(subtotal)}</span>
      </div>
      <div className="resumo__linha">
        <span>Frete</span>
        <span>{formatarPreco(frete)}</span>
      </div>
      <div className="resumo__linha resumo__linha--total">
        <span>Total</span>
        <span>{formatarPreco(total)}</span>
      </div>

      {children}
    </aside>
  );
}
