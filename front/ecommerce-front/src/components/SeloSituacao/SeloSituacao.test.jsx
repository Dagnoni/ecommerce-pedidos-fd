import { render, screen } from "@testing-library/react";
import SeloSituacao from "./SeloSituacao";

describe("SeloSituacao", () => {
  it("mostra o rótulo da situação", () => {
    render(<SeloSituacao situacao="ABERTO" />);
    expect(screen.getByText("Pendente")).toHaveClass("selo");
  });

  it("usa o estilo de alerta no pedido cancelado", () => {
    render(<SeloSituacao situacao="CANCELADO" />);
    expect(screen.getByText("Cancelado")).toHaveClass("selo--alerta");
  });
});
