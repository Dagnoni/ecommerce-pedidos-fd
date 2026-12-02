import { useCarrinho } from "../../context/CarrinhoContext";
import { USAR_MOCK } from "../../services/config";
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
        <span>{USAR_MOCK ? formatarPreco(frete) : "Não calculado"}</span>
      </div>
      <div className="resumo__linha resumo__linha--total">
        <span>{USAR_MOCK ? "Total" : "Total estimado (sem frete)"}</span>
        <span>{formatarPreco(total)}</span>
      </div>

      {children}
    </aside>
  );
}
