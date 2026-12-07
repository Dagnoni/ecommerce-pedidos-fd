import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { ROTAS } from "../routes/paths";
import { cadastrar } from "../services/authService";
import Campo from "../components/Campo/Campo";
import Button from "../components/Button/Button";
import "./Cadastro.css";

const formInicial = {
  nome: "",
  cpf: "",
  email: "",
  telefone: "",
  rua: "",
  bairro: "",
  numeroCasa: "",
  cidade: "",
  estado: "",
  paisNacao: "Brasil",
  senha: "",
  confirmarSenha: "",
};

// o back guarda o CPF só com dígitos
const apenasDigitos = (texto) => texto.replace(/\D/g, "");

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
    if (apenasDigitos(form.cpf).length !== 11) novos.cpf = "O CPF deve ter 11 dígitos.";
    if (!/\S+@\S+\.\S+/.test(form.email)) novos.email = "Informe um e-mail válido.";
    if (!form.rua.trim()) novos.rua = "Informe a rua.";
    if (!form.bairro.trim()) novos.bairro = "Informe o bairro.";
    if (!/^\d+$/.test(form.numeroCasa.trim())) novos.numeroCasa = "Informe o número (só dígitos).";
    if (!form.cidade.trim()) novos.cidade = "Informe a cidade.";
    if (!form.estado.trim()) novos.estado = "Informe o estado.";
    if (!form.paisNacao.trim()) novos.paisNacao = "Informe o país.";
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
      // mesmos nomes dos atributos de Cliente no back (mais a senha, usada no login)
      await cadastrar({
        nome: form.nome.trim(),
        cpf: apenasDigitos(form.cpf),
        email: form.email.trim(),
        telefone: form.telefone.trim(),
        rua: form.rua.trim(),
        bairro: form.bairro.trim(),
        numeroCasa: Number(form.numeroCasa),
        cidade: form.cidade.trim(),
        estado: form.estado.trim(),
        paisNacao: form.paisNacao.trim(),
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
        <Campo label="CPF" name="cpf" inputMode="numeric" placeholder="Somente números" value={form.cpf} onChange={aoDigitar} erro={erros.cpf} />
        <Campo label="E-mail" name="email" type="email" value={form.email} onChange={aoDigitar} erro={erros.email} />
        <Campo label="Telefone" name="telefone" type="tel" value={form.telefone} onChange={aoDigitar} />
        <Campo label="Rua" name="rua" value={form.rua} onChange={aoDigitar} erro={erros.rua} />
        <Campo label="Bairro" name="bairro" value={form.bairro} onChange={aoDigitar} erro={erros.bairro} />
        <Campo label="Número" name="numeroCasa" inputMode="numeric" value={form.numeroCasa} onChange={aoDigitar} erro={erros.numeroCasa} />
        <Campo label="Cidade" name="cidade" value={form.cidade} onChange={aoDigitar} erro={erros.cidade} />
        <Campo label="Estado" name="estado" value={form.estado} onChange={aoDigitar} erro={erros.estado} />
        <Campo label="País" name="paisNacao" value={form.paisNacao} onChange={aoDigitar} erro={erros.paisNacao} />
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
