import { useState } from "react";
import { AuthContext } from "./authStore";

const CHAVE = "eletroshop:usuario";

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

  return (
    <AuthContext.Provider value={{ usuario, entrar, sair }}>
      {children}
    </AuthContext.Provider>
  );
}
