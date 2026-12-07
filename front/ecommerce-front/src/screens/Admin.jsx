import { useAuth } from "../context/authStore";

// Área do administrador (provisória): aqui entrará o gerenciamento de produtos e pedidos.
export default function Admin() {
  const { usuario } = useAuth();

  return (
    <section>
      <h1>Área administrativa</h1>
      <p>Olá, {usuario?.nome || usuario?.email}. O painel de gerenciamento ainda será construído.</p>
    </section>
  );
}
