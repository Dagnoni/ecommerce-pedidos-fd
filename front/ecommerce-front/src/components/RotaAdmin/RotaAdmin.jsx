import { Navigate } from "react-router-dom";
import { ROTAS } from "../../routes/paths";
import { useAuth } from "../../context/AuthContext";

// Protege a página de admin: quem não está logado vai para o login; cliente comum volta para o início.
// Atenção: isso é só experiência de uso. A segurança de verdade é o backend conferindo o perfil ADMIN.
export default function RotaAdmin({ children }) {
  const { usuario, isAdmin } = useAuth();

  if (!usuario) return <Navigate to={ROTAS.login} replace />;
  if (!isAdmin) return <Navigate to={ROTAS.home} replace />;
  return children;
}
