# Documentação do Front-end — EletroShop

Documentação da interface web do EletroShop, elaborada a partir da Atividade Desafiadora de Front-End (Sistema de Gestão de Pedidos para E-commerce). Descreve apenas o que está implementado em `front/ecommerce-front/`.

## 1. Visão geral

Aplicação de página única (SPA) em **React 19**, com **React Router 7** e build com **Vite**. Consome a API REST do back-end (Spring Boot) por `fetch`, por uma camada de serviços isolada. Em produção (Docker) o **Nginx** serve o build e encaminha `/api/` ao back-end.

| Item | Tecnologia |
|---|---|
| Biblioteca de interface | React 19 |
| Rotas | React Router 7 (`createBrowserRouter`, loaders, rotas dinâmicas) |
| Build e servidor de desenvolvimento | Vite |
| Estilos | CSS puro: estilos globais com variáveis CSS (`index.css`), CSS Modules (`Header`, `Button`, `Footer`, `Icon`) e um arquivo `.css` por tela/componente |
| Estado compartilhado | Context API (`AuthContext`, `CarrinhoContext`) |
| Testes | Vitest, React Testing Library, jest-dom, user-event (ambiente jsdom) |
| Qualidade de código | ESLint (com `react-hooks` e `react-refresh`) |
| Implantação | Docker (build Node 24 + Nginx) |

## 2. Instalação e execução

Requisitos: Node 24 e a API do back-end em execução.

```bash
cd front/ecommerce-front
npm ci
npm run dev
```

| Script | Função |
|---|---|
| `npm run dev` | Servidor de desenvolvimento (Vite), em `http://localhost:5173` |
| `npm run build` | Gera o build de produção em `dist/` |
| `npm run preview` | Serve o build localmente |
| `npm run lint` | Executa o ESLint |
| `npm test` | Executa os testes uma vez (Vitest) |
| `npm run test:watch` | Executa os testes em modo contínuo |

### Variáveis de ambiente

| Variável | Uso |
|---|---|
| `VITE_API_URL` | URL base da API. Padrão `http://localhost:8080`. No build do Docker é `/api` |
| `VITE_USAR_MOCK` | Com `true`, o catálogo (`listarProdutos` e `buscarProduto`) usa os dados locais de `src/data/produtos.js`, sem o back-end |

### Execução com Docker

Na raiz do repositório: `docker compose up -d --build`, e abrir `http://localhost:5173`. O `nginx.conf` encaminha `/api/` ao serviço `back` e devolve `index.html` para as rotas do React.

## 3. Estrutura do projeto

```
front/ecommerce-front/src/
├── main.jsx            # ponto de entrada: providers + RouterProvider
├── router.jsx          # definição das rotas
├── routes/             # paths.js (constantes de rota) e loaders.js
├── screens/            # telas (uma por rota)
├── components/         # componentes reutilizáveis
├── context/            # estado compartilhado (autenticação e carrinho)
├── services/           # comunicação com a API
├── hooks/              # hooks próprios (useCarregar)
├── utils/              # funções puras (formatação, estoque, situação do pedido...)
├── data/               # dados de demonstração (modo mock)
└── test/               # configuração dos testes
```

### Componentes reutilizáveis (`src/components/`)

| Componente | Função |
|---|---|
| `Layout` | Estrutura comum às telas: `Header`, `<main>` com `Outlet` e `Footer` |
| `Header` | Menu de navegação, com links diferentes para visitante, cliente e administrador, e botão de sair |
| `Footer` | Rodapé |
| `Button` | Botão com as props `variante` e `tipo` |
| `Campo` | Rótulo + campo de formulário + mensagem de erro (`label`, `name`, `erro`) |
| `ProdutoCard` | Cartão de produto no catálogo |
| `ResumoPedido` | Resumo de subtotal, frete e total |
| `SeloSituacao` | Selo com a situação do pedido |
| `LinhaDoTempo` | Linha do tempo da situação do pedido |
| `RotaProtegida` | Restringe rotas a usuários logados ou administradores |
| `Graficos` | Gráficos de linhas e de barras do painel |
| `Admin/DashboardAdmin`, `Admin/ProdutosAdmin`, `Admin/MovimentosAdmin` | Abas do painel administrativo |
| `Icon` | Ícones |

