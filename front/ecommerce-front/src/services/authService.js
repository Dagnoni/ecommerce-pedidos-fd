// authService.js
import { api } from "./api";
import { USAR_MOCK } from "./config";
import { lerLocal, salvarLocal } from "../utils/armazenamento";

// ATENÇÃO: o modo mock é só para desenvolvimento/demonstração.
// Aqui a senha fica no navegador. Com backend real, a senha nunca é guardada no front.
const CHAVE_USUARIOS = "eletroshop:usuarios";
const ADMIN_DEMO = {
  nome: "Administrador",
  email: "admin@eletroshop.com",
  senha: "admin123",
  perfil: "ADMIN",
};

export const CREDENCIAIS_DEMO = { email: ADMIN_DEMO.email, senha: ADMIN_DEMO.senha };

const todosUsuarios = () => [ADMIN_DEMO, ...lerLocal(CHAVE_USUARIOS, [])];
const mesmoEmail = (a, b) => a.trim().toLowerCase() === b.trim().toLowerCase();

// Resposta esperada do backend: { token, usuario: { nome, email, perfil } }
export async function login(email, senha) {
  if (USAR_MOCK) {
    const usuario = todosUsuarios().find((u) => mesmoEmail(u.email, email) && u.senha === senha);
    if (!usuario) throw new Error("E-mail ou senha incorretos.");
    return {
      token: "token-de-demonstracao",
      usuario: { nome: usuario.nome, email: usuario.email, perfil: usuario.perfil },
    };
  }
  return api("/login", { method: "POST", body: JSON.stringify({ email, senha }) });
}

export async function cadastrar(dados) {
  if (USAR_MOCK) {
    if (todosUsuarios().some((u) => mesmoEmail(u.email, dados.email))) {
      throw new Error("Já existe uma conta com este e-mail.");
    }
    salvarLocal(CHAVE_USUARIOS, [...lerLocal(CHAVE_USUARIOS, []), { ...dados, perfil: "CLIENTE" }]);
    return { nome: dados.nome, email: dados.email };
  }
  return api("/clientes", { method: "POST", body: JSON.stringify(dados) });
}
//return api