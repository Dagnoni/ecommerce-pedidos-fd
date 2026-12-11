import { useEffect, useState } from "react";

// Roda uma função assíncrona e devolve { dados, erro, carregando }.
// `carregar` precisa ser estável (use useCallback): quando ela muda, os dados são buscados de novo.
export function useCarregar(carregar) {
  const [estado, setEstado] = useState({ origem: null, dados: null, erro: null });

  useEffect(() => {
    let ativo = true;
    carregar().then(
      (dados) => ativo && setEstado({ origem: carregar, dados, erro: null }),
      (erro) => ativo && setEstado({ origem: carregar, dados: null, erro }),
    );
    return () => {
      ativo = false;
    };
  }, [carregar]);

  return {
    dados: estado.dados,
    erro: estado.erro,
    carregando: estado.origem !== carregar,
  };
}
