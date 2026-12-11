import { NavLink } from "react-router-dom";
import { useState } from "react";
import { ROTAS } from "../../routes/paths";
import { useAuth } from "../../context/authStore";
import styles from "./Header.module.css";

const menuPrincipal = [
  { texto: "Início", rota: ROTAS.home },
  { texto: "Catálogo", rota: ROTAS.catalogo },
  { texto: "Carrinho", rota: ROTAS.carrinho },
  { texto: "Pagamento", rota: ROTAS.pagamento },
];

const menuVisitante = [
  { texto: "Cadastro", rota: ROTAS.cadastro },
  { texto: "Entrar", rota: ROTAS.login },
];

function classeDoLink({ isActive }) {
  return isActive ? `${styles.link} ${styles.linkAtivo}` : styles.link;
}

export default function Header() {
  const { usuario, sair } = useAuth();
  const [saindo, setSaindo] = useState(false);
  const [erroSaida, setErroSaida] = useState("");
  const ehAdmin = String(usuario?.perfil).toUpperCase() === "ADMIN";
  const menuConta = usuario
    ? [
        { texto: "Pedidos", rota: ROTAS.pedidos },
        ...(ehAdmin ? [{ texto: "Acesso admin", rota: ROTAS.admin }] : []),
      ]
    : menuVisitante;

  async function aoSair() {
    setSaindo(true);
    setErroSaida("");
    try {
      await sair();
    } catch (erro) {
      setErroSaida(erro.message);
    } finally {
      setSaindo(false);
    }
  }

  return (
    <header className={styles.header}>
      <NavLink to={ROTAS.home} className={styles.logo}>EletroShop</NavLink>

      <nav className={styles.menu}>
        {menuPrincipal.map((item) => (
          <NavLink key={item.rota} to={item.rota} end className={classeDoLink}>
            {item.texto}
          </NavLink>
        ))}
      </nav>

      <nav className={`${styles.menu} ${styles.menuConta}`}>
        {menuConta.map((item) => (
          <NavLink key={item.rota} to={item.rota} className={classeDoLink}>
            {item.texto}
          </NavLink>
        ))}
        {usuario && (
          <button type="button" className={styles.link} onClick={aoSair} disabled={saindo}>
            Sair
          </button>
        )}
        {usuario && erroSaida && <span role="alert">{erroSaida}</span>}
      </nav>
    </header>
  );
}
