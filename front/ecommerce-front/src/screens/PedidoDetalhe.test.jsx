import { render, screen } from "@testing-library/react";
import { MemoryRouter, Route, Routes } from "react-router-dom";

vi.mock("../services/pedidoservice", () => ({ buscarPedido: vi.fn() }));

import { buscarPedido } from "../services/pedidoservice";
import PedidoDetalhe from "./PedidoDetalhe";

const pedido = {
  id: 7,
  numero: "PED-7",
  frete: 15,
  total: 215,
  situacao: "PAGO",
  itens: [{ produtoId: 1, nome: "Fone", quantidade: 2, precoUnitario: 100 }],
};

const abrir = (id = "7") =>
  render(
    <MemoryRouter initialEntries={[`/pedido/${id}`]}>
      <Routes>
        <Route path="/pedido/:id" element={<PedidoDetalhe />} />
      </Routes>
    </MemoryRouter>,
  );

beforeEach(() => {
  vi.mocked(buscarPedido).mockReset();
});

describe("PedidoDetalhe", () => {
  it("mostra itens, totais e linha do tempo", async () => {
    vi.mocked(buscarPedido).mockResolvedValue(pedido);
    abrir();

    expect(screen.getByRole("status")).toHaveTextContent("Carregando pedido");
    expect(await screen.findByRole("heading", { name: "Pedido #7" })).toBeInTheDocument();
    expect(buscarPedido).toHaveBeenCalledWith("7");
    expect(screen.getByText("Fone")).toBeInTheDocument();
    expect(screen.getByText(/Total:/)).toHaveTextContent("215,00");
    expect(screen.getByText(/Frete:/)).toHaveTextContent("15,00");
    expect(screen.getByRole("list", { name: "Situação do pedido" })).toBeInTheDocument();
  });

  it("avisa quando o pedido não existe", async () => {
    vi.mocked(buscarPedido).mockResolvedValue(undefined);
    abrir("999");
    expect(await screen.findByRole("heading", { name: "Pedido não encontrado" })).toBeInTheDocument();
    expect(screen.getByRole("link", { name: "Voltar aos pedidos" })).toHaveAttribute("href", "/pedidos");
  });

  it("mostra o erro da API", async () => {
    vi.mocked(buscarPedido).mockImplementation(() => Promise.reject(new Error("Acesso negado")));
    abrir();
    expect(await screen.findByRole("alert")).toHaveTextContent("Acesso negado");
  });
});
