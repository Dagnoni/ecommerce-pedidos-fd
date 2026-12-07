import { useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { ROTAS } from "../routes/paths";
import { login } from "../services/authService";
import { useAuth } from "../context/authStore";
import Campo from "../components/Campo/Campo";
import Button from "../components/Button/Button";
import "./Login.css";

const formInicial = { email: "", senha: "" };

export default function Login() {
  const navigate = useNavigate();
  const location = useLocation();
  const { entrar } = useAuth();
  const [form, setForm] = useState(formInicial);
  const [erros, setErros] = useState({});
  const [erroGeral, setErroGeral] = useState("");
  const [enviando, setEnviando] = useState(false);

  function aoDigitar(e) {
    const { name, value } = e.target;
    setForm((atual) => ({ ...atual, [name]: value }));
  }

  function validar() {
    const novos = {};
    if (!/\S+@\S+\.\S+/.test(form.email)) novos.email = "Informe um e-mail válido.";
    if (!form.senha) novos.senha = "Informe sua senha.";
    return novos;
  }

  async function aoEnviar(e) {
    e.preventDefault();

    const novos = validar();
    setErros(novos);
    if (Object.keys(novos).length > 0) return;

    setEnviando(true);
    setErroGeral("");

    try {
      // ajuste ao que o seu backend devolve em /login (token, nome, perfil etc.)
      const dados = await login(form.email, form.senha);
      entrar({ email: form.email, ...dados });
      // volta para a tela que o usuário tentou abrir (ex.: pagamento) ou vai para o início
      navigate(location.state?.de || ROTAS.home, { replace: true });
    } catch (erro) {
      setErroGeral(erro.message || "Não foi possível entrar. Tente novamente.");
    } finally {
      setEnviando(false);
    }
  }

  return (
    <section className="login">
      <h1>Entrar</h1>
      <p className="login__sub">Acesse sua conta para continuar comprando.</p>

      <form className="login__form cartao" onSubmit={aoEnviar} noValidate>
        {erroGeral && <p className="mensagem-erro">{erroGeral}</p>}

        <Campo label="E-mail" name="email" type="email" value={form.email} onChange={aoDigitar} erro={erros.email} />
        <Campo label="Senha" name="senha" type="password" value={form.senha} onChange={aoDigitar} erro={erros.senha} />

        <Button tipo="submit" disabled={enviando}>
          {enviando ? "Entrando..." : "Entrar"}
        </Button>

        <p className="login__rodape">
          Não tem conta? <Link to={ROTAS.cadastro}>Cadastre-se</Link>
        </p>
      </form>
    </section>
  );
}
