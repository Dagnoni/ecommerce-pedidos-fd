import { api } from "./api";
import { USAR_MOCK, ENDPOINTS } from "./config";
import { lerLocal, salvarLocal } from "../utils/armazenamento";

// Contas fictícias, apenas em modo demonstração. Não utilizar senhas reais.
const CHAVE = "eletroshop:usuarios";
const ADMIN_DEMO = { nome: "Administrador", email: "admin@eletroshop.com", senha: "admin123", perfil: "ADMIN" };
export const CREDENCIAIS_DEMO = { email: ADMIN_DEMO.email, senha: ADMIN_DEMO.senha };
const mesmoEmail = (a, b) => String(a).trim().toLowerCase() === String(b).trim().toLowerCase();
const usuarios = () => lerLocal(CHAVE, []);
async function hashDemo(senha, sal) {
  const bytes = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(`${sal}:${senha}`));
  return Array.from(new Uint8Array(bytes), (b) => b.toString(16).padStart(2, "0")).join("");
}
export async function login(email, senha) {
  if (!USAR_MOCK) return api(ENDPOINTS.login, { method: "POST", body: JSON.stringify({ email, senha }) });
  const usuario = [ADMIN_DEMO, ...usuarios()].find((u) => mesmoEmail(u.email, email));
  const valido = usuario && (usuario.hash ? usuario.hash === await hashDemo(senha, usuario.sal) : usuario.senha === senha);
  if (!valido) throw new Error("E-mail ou senha incorretos.");
  return { token: "token-de-demonstracao", usuario: { id: usuario.id, nome: usuario.nome, email: usuario.email, perfil: usuario.perfil } };
}
export async function cadastrar(dados) {
  if (!USAR_MOCK) return api(ENDPOINTS.clientes, { method: "POST", body: JSON.stringify(dados) });
  const lista = usuarios();
  if ([ADMIN_DEMO, ...lista].some((u) => mesmoEmail(u.email, dados.email))) throw new Error("Já existe uma conta com este e-mail.");
  const { senha, ...cliente } = dados;
  const sal = crypto.randomUUID();
  const hash = await hashDemo(senha, sal);
  const novo = { ...cliente, id: Date.now(), sal, hash, perfil: "CLIENTE" };
  salvarLocal(CHAVE, [...lista, novo]);
  return { id: novo.id, nome: novo.nome, email: novo.email };
}
