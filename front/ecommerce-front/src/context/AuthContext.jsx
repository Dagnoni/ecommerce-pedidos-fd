import { createContext, useContext, useEffect, useState } from "react";
import { login } from "../services/authService";
import { CHAVE_SESSAO, USAR_MOCK } from "../services/config";
const AuthContext = createContext();
function sessaoInicial() { try { return JSON.parse(sessionStorage.getItem(CHAVE_SESSAO) || "null"); } catch { return null; } }
export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(sessaoInicial);
  useEffect(() => {
    const expirar = () => setUsuario(null);
    window.addEventListener("eletroshop:sessao-expirada", expirar);
    return () => window.removeEventListener("eletroshop:sessao-expirada", expirar);
  }, []);
  async function entrar(email, senha) {
    const resposta = await login(email, senha);
    const dados = resposta?.usuario ?? resposta;
    if (!dados?.nome || !resposta?.token) throw new Error("A API de login não retornou uma sessão válida.");
    const sessao = { token: resposta.token, id: dados.id ?? dados.clienteId, nome: dados.nome,
      email: dados.email ?? email, perfil: String(dados.perfil ?? dados.role ?? "CLIENTE").toUpperCase() };
    if (!USAR_MOCK && sessao.perfil === "CLIENTE" && !sessao.id) throw new Error("A API de login deve retornar o ID do cliente.");
    sessionStorage.setItem(CHAVE_SESSAO, JSON.stringify(sessao));
    setUsuario(sessao);
    return sessao;
  }
  function sair() { sessionStorage.removeItem(CHAVE_SESSAO); setUsuario(null); }
  return <AuthContext.Provider value={{ usuario, isAdmin: usuario?.perfil === "ADMIN", entrar, sair }}>{children}</AuthContext.Provider>;
}
export function useAuth() { return useContext(AuthContext); }
