// Mesmo limite do painel admin: 5 unidades ou menos é estoque baixo.
export const LIMITE_ESTOQUE_BAIXO = 5;

// Descreve o estoque para o detalhe do produto.
// Devolve null quando o estoque é desconhecido (ex.: dados de demonstração sem o campo).
export function descreverEstoque(estoque) {
  if (estoque == null || !Number.isFinite(Number(estoque))) return null;

  const unidades = Math.max(0, Math.floor(Number(estoque)));
  if (unidades === 0) return { nivel: "esgotado", texto: "Esgotado", disponivel: false };
  if (unidades === 1) return { nivel: "baixo", texto: "Última unidade", disponivel: true };
  if (unidades <= LIMITE_ESTOQUE_BAIXO) {
    return { nivel: "baixo", texto: `Últimas ${unidades} unidades`, disponivel: true };
  }
  return { nivel: "ok", texto: `Em estoque (${unidades} unidades)`, disponivel: true };
}
