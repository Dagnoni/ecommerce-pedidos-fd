import { lerLocal } from "../utils/armazenamento";



const API_URL = import.meta.env.VITE_API_URL || "http://localhost:8080";

export async function api(rota, opcoes = {}) {
  const sessao = lerLocal("eletroshop:sessao", null);

  const resposta = await fetch(`${API_URL}${rota}`, {
     ...opcoes,
    headers: {
      "Content-Type": "application/json",
      // se o usuário estiver logado, manda o token (o backend deve conferir o perfil ADMIN nas rotas de admin)
      ...(sessao?.token ? { Authorization: `Bearer ${sessao.token}` } : {}),
      ...opcoes.headers,
    },

  });

  if (!resposta.ok) {
    throw new Error(`Erro ${resposta.status} em ${rota}`);
  }
  // DELETE e alguns POST respondem sem corpo (204): não dá para chamar .json() nesses casos
  const texto = await resposta.text();
  return texto ? JSON.parse(texto) : null;
}

 