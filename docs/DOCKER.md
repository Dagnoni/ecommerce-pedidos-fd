# Rodando com Docker

O Docker sobe o banco, o back e o front. Não é preciso instalar Java, Maven, Node nem MySQL.

## Antes de começar

Instale o [Docker Desktop](https://www.docker.com/products/docker-desktop/) e deixe-o aberto.

## Subir o sistema

Na pasta raiz do projeto:

```
docker compose up -d --build
```

Na primeira vez a execução demora alguns minutos. Depois acesse:

| O quê | Endereço |
|---|---|
| Site | http://localhost:5173 |
| API | http://localhost:8080/produtos |
| MySQL (Workbench) | `127.0.0.1`, porta `3307`, usuário `ecommerce`, senha `ecommerce` |

O banco já nasce com as tabelas e 8 produtos. Não é preciso rodar os scripts de migração.

## Criar o administrador

1. Cadastre uma conta pelo site.
2. Rode, trocando o e-mail:

```
docker compose exec db mysql -uecommerce -pecommerce ecommerce -e "UPDATE cliente SET perfil='ADMIN' WHERE email='seu@email.com'"
```

3. Saia da conta no site e entre de novo.

## Vendas fictícias para o dashboard (opcional)

```
docker compose exec db mysql -uecommerce -pecommerce ecommerce -e "source /sql/dados_demo.sql"
```

## Comandos úteis

| Comando | O que faz |
|---|---|
| `docker compose ps` | Mostra o que está rodando |
| `docker compose logs -f back` | Mostra o log do back |
| `docker compose up -d --build` | Aplica mudanças no código |
| `docker compose down` | Desliga e **mantém** os dados |
| `docker compose down -v` | Desliga e **apaga** o banco |

## Problemas comuns

- **Porta em uso:** feche o back ou o front que estiver rodando fora do Docker, ou copie `.env.example` para `.env` e mude a porta.
- **Mudança no `schema.sql` não aparece:** os scripts só rodam com o banco vazio. Use `docker compose down -v` (apaga os dados) e suba de novo.
- **Erro de certificado (`PKIX path building failed`) ao montar as imagens:** um antivírus ou proxy está inspecionando o HTTPS. Desative essa inspeção durante a montagem ou use outra rede.