## 4. Rotas

Definidas em `src/router.jsx`, com os caminhos centralizados em `src/routes/paths.js`.

| Rota | Tela | Acesso |
|---|---|---|
| `/` | Início | Público |
| `/catalogo` | Catálogo (carregado por *loader*) | Público |
| `/produto/:id` | Detalhe do produto (rota dinâmica, com *loader*) | Público |
| `/carrinho` | Carrinho | Público |
| `/cadastro` | Cadastro de cliente | Público |
| `/entrar` | Login | Público |
| `/pagamento` | Checkout e pagamento | Logado |
| `/confirmacao` | Confirmação do pedido | Logado |
| `/pedidos` | Lista de pedidos | Logado |
| `/pedido/:id` | Detalhe do pedido (rota dinâmica) | Logado |
| `/admin` | Painel administrativo | Administrador |
| `*` | Página 404 (`NaoEncontrado`) | Público |

Há também uma tela de erro (`Erro`), usada como `errorElement` do router. `RotaProtegida` envia o visitante não autenticado para `/entrar` e, depois do login, ele volta à tela pedida. Quem não é administrador e tenta abrir `/admin` é redirecionado para o início.

## 5. Funcionalidades

### 5.1 Catálogo de produtos
- Listagem em cartões (`ProdutoCard`).
- Busca por nome, sem diferenciar acentos nem maiúsculas.
- Filtro por categoria e por faixa de preço (limite máximo), além de ordenação por preço (menor/maior) e por nome.
- Categoria e busca ficam nos parâmetros da URL.
- Página de detalhes com imagem (com texto alternativo), escolha de cor e armazenamento e **indicação de estoque** (em estoque, últimas unidades, esgotado). Produto esgotado tem o botão de compra desabilitado. Produto inexistente mostra "Produto não encontrado".

### 5.2 Carrinho
- Adicionar itens, remover, alterar quantidade (quantidade menor que 1 remove o item).
- Cada combinação produto + cor + armazenamento é um item distinto.
- Subtotal, frete e total calculados automaticamente. O frete é R$ 15 para subtotais abaixo de R$ 300 e grátis a partir desse valor, mesma regra do back-end.
- O carrinho é mantido em estado de aplicação (`CarrinhoContext`) durante a navegação entre telas. Ele não é gravado no navegador, portanto recarregar a página o esvazia.

### 5.3 Cadastro, login e sessão
- Cadastro de cliente com formulário controlado e validação de nome, CPF (11 dígitos), e-mail, endereço, número, cidade, estado, país e senha (mínimo de 6 caracteres e confirmação).
- Login por e-mail e senha. O usuário e o token retornados ficam no `localStorage` e a sessão sobrevive ao recarregamento.
- O token é enviado em todas as requisições (`Authorization: Bearer`). Se a API responder `401` com um token salvo, a sessão é encerrada no front.
- Logout chama `POST /logout` e limpa a sessão.

### 5.4 Checkout e pagamento simulado
- Formulário de entrega (CEP, endereço, cidade) com validação de preenchimento.
- Escolha da forma de pagamento: cartão de crédito, Pix ou boleto.
- O pedido é criado com `POST /pedidos`, enviando `produtoId` e `quantidade` de cada item e a forma de pagamento. O preço e o total vêm do back-end. O cliente é identificado pelo token.
- A tela de confirmação mostra número do pedido, itens, total com frete, endereço, forma de pagamento e o resultado simulado: **"Pagamento aprovado na simulação"** (situação `PAGO`) ou **"Pagamento simulado pendente"** (situação `ABERTO`).
- O endereço informado e a cor/armazenamento escolhidos aparecem apenas na confirmação, pois o back-end não os armazena.
- Carrinho vazio mostra aviso com link para o catálogo.

