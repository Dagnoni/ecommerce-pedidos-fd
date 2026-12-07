import { useEffect, useState } from "react";
import { AuthContext } from "./authStore";
import { CHAVE_USUARIO as CHAVE, EVENTO_SESSAO_EXPIRADA } from "../services/sessao";

function lerUsuarioSalvo() {
  try {
    return JSON.parse(localStorage.getItem(CHAVE));
  } catch {
    return null;
  }
}

// Guarda quem está logado (e mantém ao recarregar a página).
export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(lerUsuarioSalvo);

  function entrar(dados) {
    localStorage.setItem(CHAVE, JSON.stringify(dados));
    setUsuario(dados);
  }

  function sair() {
    localStorage.removeItem(CHAVE);
    setUsuario(null);
  }

  useEffect(() => {
    function aoExpirar() {
      localStorage.removeItem(CHAVE);
      setUsuario(null);
    }
    window.addEventListener(EVENTO_SESSAO_EXPIRADA, aoExpirar);
    return () => window.removeEventListener(EVENTO_SESSAO_EXPIRADA, aoExpirar);
  }, []);

  return (
    <AuthContext.Provider value={{ usuario, entrar, sair }}>
      {children}
    </AuthContext.Provider>
  );
}
