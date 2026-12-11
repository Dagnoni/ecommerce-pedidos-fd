import { useState } from "react";
import { useLoaderData, useSearchParams } from "react-router-dom";
import { formatarPreco } from "../utils/formatarPreco";
import ProdutoCard from "../components/ProdutoCard/ProdutoCard";
import "./Catalogo.css";

// "Café" e "cafe" devem ser a mesma busca: tira acentos e ignora maiúsculas
const normalizar = (texto) =>
  texto.normalize("NFD").replace(/[\u0300-\u036f]/g, "").toLowerCase().trim();

export default function Catalogo() {
  const produtos = useLoaderData();
  const [ordem, setOrdem] = useState("padrao");
  const [precoLimite, setPrecoLimite] = useState(null);
  const [params, setParams] = useSearchParams();
  const categoriaAtiva = params.get("categoria");
  const busca = params.get("busca") ?? "";

  // troca só um parâmetro da URL e preserva os outros (categoria e busca convivem)
  function alterarParam(nome, valor) {
    const novos = new URLSearchParams(params);
    if (valor) novos.set(nome, valor);
    else novos.delete(nome);
    // replace: digitar não enche o histórico do navegador
    setParams(novos, { replace: nome === "busca" });
  }

  // tudo abaixo é calculado a partir da lista: produto novo = tudo se ajusta
  const categorias = [...new Set(produtos.map((p) => p.categoria))];
  const precoMaximo = produtos.length ? Math.max(...produtos.map((p) => p.preco)) : 0;
  const limite = precoLimite ?? precoMaximo;

  let lista = produtos.filter((p) => p.preco <= limite);
  if (categoriaAtiva) {
    lista = lista.filter((p) => p.categoria === categoriaAtiva);
  }
  if (busca.trim()) {
    const termo = normalizar(busca);
    lista = lista.filter((p) => normalizar(p.nome).includes(termo));
  }

  if (ordem === "menor") lista.sort((a, b) => a.preco - b.preco);
  if (ordem === "maior") lista.sort((a, b) => b.preco - a.preco);
  if (ordem === "nome") lista.sort((a, b) => a.nome.localeCompare(b.nome));

  return (
    <section className="catalogo">
      <aside className="catalogo__filtros cartao">
        <label htmlFor="busca-nome" className="catalogo__rotulo">Buscar por nome</label>
        <input
          id="busca-nome"
          type="search"
          className="catalogo__busca"
          placeholder="Ex.: fone"
          value={busca}
          onChange={(e) => alterarParam("busca", e.target.value)}
        />

        <h2>Categorias</h2>

        <button
          className={!categoriaAtiva ? "catalogo__categoria catalogo__categoria--ativa" : "catalogo__categoria"}
          onClick={() => alterarParam("categoria", null)}
        >
          Todas
        </button>

        {categorias.map((categoria) => (
          <button
            key={categoria}
            className={categoria === categoriaAtiva ? "catalogo__categoria catalogo__categoria--ativa" : "catalogo__categoria"}
            onClick={() => alterarParam("categoria", categoria)}
          >
            {categoria}
          </button>
        ))}

        <h2>Faixa de preço</h2>
        <input
          type="range"
          min="0"
          max={precoMaximo}
          value={limite}
          onChange={(e) => setPrecoLimite(Number(e.target.value))}
        />
        <p className="catalogo__preco">Até {formatarPreco(limite)}</p>
      </aside>

      <div>
        <div className="catalogo__topo">
          <div>
            <h1>Catálogo</h1>
            <p>{lista.length} produtos disponíveis</p>
          </div>

          <select value={ordem} onChange={(e) => setOrdem(e.target.value)}>
            <option value="padrao">Ordenar</option>
            <option value="menor">Menor preço</option>
            <option value="maior">Maior preço</option>
            <option value="nome">Nome (A-Z)</option>
          </select>
        </div>

        {lista.length === 0 ? (
          <p role="status">Nenhum produto encontrado. Tente outro nome ou limpe os filtros.</p>
        ) : (
          <div className="catalogo__grade">
            {lista.map((produto) => (
              <ProdutoCard key={produto.id} produto={produto} />
            ))}
          </div>
        )}
      </div>
    </section>
  );
}