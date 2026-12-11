import { createBrowserRouter } from "react-router-dom";
import { ROTAS } from "./routes/paths";
import { carregarCatalogo, carregarProduto } from "./routes/loaders";
import Layout from "./components/Layout/Layout";
import RotaProtegida from "./components/RotaProtegida/RotaProtegida";
import Home from "./screens/Home";
import Catalogo from "./screens/Catalogo";
import Produto from "./screens/Produto";
import Carrinho from "./screens/Carrinho";
import Cadastro from "./screens/Cadastro";
import Login from "./screens/Login";
import Pagamento from "./screens/Pagamento";
import Confirmacao from "./screens/Confirmacao";
import Pedidos from "./screens/Pedidos";
import PedidoDetalhe from "./screens/PedidoDetalhe";
import Admin from "./screens/Admin";
import NaoEncontrado from "./screens/NaoEncontrado";
import Erro from "./screens/Erro";

export const router = createBrowserRouter([
  {
    element: <Layout />,
    errorElement: <Erro />,
    children: [
      { path: ROTAS.home, element: <Home /> },
      { path: ROTAS.catalogo, element: <Catalogo />, loader: carregarCatalogo },
      { path: ROTAS.produto, element: <Produto />, loader: carregarProduto },
      { path: ROTAS.carrinho, element: <Carrinho /> },
      { path: ROTAS.cadastro, element: <Cadastro /> },
      { path: ROTAS.login, element: <Login /> },

      // só para quem está logado
      {
        element: <RotaProtegida />,
        children: [
          { path: ROTAS.pagamento, element: <Pagamento /> },
          { path: ROTAS.confirmacao, element: <Confirmacao /> },
          { path: ROTAS.pedidos, element: <Pedidos /> },
          { path: ROTAS.pedido, element: <PedidoDetalhe /> },
        ],
      },

      // só para administradores
      {
        element: <RotaProtegida admin />,
        children: [{ path: ROTAS.admin, element: <Admin /> }],
      },

      { path: "*", element: <NaoEncontrado /> },
    ],
  },
]);
