// Leitura e escrita no localStorage sem quebrar a tela se algo falhar.
export function lerLocal(chave, padrao) {
  try {
    const texto = localStorage.getItem(chave);
    return texto ? JSON.parse(texto) : padrao;
  } catch {
    return padrao;
  }
}

export function salvarLocal(chave, valor) {
  try {
    localStorage.setItem(chave, JSON.stringify(valor));
  } catch {
    throw new Error("Não foi possível salvar: o armazenamento do navegador está cheio.");
  }
}
