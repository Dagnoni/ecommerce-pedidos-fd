import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { ROTAS } from "../routes/paths";
import { cadastrar } from "../services/authService";
import { USAR_MOCK } from "../services/config";
import Campo from "../components/Campo/Campo";
import Button from "../components/Button/Button";
import "./Cadastro.css";

const inicial = { nome: "", cpf: "", email: "", telefone: "", rua: "", bairro: "", numeroCasa: "", cidade: "", estado: "", paisNacao: "Brasil", senha: "", confirmarSenha: "" };
export default function Cadastro() {
  const navigate = useNavigate();
  const [form, setForm] = useState(inicial);
  const [erros, setErros] = useState({});
  const [erroGeral, setErroGeral] = useState("");
  const [enviando, setEnviando] = useState(false);
  function aoDigitar(e) { const { name, value } = e.target; setForm((atual) => ({ ...atual, [name]: value })); }
  async function aoEnviar(e) {
    e.preventDefault(); if (enviando) return;
    const novos = {};
    const cpf = form.cpf.replace(/[.\-\s]/g, "");
    if (!form.nome.trim()) novos.nome = "Informe seu nome.";
    if (!/^\S+@\S+\.\S+$/.test(form.email.trim())) novos.email = "Informe um e-mail válido.";
    if (form.senha.length < 8) novos.senha = "A senha precisa ter pelo menos 8 caracteres.";
    if (form.senha !== form.confirmarSenha) novos.confirmarSenha = "As senhas não são iguais.";
    if (!USAR_MOCK) {
      if (!/^\d{11}$/.test(cpf)) novos.cpf = "Informe o CPF com 11 dígitos.";
      for (const campo of ["rua", "bairro", "cidade", "estado", "paisNacao"]) if (!form[campo].trim()) novos[campo] = "Campo obrigatório.";
      if (!/^\d+$/.test(form.numeroCasa) || !Number.isSafeInteger(Number(form.numeroCasa))) novos.numeroCasa = "Informe um número válido.";
    }
    setErros(novos); if (Object.keys(novos).length) return;
    setEnviando(true); setErroGeral("");
    try {
      const dados = { nome: form.nome.trim(), email: form.email.trim(), telefone: form.telefone.trim(), senha: form.senha };
      if (!USAR_MOCK) Object.assign(dados, { cpf, rua: form.rua.trim(), bairro: form.bairro.trim(), numeroCasa: Number(form.numeroCasa), cidade: form.cidade.trim(), estado: form.estado.trim(), paisNacao: form.paisNacao.trim() });
      await cadastrar(dados); navigate(ROTAS.login);
    } catch (erro) { setErroGeral(erro.message || "Não foi possível concluir o cadastro."); }
    finally { setEnviando(false); }
  }
  const campo = (label, name, props = {}) => <Campo label={label} name={name} value={form[name]} onChange={aoDigitar} erro={erros[name]} {...props} />;
  return <section className="cadastro"><h1>Criar conta</h1><p className="cadastro__sub">{USAR_MOCK ? "Modo demonstração: use apenas dados fictícios." : "Preencha os dados para comprar no EletroShop."}</p>
    <form className="cadastro__form cartao" onSubmit={aoEnviar} noValidate>
      {erroGeral && <p className="mensagem-erro" role="alert">{erroGeral}</p>}
      {campo("Nome completo", "nome")}{campo("E-mail", "email", { type: "email" })}{campo("Telefone", "telefone", { type: "tel" })}
      {!USAR_MOCK && <>{campo("CPF", "cpf", { inputMode: "numeric" })}{campo("Rua", "rua")}{campo("Bairro", "bairro")}{campo("Número da casa", "numeroCasa", { inputMode: "numeric" })}{campo("Cidade", "cidade")}{campo("Estado", "estado")}{campo("País", "paisNacao")}</>}
      {campo("Senha", "senha", { type: "password", autoComplete: "new-password" })}{campo("Confirmar senha", "confirmarSenha", { type: "password", autoComplete: "new-password" })}
      <Button tipo="submit" disabled={enviando}>{enviando ? "Enviando..." : "Cadastrar"}</Button>
      <p className="cadastro__rodape">Já tem conta? <Link to={ROTAS.login}>Entrar</Link></p>
    </form></section>;
}
