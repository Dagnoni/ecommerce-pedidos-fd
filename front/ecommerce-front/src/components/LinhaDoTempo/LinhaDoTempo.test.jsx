import { render, screen } from "@testing-library/react";
import LinhaDoTempo from "./LinhaDoTempo";

describe("LinhaDoTempo", () => {
  it("mostra as quatro etapas de um pedido pago e marca a atual", () => {
    render(<LinhaDoTempo situacao="PAGO" />);
    const etapas = screen.getAllByRole("listitem");
    expect(etapas.map((e) => e.textContent)).toEqual(["Pendente", "Pago", "Enviado", "Entregue"]);
    expect(screen.getByText("Pago").closest("li")).toHaveAttribute("aria-current", "step");
    expect(screen.getByText("Pendente").closest("li")).not.toHaveAttribute("aria-current");
  });

  it("mostra o cancelamento no lugar das etapas seguintes", () => {
    render(<LinhaDoTempo situacao="CANCELADO" />);
    expect(screen.getAllByRole("listitem").map((e) => e.textContent)).toEqual(["Pendente", "Cancelado"]);
    expect(screen.getByText("Cancelado").closest("li")).toHaveAttribute("aria-current", "step");
  });

  it("tem nome acessível", () => {
    render(<LinhaDoTempo situacao="ABERTO" />);
    expect(screen.getByRole("list", { name: "Situação do pedido" })).toBeInTheDocument();
  });
});
