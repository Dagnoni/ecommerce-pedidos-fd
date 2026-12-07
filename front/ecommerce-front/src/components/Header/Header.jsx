import { NavLink } from "react-router-dom";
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
  const ehAdmin = String(usuario?.perfil).toUpperCase() === "ADMIN";
  const menuConta = usuario
    ? ehAdmin ? [{ texto: "Acesso admin", rota: ROTAS.admin }] : []
    : menuVisitante;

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
          <button type="button" className={styles.link} onClick={sair}>
            Sair
          </button>
        )}
      </nav>
    </header>
  );
}