### 5.5 Pedidos
- Lista de pedidos do usuário (o administrador vê todos), em tabela com legenda e cabeçalhos associados.
- Filtro por situação, mantido na URL.
- Página de detalhes (`/pedido/:id`) com **linha do tempo** da situação: Pendente, Pago, Enviado, Entregue; pedido cancelado mostra o caminho até "Cancelado". Hoje o back-end informa as situações `ABERTO` (exibida como Pendente), `PAGO` e `CANCELADO`; "Enviado" e "Entregue" aparecem como etapas futuras.
- Pedido inexistente mostra "Pedido não encontrado".

### 5.6 Painel administrativo (`/admin`)
Três abas, acessíveis somente ao perfil administrador:
- **Dashboard:** indicadores e gráficos de vendas por mês, previsão, índice sazonal, desempenho por época, mais vendidos, receita por categoria e estoque baixo.
- **Produtos:** cadastro, edição e listagem (inclusive inativos), com formulário validado (nome, categoria, preço maior que zero, estoque inteiro não negativo) e envio de imagem. A exclusão é uma **inativação**, com confirmação (`window.confirm`) antes de executar, e há opção de reativar.
- **Movimentações:** registro de entradas, baixas e vendas de estoque e listagem das últimas movimentações.

### 5.7 Navegação e feedback
- Menu de navegação (`Header`) com itens conforme o perfil.
- Página 404 e tela de erro de rota.
- Indicadores de carregamento (`Carregando...`, com `role="status"`) e mensagens de erro (`role="alert"`) e de sucesso.
- Mensagens técnicas de erro da API são trocadas por frases amigáveis (`utils/erros.js`).

## 6. Integração com a API

Toda a comunicação passa por `src/services/`, e as telas não chamam `fetch` diretamente.

| Arquivo | Responsabilidade |
|---|---|
| `api.js` | Cliente HTTP central: URL base, cabeçalhos, token, leitura da mensagem de erro do back-end, tratamento de `401` e de falha de conexão |
| `authService.js` | `login`, `cadastrar`, `logout` |
| `produtoService.js` | Catálogo (com modo mock) e operações administrativas de produtos |
| `pedidoservice.js` | Montagem e envio do pedido, listagem e busca de pedidos |
| `vendaService.js` | Movimentos de estoque do painel |
| `sessao.js` | Constantes da sessão |

Endpoints utilizados:

| Método | Endpoint | Uso |
|---|---|---|
| POST | `/login`, `/logout` | Sessão |
| POST | `/clientes` | Cadastro de cliente |
| GET | `/produtos`, `/produtos/{id}` | Catálogo e detalhe |
| GET | `/admin/produtos` | Listagem administrativa (inclui inativos) |
| POST / PUT / DELETE | `/produtos`, `/produtos/{id}` | Cadastro, edição e inativação |
| POST | `/produtos/{id}/reativar` | Reativação |
| POST / GET | `/pedidos` | Criar e listar pedidos |
| GET | `/pedidos/{id}` | Detalhe do pedido |
| GET / POST | `/movimentos` | Movimentações de estoque |

O pagamento simulado é feito pelo back-end na criação do pedido (`POST /pedidos`), sem endpoint `/pagamentos` separado. A tela de detalhe de pedido não altera a situação.

O carregamento de dados usa dois mecanismos: *loaders* do React Router (catálogo e produto) e o hook `useCarregar`, que devolve `{ dados, erro, carregando }`.

## 7. Estado compartilhado

| Contexto | Conteúdo |
|---|---|
| `AuthContext` | `usuario`, `entrar(dados)`, `sair()`. Persistido em `localStorage` |
| `CarrinhoContext` | `itens`, `subtotal`, `frete`, `total`, `adicionar`, `remover`, `alterarQuantidade`, `limpar`. Mantido em memória |

