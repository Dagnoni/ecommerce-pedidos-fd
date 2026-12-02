import { Link } from "react-router-dom";
import { ROTAS, rotaProduto } from "../routes/paths";
import { useCarrinho } from "../context/CarrinhoContext";
import { formatarPreco } from "../utils/formatarPreco";
import ResumoPedido from "../components/ResumoPedido/ResumoPedido";
import "./Carrinho.css";

export default function Carrinho() {
  const { itens, alterarQuantidade, remover, disponivel } = useCarrinho();

  // carrinho vazio: mostra um aviso e um link para o catálogo
  if (itens.length === 0) {
    return (
      <section className="carrinho-vazio">
        <h1>Seu carrinho está vazio</h1>
        <p>Escolha produtos no catálogo para começar.</p>
        <Link to={ROTAS.catalogo} className="botao botao--primario">
          Ver catálogo
        </Link>
      </section>
    );
  }

  return (
    <section className="carrinho">
      <div className="carrinho__lista">
        <h1>Carrinho</h1>

        {itens.map((item) => (
          <article key={item.chave} className="carrinho__item cartao">
            <div className="carrinho__imagem">
              {item.produto.imagem && <img src={item.produto.imagem} alt={item.produto.nome} />}
            </div>

            <div className="carrinho__info">
              <Link to={rotaProduto(item.produto.id)}>
                <h3>{item.produto.nome}</h3>
              </Link>
              <span>{[item.armazenamento, item.cor].filter(Boolean).join(" · ")}</span>
              <strong>{formatarPreco(item.produto.preco)}</strong>
            </div>

            <div className="carrinho__quantidade">
              <button
                aria-label="Diminuir quantidade"
                onClick={() => alterarQuantidade(item.chave, item.quantidade - 1)}
              >
                −
              </button>
              <span>{item.quantidade}</span>
              <button
                aria-label="Aumentar quantidade"
                disabled={!disponivel(item.produto)}
                onClick={() => alterarQuantidade(item.chave, item.quantidade + 1)}
              >
                +
              </button>
            </div>

            <button className="carrinho__remover" onClick={() => remover(item.chave)}>
              Remover
            </button>
          </article>
        ))}
      </div>

      <ResumoPedido>
        <Link to={ROTAS.pagamento} className="botao botao--primario">
          Ir para o pagamento
        </Link>
        <Link to={ROTAS.catalogo} className="botao botao--secundario">
          Continuar comprando
        </Link>
      </ResumoPedido>
    </section>
  );
}
