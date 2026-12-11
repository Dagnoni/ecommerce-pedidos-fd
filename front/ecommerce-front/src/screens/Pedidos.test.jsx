import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { MemoryRouter } from "react-router-dom";

vi.mock("../services/pedidoservice", () => ({ listarPedidos: vi.fn() }));

import { listarPedidos } from "../services/pedidoservice";
import Pedidos from "./Pedidos";

const pedidos = [
  { id: 1, numero: "A1", frete: 10, total: 110, situacao: "PAGO", itens: [{ produtoId: 1 }] },
  { id: 2, numero: "A2", frete: 0, total: 50, situacao: "ABERTO", itens: [{ produtoId: 1 }, { produtoId: 2 }] },
  { id: 3, numero: "A3", frete: 0, total: 20, situacao: "CANCELADO", itens: [{ produtoId: 3 }] },
];

const abrir = () =>
  render(
    <MemoryRouter>
      <Pedidos />
    </MemoryRouter>,
  );

beforeEach(() => {
  vi.mocked(listarPedidos).mockReset();
});

describe("Pedidos", () => {
  it("mostra o indicador de carregamento e depois a tabela", async () => {
    vi.mocked(listarPedidos).mockResolvedValue(pedidos);
    abrir();
    expect(screen.getByRole("status")).toHaveTextContent("Carregando pedidos");
    expect(await screen.findByRole("table")).toBeInTheDocument();
    expect(screen.getAllByRole("row")).toHaveLength(4); // cabeçalho + 3 pedidos
  });

  it("filtra pela situação", async () => {
    vi.mocked(listarPedidos).mockResolvedValue(pedidos);
    abrir();
    await screen.findByRole("table");

    await userEvent.selectOptions(screen.getByLabelText("Filtrar por situação"), "PAGO");

    expect(screen.getAllByRole("row")).toHaveLength(2);
    expect(screen.getByText("#1")).toBeInTheDocument();
    expect(screen.queryByText("#2")).not.toBeInTheDocument();
  });

  it("avisa quando o filtro não encontra nada", async () => {
    vi.mocked(listarPedidos).mockResolvedValue([pedidos[0]]);
    abrir();
    await screen.findByRole("table");

    await userEvent.selectOptions(screen.getByLabelText("Filtrar por situação"), "CANCELADO");

    expect(screen.getByText("Nenhum pedido com essa situação.")).toBeInTheDocument();
  });

  it("avisa quando não há pedidos", async () => {
    vi.mocked(listarPedidos).mockResolvedValue([]);
    abrir();
    expect(await screen.findByText("Você ainda não fez nenhum pedido.")).toBeInTheDocument();
  });

  it("liga cada pedido à sua página de detalhes", async () => {
    vi.mocked(listarPedidos).mockResolvedValue(pedidos);
    abrir();
    const link = await screen.findByRole("link", { name: /ver detalhes\s*do pedido #2/i });
    expect(link).toHaveAttribute("href", "/pedido/2");
  });

  it("mostra a mensagem de erro da API", async () => {
    vi.mocked(listarPedidos).mockImplementation(() => Promise.reject(new Error("Sem conexão")));
    abrir();
    await waitFor(() => expect(screen.getByRole("alert")).toHaveTextContent("Sem conexão"));
  });
});
