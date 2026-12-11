import { renderHook, waitFor } from "@testing-library/react";
import { useCarregar } from "./useCarregar";

describe("useCarregar", () => {
  it("começa carregando e depois entrega os dados", async () => {
    const carregar = vi.fn().mockResolvedValue([1, 2]);
    const { result } = renderHook(() => useCarregar(carregar));

    expect(result.current.carregando).toBe(true);
    await waitFor(() => expect(result.current.carregando).toBe(false));
    expect(result.current.dados).toEqual([1, 2]);
    expect(result.current.erro).toBeNull();
  });

  it("entrega o erro quando a função falha", async () => {
    const falha = new Error("falhou");
    const carregar = vi.fn().mockImplementation(() => Promise.reject(falha));
    const { result } = renderHook(() => useCarregar(carregar));

    await waitFor(() => expect(result.current.carregando).toBe(false));
    expect(result.current.erro).toBe(falha);
    expect(result.current.dados).toBeNull();
  });

  it("busca de novo quando a função muda", async () => {
    const a = vi.fn().mockResolvedValue("a");
    const b = vi.fn().mockResolvedValue("b");
    const { result, rerender } = renderHook(({ fn }) => useCarregar(fn), { initialProps: { fn: a } });
    await waitFor(() => expect(result.current.dados).toBe("a"));

    rerender({ fn: b });
    expect(result.current.carregando).toBe(true);
    await waitFor(() => expect(result.current.dados).toBe("b"));
  });
});
