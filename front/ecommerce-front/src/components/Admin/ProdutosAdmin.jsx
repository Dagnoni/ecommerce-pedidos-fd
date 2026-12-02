import { useEffect, useState } from "react";
import { listarProdutos, criarProduto, removerProduto } from "../../services/produtoService";
import { USAR_MOCK } from "../../services/config";
import { formatarPreco } from "../../utils/formatarPreco";
import { lerImagem } from "../../utils/imagem";
import { mensagemDeErro } from "../../utils/erros";
import Campo from "../Campo/Campo";
import Button from "../Button/Button";
import "./ProdutosAdmin.css";

const formInicial = {
  codigo: "",
  nome: "",
  categoria: "",
  preco: "",
  estoque: "",
  descricaoCurta: "",
  descricao: "",
  cores: "",
  armazenamentos: "",
  imagem: "",
};

// "Preto, Prata" -> ["Preto", "Prata"]
const lista = (texto) => texto.split(",").map((t) => t.trim()).filter(Boolean);

export default function ProdutosAdmin() {
  const [produtos, setProdutos] = useState([]);
  const [form, setForm] = useState(formInicial);
  const [erros, setErros] = useState({});
  const [mensagem, setMensagem] = useState({ tipo: "", texto: "" });
  const [salvando, setSalvando] = useState(false);
  const [versaoArquivo, setVersaoArquivo] = useState(0); // troca a "key" do input de arquivo para limpá-lo

  async function carregar() {
    try {
      setProdutos(await listarProdutos());
    } catch (erro) {
      setMensagem({ tipo: "erro", texto: mensagemDeErro(erro, "Não foi possível carregar os produtos.") });
    }
  }

  useEffect(() => {
    carregar();
  }, []);

  const categorias = [...new Set(produtos.map((p) => p.categoria))];

  function aoDigitar(e) {
    const { name, value } = e.target;
    setForm((atual) => ({ ...atual, [name]: value }));
  }

  async function aoEscolherImagem(e) {
    const arquivo = e.target.files[0];
    if (!arquivo) return;
    try {
      const imagem = await lerImagem(arquivo);
      setForm((atual) => ({ ...atual, imagem }));
      setErros((atual) => ({ ...atual, imagem: "" }));
    } catch (erro) {
      setErros((atual) => ({ ...atual, imagem: erro.message }));
    }
  }

  function removerImagemEscolhida() {
    setForm((atual) => ({ ...atual, imagem: "" }));
    setVersaoArquivo((v) => v + 1);
  }

  function validar() {
    const novos = {};
    if (!form.nome.trim()) novos.nome = "Informe o nome.";
    if (USAR_MOCK && !form.categoria.trim()) novos.categoria = "Informe a categoria.";
    if (!USAR_MOCK && !form.codigo.trim()) novos.codigo = "Informe o código do produto.";
    if (!(Number(form.preco) > 0)) novos.preco = "Informe um preço maior que zero.";
    if (form.estoque === "" || !Number.isInteger(Number(form.estoque)) || Number(form.estoque) < 0) {
      novos.estoque = "Informe o estoque (número inteiro, 0 ou mais).";
    }
    return novos;
  }

  async function aoEnviar(e) {
    e.preventDefault();
    const novos = validar();
    setErros(novos);
    if (Object.keys(novos).length > 0) return;

    setSalvando(true);
    setMensagem({ tipo: "", texto: "" });
    try {
      await criarProduto({
        codigo: form.codigo.trim(),
        nome: form.nome.trim(),
        categoria: form.categoria.trim(),
        preco: Number(form.preco),
        estoque: Number(form.estoque),
        descricaoCurta: form.descricaoCurta.trim(),
        descricao: form.descricao.trim(),
        cores: lista(form.cores),
        armazenamentos: lista(form.armazenamentos),
        imagem: form.imagem, // texto (data URL). Com backend real, envie como upload ou URL, como preferir
      });
      setForm(formInicial);
      setVersaoArquivo((v) => v + 1);
      setMensagem({ tipo: "ok", texto: "Produto cadastrado! Ele já aparece no catálogo." });
      await carregar();
    } catch (erro) {
      setMensagem({ tipo: "erro", texto: mensagemDeErro(erro, "Não foi possível cadastrar o produto.") });
    } finally {
      setSalvando(false);
    }
  }

  async function aoRemover(produto) {
    if (!window.confirm(`Remover "${produto.nome}"? Essa ação não pode ser desfeita.`)) return;
    try {
      await removerProduto(produto.id);
      setMensagem({ tipo: "ok", texto: `"${produto.nome}" foi removido.` });
      await carregar();
    } catch (erro) {
      setMensagem({ tipo: "erro", texto: mensagemDeErro(erro, "Não foi possível remover o produto.") });
    }
  }

  return (
    <div className="produtos-admin">
      {mensagem.texto && (
        <p className={mensagem.tipo === "ok" ? "mensagem-ok" : "mensagem-erro"}>{mensagem.texto}</p>
      )}

      <form className="produtos-admin__form cartao" onSubmit={aoEnviar} noValidate>
        <h2>Novo produto</h2>
        {!USAR_MOCK && <p className="tabela__suave">A API Java atual não possui categoria, cores, armazenamento ou imagem no modelo Produto. Esses campos ficam disponíveis apenas na demonstração.</p>}

        <div className="produtos-admin__grade">
          {!USAR_MOCK && <Campo label="Código *" name="codigo" value={form.codigo} onChange={aoDigitar} erro={erros.codigo} />}
          <Campo label="Nome *" name="nome" value={form.nome} onChange={aoDigitar} erro={erros.nome} />

          <div className="campo">
            <label htmlFor="categoria">Categoria *</label>
            <input
              id="categoria"
              disabled={!USAR_MOCK}
              name="categoria"
              list="lista-categorias"
              className={erros.categoria ? "campo--invalido" : ""}
              value={form.categoria}
              onChange={aoDigitar}
            />
            <datalist id="lista-categorias">
              {categorias.map((c) => <option key={c} value={c} />)}
            </datalist>
            {erros.categoria && <span className="campo__erro">{erros.categoria}</span>}
          </div>

          <Campo label="Preço (R$) *" name="preco" type="number" step="0.01" min="0" value={form.preco} onChange={aoDigitar} erro={erros.preco} />
          <Campo label="Estoque inicial *" name="estoque" type="number" step="1" min="0" value={form.estoque} onChange={aoDigitar} erro={erros.estoque} />
          <Campo disabled={!USAR_MOCK} label="Descrição curta (aparece no card)" name="descricaoCurta" value={form.descricaoCurta} onChange={aoDigitar} />
          <Campo disabled={!USAR_MOCK} label="Cores (separe por vírgula)" name="cores" placeholder="Preto, Prata" value={form.cores} onChange={aoDigitar} />
          <Campo disabled={!USAR_MOCK} label="Armazenamentos (separe por vírgula)" name="armazenamentos" placeholder="128 GB, 256 GB" value={form.armazenamentos} onChange={aoDigitar} />

          <div className="campo">
            <label htmlFor="imagem">Imagem</label>
            <input key={versaoArquivo} id="imagem" disabled={!USAR_MOCK} type="file" accept="image/*" onChange={aoEscolherImagem} />
            {erros.imagem && <span className="campo__erro">{erros.imagem}</span>}
          </div>
        </div>

        <div className="campo">
          <label htmlFor="descricao">Descrição completa</label>
          <textarea id="descricao" name="descricao" rows="4" value={form.descricao} onChange={aoDigitar} />
        </div>

        {form.imagem && (
          <div className="produtos-admin__previa">
            <img src={form.imagem} alt="Prévia do produto" />
            <Button variante="secundario" onClick={removerImagemEscolhida}>Remover imagem</Button>
          </div>
        )}

        <Button tipo="submit" disabled={salvando}>
          {salvando ? "Salvando..." : "Cadastrar produto"}
        </Button>
      </form>

      <div className="cartao">
        <h2>Produtos cadastrados ({produtos.length})</h2>
        <div className="tabela-rolagem">
          <table className="tabela">
            <thead>
              <tr>
                <th></th>
                <th>Produto</th>
                <th>Categoria</th>
                <th>Preço</th>
                <th>Estoque</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              {produtos.map((p) => (
                <tr key={p.id}>
                  <td className="produtos-admin__miniatura">
                    {p.imagem ? <img src={p.imagem} alt="" /> : <span>sem foto</span>}
                  </td>
                  <td>
                    <strong>{p.nome}</strong>{p.ativo === false && <div className="tabela__suave">Inativo</div>}
                    {p.descricaoCurta && <div className="tabela__suave">{p.descricaoCurta}</div>}
                  </td>
                  <td>{p.categoria}</td>
                  <td>{formatarPreco(p.preco)}</td>
                  <td>
                    <span className={p.estoque <= 5 ? "selo selo--alerta" : "selo"}>{p.estoque ?? 0}</span>
                  </td>
                  <td>
                    <button type="button" className="botao-link-perigo" onClick={() => aoRemover(p)}>
                      Remover
                    </button>
                  </td>
                </tr>
              ))}
              {produtos.length === 0 && (
                <tr><td colSpan="6" className="tabela__suave">Nenhum produto cadastrado.</td></tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
