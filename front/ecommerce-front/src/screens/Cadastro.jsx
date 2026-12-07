import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { ROTAS } from "../routes/paths";
import { cadastrar } from "../services/authService";
import Campo from "../components/Campo/Campo";
import Button from "../components/Button/Button";
import "./Cadastro.css";

const formInicial = {
  nome: "",
  email: "",
  telefone: "",
  senha: "",
  confirmarSenha: "",
};

export default function Cadastro() {
  const navigate = useNavigate();
  const [form, setForm] = useState(formInicial);
  const [erros, setErros] = useState({});
  const [erroGeral, setErroGeral] = useState("");
  const [enviando, setEnviando] = useState(false);

  // um único handler para todos os campos: usa o atributo name do input
  function aoDigitar(e) {
    const { name, value } = e.target;
    setForm((atual) => ({ ...atual, [name]: value }));
  }

  function validar() {
    const novos = {};
    if (!form.nome.trim()) novos.nome = "Informe seu nome.";
    if (!/\S+@\S+\.\S+/.test(form.email)) novos.email = "Informe um e-mail válido.";
    if (form.senha.length < 6) novos.senha = "A senha precisa ter pelo menos 6 caracteres.";
    if (form.senha !== form.confirmarSenha) novos.confirmarSenha = "As senhas não são iguais.";
    return novos;
  }

  async function aoEnviar(e) {
    e.preventDefault();

    const novos = validar();
    setErros(novos);
    if (Object.keys(novos).length > 0) return; // tem erro: não envia

    setEnviando(true);
    setErroGeral("");

    try {
      // ajuste estes nomes aos campos que o seu backend espera em /clientes
      await cadastrar({
        nome: form.nome,
        email: form.email,
        telefone: form.telefone,
        senha: form.senha,
      });
      navigate(ROTAS.login);
    } catch (erro) {
      setErroGeral(erro.message || "Não foi possível concluir o cadastro. Tente novamente.");
    } finally {
      setEnviando(false);
    }
  }

  return (
    <section className="cadastro">
      <h1>Criar conta</h1>
      <p className="cadastro__sub">Preencha os dados para comprar no EletroShop.</p>

      <form className="cadastro__form cartao" onSubmit={aoEnviar} noValidate>
        {erroGeral && <p className="mensagem-erro">{erroGeral}</p>}

        <Campo label="Nome completo" name="nome" value={form.nome} onChange={aoDigitar} erro={erros.nome} />
        <Campo label="E-mail" name="email" type="email" value={form.email} onChange={aoDigitar} erro={erros.email} />
        <Campo label="Telefone" name="telefone" type="tel" value={form.telefone} onChange={aoDigitar} />
        <Campo label="Senha" name="senha" type="password" value={form.senha} onChange={aoDigitar} erro={erros.senha} />
        <Campo
          label="Confirmar senha"
          name="confirmarSenha"
          type="password"
          value={form.confirmarSenha}
          onChange={aoDigitar}
          erro={erros.confirmarSenha}
        />

        <Button tipo="submit" disabled={enviando}>
          {enviando ? "Enviando..." : "Cadastrar"}
        </Button>

        <p className="cadastro__rodape">
          Já tem conta? <Link to={ROTAS.login}>Entrar</Link>
        </p>
      </form>
    </section>
  );
}
