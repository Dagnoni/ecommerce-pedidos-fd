import { API_URL, CHAVE_SESSAO } from "./config";

export class ErroApi extends Error {
  constructor(mensagem, status = 0) {
    super(mensagem);
    this.name = "ErroApi";
    this.status = status;
  }
}

export async function api(rota, opcoes = {}) {
  let sessao;
  try { sessao = JSON.parse(sessionStorage.getItem(CHAVE_SESSAO) || "null"); } catch { sessao = null; }
  const headers = new Headers(opcoes.headers);
  headers.set("Accept", "application/json");
  if (opcoes.body != null && !headers.has("Content-Type")) headers.set("Content-Type", "application/json");
  if (sessao?.token && !headers.has("Authorization")) headers.set("Authorization", `Bearer ${sessao.token}`);
  let resposta;
  try { resposta = await fetch(`${API_URL}${rota}`, { ...opcoes, headers }); }
  catch { throw new ErroApi("Não foi possível conectar à API. Verifique o servidor e a configuração."); }
  const texto = await resposta.text();
  let dados = null;
  if (texto) { try { dados = JSON.parse(texto); } catch { dados = null; } }
  if (!resposta.ok) {
    if (resposta.status === 401 && sessao?.token) {
      sessionStorage.removeItem(CHAVE_SESSAO);
      window.dispatchEvent(new Event("eletroshop:sessao-expirada"));
    }
    const mensagens = { 400: "Dados inválidos.", 401: "Credenciais inválidas ou sessão expirada.", 403: "Acesso não autorizado.", 404: `Rota ou recurso não encontrado: ${rota}.`, 409: "Conflito de dados ou estoque insuficiente.", 500: "Erro interno do servidor." };
    const mensagem = typeof dados?.message === "string" ? dados.message : typeof dados?.mensagem === "string" ? dados.mensagem : (mensagens[resposta.status] || `Erro HTTP ${resposta.status}.`);
    throw new ErroApi(mensagem, resposta.status);
  }
  if (texto && dados === null && texto.trim() !== "null") throw new ErroApi("A API retornou conteúdo que não é JSON.", resposta.status);
  return dados;
}
