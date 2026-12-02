// Mensagens criadas por nós (ex.: "Estoque insuficiente...") aparecem como estão.
// Erros técnicos do api.js ("Erro 500 em /pedidos") são trocados por uma frase amigável.
export function mensagemDeErro(erro, padrao) {
  const texto = erro?.message ?? "";
  return texto && !texto.startsWith("Erro ") && !texto.includes("fetch") ? texto : padrao;
}
