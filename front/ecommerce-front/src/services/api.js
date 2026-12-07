const API_URL = import.meta.env.VITE_API_URL || "http://localhost:8080";

// Lê a mensagem de erro enviada pelo back (JSON com "mensagem"/"message"/"erro", ou texto puro).
async function lerMensagemDeErro(resposta) {
  try {
    const texto = await resposta.text();
    if (!texto) return null;
    try {
      const corpo = JSON.parse(texto);
      return corpo.mensagem || corpo.message || corpo.erro || corpo.error || null;
    } catch {
      return texto;
    }
  } catch {
    return null;
  }
}

export async function api(rota, opcoes = {}) {
  let resposta;
  try {
    resposta = await fetch(`${API_URL}${rota}`, {
      headers: { "Content-Type": "application/json" },
      ...opcoes,
    });
  } catch {
    throw new Error("Não foi possível conectar ao servidor. Tente novamente mais tarde.");
  }

  if (!resposta.ok) {
    const mensagem = await lerMensagemDeErro(resposta);
    const erro = new Error(mensagem || `Erro ${resposta.status} em ${rota}`);
    erro.status = resposta.status;
    throw erro;
  }

  // respostas sem corpo (204) não têm JSON para ler
  if (resposta.status === 204) return null;
  return resposta.json();
}
