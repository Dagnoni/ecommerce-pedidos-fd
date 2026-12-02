export function formatarPreco(valor) {
  if (valor == null || !Number.isFinite(Number(valor))) return "—";
  return new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" }).format(Number(valor));
}
