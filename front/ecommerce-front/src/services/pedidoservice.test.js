
vi.mock("./api", () => ({ api: vi.fn() }));

import { api } from "./api";
import { buscarPedido, criarPedido, listarPedidos, montarPedido } from "./pedidoservice";

beforeEach(() => {
  vi.mocked(api).mockReset();
});

describe("listarPedidos", () => {
  it("chama GET /pedidos", async () => {
    vi.mocked(api).mockResolvedValue([{ id: 1 }]);
    expect(await listarPedidos()).toEqual([{ id: 1 }]);
    expect(api).toHaveBeenCalledWith("/pedidos");
  });
});

describe("buscarPedido", () => {
  it("devolve o pedido encontrado", async () => {
    vi.mocked(api).mockResolvedValue({ id: 7 });
    expect(await buscarPedido(7)).toEqual({ id: 7 });
    expect(api).toHaveBeenCalledWith("/pedidos/7");
  });

  it.each([404, 400])("devolve undefined quando o back responde %i", async (status) => {
    vi.mocked(api).mockImplementation(() => Promise.reject(Object.assign(new Error("x"), { status })));
    expect(await buscarPedido(99)).toBeUndefined();
  });

  it("repassa os demais erros", async () => {
    const erro = Object.assign(new Error("proibido"), { status: 403 });
    vi.mocked(api).mockImplementation(() => Promise.reject(erro));
    await expect(buscarPedido(1)).rejects.toBe(erro);
  });
});

describe("montarPedido / criarPedido", () => {
  it("soma as variações do mesmo produto e converte a forma de pagamento", () => {
    const itens = [
      { produto: { id: 1 }, quantidade: 1 },
      { produto: { id: 1 }, quantidade: 2 },
      { produto: { id: 2 }, quantidade: 1 },
    ];
    expect(montarPedido({ itens, forma: "cartao" })).toEqual({
      itens: [
        { produtoId: 1, quantidade: 3 },
        { produtoId: 2, quantidade: 1 },
      ],
      formaPagamento: "CARTAO_CREDITO",
    });
  });

  it("envia o pedido por POST", async () => {
    vi.mocked(api).mockResolvedValue({ id: 1 });
    await criarPedido({ itens: [] });
    expect(api).toHaveBeenCalledWith("/pedidos", { method: "POST", body: JSON.stringify({ itens: [] }) });
  });
});
