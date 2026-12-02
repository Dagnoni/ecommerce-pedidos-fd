import { useState } from "react";
import { Link, useNavigate, useLocation } from "react-router-dom";
import { ROTAS } from "../routes/paths";
import { useAuth } from "../context/AuthContext";
import { USAR_MOCK } from "../services/config";
import Campo from "../components/Campo/Campo";
import Button from "../components/Button/Button";
import "./Cadastro.css";

export default function Login() {
  const { entrar, usuario } = useAuth();
  const navigate = useNavigate();
  const { state } = useLocation();
  const [email, setEmail] = useState("");
  const [senha, setSenha] = useState("");
  const [erro, setErro] = useState("");
  const [enviando, setEnviando] = useState(false);
  async function aoEnviar(e) {
    e.preventDefault();
    if (enviando) return;
    if (!email.trim() || !senha) { setErro("Informe e-mail e senha."); return; }
    setErro(""); setEnviando(true);
    try {
      const sessao = await entrar(email.trim(), senha);
      navigate(sessao.perfil === "ADMIN" ? ROTAS.admin : state?.voltar === ROTAS.pagamento ? ROTAS.pagamento : ROTAS.home, { replace: true });
    } catch (e) { setErro(e.message || "Não foi possível entrar."); }
    finally { setEnviando(false); }
  }
  if (usuario) return <section className="cadastro"><h1>Você já está conectado</h1><Link to={usuario.perfil === "ADMIN" ? ROTAS.admin : ROTAS.home}>Continuar</Link></section>;
  return <section className="cadastro">
    <h1>Entrar</h1><p className="cadastro__sub">Acesse sua conta no EletroShop.</p>
    <form className="cadastro__form cartao" onSubmit={aoEnviar}>
      {erro && <p className="mensagem-erro" role="alert">{erro}</p>}
      {USAR_MOCK && <p className="cadastro__sub">Modo demonstração. Use somente credenciais fictícias.</p>}
      <Campo label="E-mail" name="email" type="email" autoComplete="username" value={email} onChange={(e) => setEmail(e.target.value)} required />
      <Campo label="Senha" name="senha" type="password" autoComplete="current-password" value={senha} onChange={(e) => setSenha(e.target.value)} required />
      <Button tipo="submit" disabled={enviando}>{enviando ? "Entrando..." : "Entrar"}</Button>
      <p className="cadastro__rodape">Não tem conta? <Link to={ROTAS.cadastro}>Cadastrar</Link></p>
    </form>
  </section>;
}
