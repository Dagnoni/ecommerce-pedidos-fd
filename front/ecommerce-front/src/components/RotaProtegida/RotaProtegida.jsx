import { Navigate, Outlet, useLocation } from "react-router-dom";
import { ROTAS } from "../../routes/paths";
import { useAuth } from "../../context/authStore";

// Só deixa passar quem está logado. Com `admin`, exige também perfil de administrador.
// Quem não pode entrar é mandado para o login e volta para a tela pedida depois.
export default function RotaProtegida({ admin = false }) {
  const { usuario } = useAuth();
  const local = useLocation();

  if (!usuario) {
    return <Navigate to={ROTAS.login} state={{ de: local.pathname }} replace />;
  }

  if (admin && String(usuario.perfil).toUpperCase() !== "ADMIN") {
    return <Navigate to={ROTAS.home} replace />;
  }

  return <Outlet />;
}
