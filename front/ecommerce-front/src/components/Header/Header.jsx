import { NavLink } from "react-router-dom";
import { ROTAS } from "../../routes/paths";
import { useAuth } from "../../context/AuthContext";
import styles from "./Header.module.css";

const menuPrincipal = [
  { texto: "Início", rota: ROTAS.home },
  { texto: "Catálogo", rota: ROTAS.catalogo },
  { texto: "Carrinho", rota: ROTAS.carrinho },
  { texto: "Pagamento", rota: ROTAS.pagamento },
];
// quem ainda não entrou
const menuVisitante = [
  { texto: "Cadastro", rota: ROTAS.cadastro },
  { texto: "Entrar", rota: ROTAS.login },
];


const menuConta = [
  { texto: "Cadastro", rota: ROTAS.cadastro },
  { texto: "Entrar", rota: ROTAS.login },
  { texto: "Acesso admin", rota: ROTAS.admin },
];

function classeDoLink({ isActive }) {
  return isActive ? `${styles.link} ${styles.linkAtivo}` : styles.link;
}

export default function Header() {
  const { usuario, isAdmin, sair } = useAuth();
  const navigate = useNavigate();

  function aoSair() {
    sair();
    navigate(ROTAS.home);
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
        {usuario ? (
          <>
            <span className={styles.saudacao}>Olá, {usuario.nome.split(" ")[0]}</span>
            {isAdmin && (
              <NavLink to={ROTAS.admin} className={classeDoLink}>
                Painel admin
              </NavLink>
            )}
            <button type="button" className={`${styles.link} ${styles.botaoSair}`} onClick={aoSair}>
              Sair
            </button>
          </>
        ) : (
          menuVisitante.map((item) => (
            <NavLink key={item.rota} to={item.rota} className={classeDoLink}>
              {item.texto}
            </NavLink>
          ))
        )}
      </nav>
    </header>
  );
}
