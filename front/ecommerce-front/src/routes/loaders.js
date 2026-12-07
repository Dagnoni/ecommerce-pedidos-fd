import { buscarProduto, listarProdutos } from "../services/produtoService";

// Os loaders rodam antes da tela abrir; a tela lê o resultado com useLoaderData().
export const carregarCatalogo = () => listarProdutos();

// o router não aceita undefined: produto inexistente vira null
export const carregarProduto = async ({ params }) => (await buscarProduto(params.id)) ?? null;