Os dois providers envolvem o `RouterProvider` em `main.jsx`. Estados locais de formulário, filtros e erros ficam nas próprias telas (`useState`).

## 8. Acessibilidade

Recursos presentes no código:
- HTML semântico: `header`, `main`, `nav`, `section`, `footer`, tabelas com `<caption>` e `scope`.
- Todos os campos de formulário têm `<label>` associado (`htmlFor`/`id`), e erros de campo aparecem em texto.
- Imagens de produto com texto alternativo.
- Atributos ARIA: `role="status"` e `role="alert"` em carregamento e erros, `aria-current="step"` na etapa atual da linha do tempo, `role="tablist"`/`role="tab"`/`aria-selected` nas abas do painel, `aria-describedby` no botão de compra.
- Classe utilitária `sr-only` para textos disponíveis apenas a leitores de tela.

## 9. Responsividade

As telas usam *media queries* com limites em 1024 px, 900 px e 700 px, cobrindo desktop, tablet e celular. Tabelas largas ficam em contêiner com rolagem horizontal (`tabela-rolagem`). Há também um ajuste para `prefers-color-scheme: dark`.

## 10. Testes

Os testes ficam ao lado dos arquivos testados (`*.test.js`/`*.test.jsx`) e são executados com `npm test`. Há **31 casos de teste** em 8 arquivos:

| Arquivo | Alvo |
|---|---|
| `components/Header/Header.test.jsx` | Menu conforme o perfil |
| `components/LinhaDoTempo/LinhaDoTempo.test.jsx` | Etapas da linha do tempo |
| `components/SeloSituacao/SeloSituacao.test.jsx` | Selo de situação |
| `screens/Pedidos.test.jsx` | Lista e filtro de pedidos |
| `screens/PedidoDetalhe.test.jsx` | Detalhe do pedido |
| `hooks/useCarregar.test.js` | Hook de carregamento |
| `services/pedidoservice.test.js` | Montagem do pedido |
| `utils/situacaoPedido.test.js` | Regras de situação do pedido |

No GitHub Actions (`.github/workflows/ci.yml`), o job `front` executa `npm ci`, `npm run lint`, `npm test` e `npm run build` a cada pull request para a `main` e a cada push na `main`.

## 11. Versionamento

O código está em repositório Git no GitHub (`Dagnoni/ecommerce-pedidos-fd`), com histórico de commits.

## 12. Decisões de arquitetura

- **Organização por responsabilidade:** `screens` (telas), `components` (reutilizáveis), `services` (API), `context` (estado global), `hooks` e `utils` (lógica sem interface), o que facilita testar e trocar partes.
- **Camada de serviços isolada:** as telas dependem de funções como `listarProdutos()`, não de `fetch`. A troca entre mock e API real é feita pela variável `VITE_USAR_MOCK`, sem alterar as telas.
- **Context API para estado global:** autenticação e carrinho são os únicos estados compartilhados entre telas, e não justificam uma biblioteca adicional. O restante é estado local.
- **Rotas centralizadas:** `paths.js` evita caminhos escritos à mão pelas telas. *Loaders* carregam os dados antes de exibir catálogo e produto.
- **Proteção de rotas por componente:** `RotaProtegida` concentra a regra de acesso (logado e administrador). A autorização efetiva continua sendo do back-end, que responde `401` e `403`.
- **CSS puro com variáveis e CSS Modules:** a identidade visual (cores, raio, espaçamentos) é definida em variáveis CSS e reutilizada pelas classes globais (`.botao`, `.campo`, `.cartao`, `.tabela`). Não foi instalado framework CSS.
- **Regras de negócio vindas do back-end:** o preço e o total do pedido são calculados pelo back-end. O front calcula subtotal e frete apenas para exibição, com a mesma regra.
