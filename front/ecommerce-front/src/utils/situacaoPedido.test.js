import { etapasDoPedido, rotuloSituacao } from "./situacaoPedido";

describe("rotuloSituacao", () => {
  it("traduz as situações conhecidas", () => {
    expect(rotuloSituacao("ABERTO")).toBe("Pendente");
    expect(rotuloSituacao("PAGO")).toBe("Pago");
    expect(rotuloSituacao("CANCELADO")).toBe("Cancelado");
  });

  it("devolve o valor original para situação desconhecida e traço quando vazio", () => {
    expect(rotuloSituacao("OUTRA")).toBe("OUTRA");
    expect(rotuloSituacao(undefined)).toBe("—");
  });
});

describe("etapasDoPedido", () => {
  const estados = (situacao) => etapasDoPedido(situacao).map((e) => e.estado);

  it("pedido aberto está na primeira etapa", () => {
    expect(estados("ABERTO")).toEqual(["atual", "futura", "futura", "futura"]);
  });

  it("pedido pago concluiu a primeira etapa e está na segunda", () => {
    expect(estados("PAGO")).toEqual(["concluida", "atual", "futura", "futura"]);
  });

  it("pedido cancelado mostra só o caminho até o cancelamento", () => {
    const etapas = etapasDoPedido("CANCELADO");
    expect(etapas.map((e) => e.rotulo)).toEqual(["Pendente", "Cancelado"]);
    expect(etapas[1]).toMatchObject({ estado: "atual", cancelada: true });
  });

  it("situação desconhecida cai na primeira etapa", () => {
    expect(estados("XYZ")[0]).toBe("atual");
  });
});
