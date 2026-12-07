import { useEffect, useState } from "react";
import { listarProdutosAdmin, criarProduto, atualizarProduto, inativarProduto, reativarProduto } from "../../services/produtoService";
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
  const [editandoId, setEditandoId] = useState(null);
  const [erros, setErros] = useState({});
  const [mensagem, setMensagem] = useState({ tipo: "", texto: "" });
  const [salvando, setSalvando] = useState(false);
  const [versaoArquivo, setVersaoArquivo] = useState(0); // troca a "key" do input de arquivo para limpá-lo

  function carregar() {
    return listarProdutosAdmin()
      .then(setProdutos)
      .catch((erro) => setMensagem({ tipo: "erro", texto: mensagemDeErro(erro, "Não foi possível carregar os produtos.") }));
  }

  useEffect(() => {
    carregar();
  }, []);

  const categorias = [...new Set(produtos.map((p) => p.categoria))];

  function editar(produto) {
    setEditandoId(produto.id);
    setForm({
      ...produto,
      cores: produto.cores.join(", "),
      armazenamentos: produto.armazenamentos.join(", "),
    });
    setErros({});
    setVersaoArquivo((v) => v + 1);
  }

  function limparForm() {
    setEditandoId(null);
    setForm(formInicial);
    setErros({});
    setVersaoArquivo((v) => v + 1);
  }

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
    if (!form.categoria.trim()) novos.categoria = "Informe a categoria.";
    if (!form.codigo.trim()) novos.codigo = "Informe o código do produto.";
    if (!(Number(form.preco) > 0)) novos.preco = "Informe um preço maior que zero.";
    if (editandoId === null && (form.estoque === "" || !Number.isInteger(Number(form.estoque)) || Number(form.estoque) < 0)) {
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
      const dados = {
        codigo: form.codigo.trim(),
        nome: form.nome.trim(),
        categoria: form.categoria.trim(),
        preco: Number(form.preco),
        descricaoCurta: form.descricaoCurta.trim(),
        descricao: form.descricao.trim(),
        cores: lista(form.cores),
        armazenamentos: lista(form.armazenamentos),
        imagem: form.imagem, // texto (data URL), já reduzido por lerImagem
      };
      if (editandoId === null) {
        await criarProduto({ ...dados, estoque: Number(form.estoque) });
      } else {
        await atualizarProduto(editandoId, dados);
      }
      limparForm();
      setMensagem({ tipo: "ok", texto: editandoId === null ? "Produto cadastrado." : "Produto atualizado." });
      await carregar();
    } catch (erro) {
      setMensagem({ tipo: "erro", texto: mensagemDeErro(erro, "Não foi possível salvar o produto.") });
    } finally {
      setSalvando(false);
    }
  }

  async function aoAlternar(produto) {
    const ativar = produto.ativo === false;
    if (!ativar && !window.confirm(`Inativar "${produto.nome}"? Ele sai do catálogo, mas o histórico é mantido.`)) return;
    try {
      await (ativar ? reativarProduto(produto.id) : inativarProduto(produto.id));
      setMensagem({ tipo: "ok", texto: `"${produto.nome}" foi ${ativar ? "reativado" : "inativado"}.` });
      await carregar();
    } catch (erro) {
      setMensagem({ tipo: "erro", texto: mensagemDeErro(erro, "Não foi possível alterar o produto.") });
    }
  }

  return (
    <div className="produtos-admin">
      {mensagem.texto && (
        <p className={mensagem.tipo === "ok" ? "mensagem-ok" : "mensagem-erro"}>{mensagem.texto}</p>
      )}

      <form className="produtos-admin__form cartao" onSubmit={aoEnviar} noValidate>
        <h2>{editandoId === null ? "Novo produto" : "Editar produto"}</h2>

        <div className="produtos-admin__grade">
          <Campo label="Código *" name="codigo" value={form.codigo} onChange={aoDigitar} erro={erros.codigo} readOnly={editandoId !== null} />
          <Campo label="Nome *" name="nome" value={form.nome} onChange={aoDigitar} erro={erros.nome} />

          <div className="campo">
            <label htmlFor="categoria">Categoria *</label>
            <input
              id="categoria"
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
          {editandoId === null && (
            <Campo label="Estoque inicial *" name="estoque" type="number" step="1" min="0" value={form.estoque} onChange={aoDigitar} erro={erros.estoque} />
          )}
          <Campo label="Descrição curta (aparece no card)" name="descricaoCurta" value={form.descricaoCurta} onChange={aoDigitar} />
          <Campo label="Cores (separe por vírgula)" name="cores" placeholder="Preto, Prata" value={form.cores} onChange={aoDigitar} />
          <Campo label="Armazenamentos (separe por vírgula)" name="armazenamentos" placeholder="128 GB, 256 GB" value={form.armazenamentos} onChange={aoDigitar} />

          <div className="campo">
            <label htmlFor="imagem">Imagem</label>
            <input key={versaoArquivo} id="imagem" type="file" accept="image/*" onChange={aoEscolherImagem} />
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
          {salvando ? "Salvando..." : editandoId === null ? "Cadastrar produto" : "Salvar alterações"}
        </Button>
        {editandoId !== null && <Button variante="secundario" onClick={limparForm} disabled={salvando}>Cancelar</Button>}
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
                    <Button variante="secundario" onClick={() => editar(p)} disabled={salvando}>Editar</Button>
                    <button type="button" className="botao-link-perigo" onClick={() => aoAlternar(p)}>
                      {p.ativo === false ? "Reativar" : "Inativar"}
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
