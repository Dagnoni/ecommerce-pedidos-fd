import { createContext, useContext, useState } from "react";
import { login } from "../services/authService";
import { lerLocal, salvarLocal } from "../utils/armazenamento";

const CHAVE_SESSAO = "eletroshop:sessao";
const AuthContext = createContext();

export function AuthProvider({ children }) {
  // começa com a sessão salva, então recarregar a página não desloga
  const [usuario, setUsuario] = useState(() => lerLocal(CHAVE_SESSAO, null));

  async function entrar(email, senha) {
    const resposta = await login(email, senha);
    const dados = resposta.usuario ?? resposta;

    const sessao = {
      token: resposta.token,
      nome: dados.nome,
      email: dados.email,
      // ajuste se o seu backend chamar de outro jeito (role, tipo...)
      perfil: String(dados.perfil ?? dados.role ?? "CLIENTE").toUpperCase(),
    };

    salvarLocal(CHAVE_SESSAO, sessao);
    setUsuario(sessao);
    return sessao;
  }

  function sair() {
    localStorage.removeItem(CHAVE_SESSAO);
    setUsuario(null);
  }

  return (
    <AuthContext.Provider value={{ usuario, isAdmin: usuario?.perfil === "ADMIN", entrar, sair }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  return useContext(AuthContext);
}
