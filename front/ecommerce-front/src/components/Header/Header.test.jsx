import { render, screen } from "@testing-library/react";
import { MemoryRouter } from "react-router-dom";

vi.mock("../../context/authStore", () => ({ useAuth: vi.fn() }));

import { useAuth } from "../../context/authStore";
import Header from "./Header";

const abrir = (usuario) => {
  vi.mocked(useAuth).mockReturnValue({ usuario, sair: vi.fn() });
  render(
    <MemoryRouter>
      <Header />
    </MemoryRouter>,
  );
};

beforeEach(() => {
  vi.mocked(useAuth).mockReset();
});

describe("Header", () => {
  it("visitante vê Cadastro e Entrar, sem Pedidos", () => {
    abrir(null);
    expect(screen.getByRole("link", { name: "Entrar" })).toBeInTheDocument();
    expect(screen.queryByRole("link", { name: "Pedidos" })).not.toBeInTheDocument();
  });

  it("cliente logado vê Pedidos e Sair, sem acesso admin", () => {
    abrir({ nome: "Ana", perfil: "CLIENTE" });
    expect(screen.getByRole("link", { name: "Pedidos" })).toHaveAttribute("href", "/pedidos");
    expect(screen.getByRole("button", { name: "Sair" })).toBeInTheDocument();
    expect(screen.queryByRole("link", { name: "Acesso admin" })).not.toBeInTheDocument();
  });

  it("administrador também vê o acesso admin", () => {
    abrir({ nome: "Admin", perfil: "ADMIN" });
    expect(screen.getByRole("link", { name: "Acesso admin" })).toBeInTheDocument();
  });
});
