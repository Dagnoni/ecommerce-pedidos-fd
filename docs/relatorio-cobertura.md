# Relatório de Cobertura — Aula 11

> Registro histórico da Aula 11 e da revisão de 29/11/2026. Consulte os [resultados da versão integrada](../README.md#testes-jacoco-e-github-actions) para os testes e a cobertura da entrega final.

## 1. Objetivo

Este relatório apresenta os resultados dos testes unitários e de integração do sistema de gestão de pedidos, utilizando JUnit 5, Mockito e JaCoCo.

O objetivo é avaliar a cobertura do código, identificar regras de negócio que ainda não foram testadas e verificar a evolução da qualidade do projeto.

## 2. Histórico da Aula 11

Resultados originais obtidos pela equipe:

| Momento | Testes | Linhas | Ramos |
|---|---:|---:|---:|
| Início da aula | 1 | 0% | 0% |
| Final da aula | 36 | 62% | 78,7% |

A meta de 70% de cobertura de linhas ainda não havia sido atingida no total do projeto, principalmente devido à baixa cobertura do pacote de utilitários.

Nenhuma classe foi excluída do resultado oficial.

## 3. Revisão do back-end — 29/11/2026

Durante a revisão do projeto, foram realizadas correções nas classes de domínio, nas formas de pagamento, no tratamento de exceções e nos testes automatizados.

A evolução da cobertura de instruções foi registrada conforme as seguintes etapas:

| Etapa | Instruções | Ramos |
|---|---:|---:|
| Início da revisão da cobertura | 63% | 82% |
| Correção de PedidosUtilsTest | 72% | 87% |
| Correção de AppTest | 88% | 91% |
| Correção de ClienteTest | 90% | 91% |

## 4. Resultado final por pacote

| Pacote | Instruções | Ramos |
|---|---:|---:|
| `modelo` | 93% | 93% |
| `modelo.pagamento` | 94% | 93% |
| `excecao` | 99% | 50% |
| `utils` | 83% | 85% |
| **Total** | **90%** | **91%** |

## 5. Indicadores gerais

| Indicador | Cobertos | Total |
|---|---:|---:|
| Instruções | 1.756 | 1.931 |
| Ramos | 152 | 166 |
| Linhas | 458 | 501 |
| Métodos | 133 | 140 |
| Classes | 20 | 20 |

A cobertura de linhas atingiu aproximadamente 91,4%, superando a meta original de 70%.

Também foi atingida a meta adicional de 90% de cobertura de instruções, considerando o percentual inteiro apresentado pelo relatório JaCoCo.

## 6. Cobertura das formas de pagamento

| Classe | Instruções | Ramos |
|---|---:|---:|
| Pix | 94% | 100% |
| Boleto | 91% | 80% |
| CartaoCredito | 97% | 100% |
| Dinheiro | 93% | 100% |
| ProcessadorPagamento | 100% | Não aplicável |

As principais regras de aprovação, recusa, validação de valores, parcelamento, vencimento e cálculo de troco foram contempladas pelos testes automatizados.

## 7. Melhorias realizadas

### PedidosUtils

- Separação dos cálculos e formatações do código de demonstração.
- Geração do número do pedido utilizando o ano atual.
- Testes de subtotal, frete e desconto.
- Testes de normalização dos nomes.
- Testes de formatação e montagem do recibo.
- Cobertura de 100% das instruções e dos ramos.

### Cliente

- Validação do CPF durante o cadastro e a alteração.
- Validação de e-mail.
- Preservação dos dados anteriores em operações inválidas.
- Testes de leitura e atualização do endereço.
- Teste da representação textual do cliente.

### Pedido

- Validação de produtos inativos.
- Validação de estoque insuficiente.
- Bloqueio da inclusão de produtos duplicados.
- Proteção dos pedidos pagos.
- Bloqueio de pagamentos duplicados.
- Preservação do estoque quando o pagamento não é aprovado.

### App

O teste inicial, que utilizava apenas `assertTrue(true)`, foi substituído por um teste funcional que executa a aplicação e verifica os resultados apresentados no console.

A classe atingiu 77% de cobertura de instruções e 70% de cobertura de ramos.

## 8. O que os testes de integração revelaram

Durante a Aula 11, seis testes falharam porque o estoque não era reduzido após o pagamento.

A partir dessa identificação, foram estabelecidas as seguintes regras:

- Adicionar um item ao pedido não reserva estoque.
- O estoque é reduzido somente após a aprovação do pagamento.
- O estoque deve ser verificado novamente antes da cobrança.
- Caso o estoque esteja insuficiente, a cobrança não deve ser iniciada.
- Quando o pagamento não é aprovado, o pedido permanece ABERTO, sem redução de estoque e sem comprovante.

Na revisão do back-end, essas regras foram preservadas e complementadas com testes de exceções e verificações utilizando Mockito.

## 9. Justificativa para os trechos não cobertos

O objetivo dos testes é validar o comportamento do sistema, e não necessariamente atingir 100% de cobertura.

Parte das instruções não cobertas pertence à classe App, especialmente às mensagens de falha das demonstrações funcionais e aos caminhos que não são executados durante o funcionamento esperado.

Ainda existem métodos e condições não cobertos nas classes de domínio, pagamento e exceções.

Nenhuma classe foi excluída do relatório para aumentar artificialmente os percentuais.

## 10. Como reproduzir os resultados

Acessar a pasta do back-end:

```bash
cd back
```

Executar os testes e gerar o relatório:

```bash
mvn clean verify
mvn jacoco:report
```

O relatório HTML estará disponível em:

```text
back/target/site/jacoco/index.html
```

No Windows, estando dentro da pasta back, é possível abrir o relatório utilizando:

```cmd
start target\site\jacoco\index.html
```

## 11. Limitações e melhorias futuras

Atualmente, os dados são mantidos em memória e os pagamentos são simulados.

A futura implementação da persistência em banco de dados deverá considerar:

- Controle transacional das operações de estoque.
- Integridade dos dados.
- Unicidade do número do pedido.
- Testes de integração com o banco de dados.
- Tratamento de exceções na camada de persistência.
- Confirmação da compensação de boletos.
- Processamento completo de estornos.

## 12. Conclusão

Os resultados demonstram uma evolução na cobertura dos testes automatizados e na validação das regras de negócio.

A cobertura de linhas superou a meta de 70%, enquanto a cobertura geral de instruções atingiu 90% e a cobertura de ramos atingiu 91%.

As correções realizadas estabelecem uma base para as próximas etapas de persistência de dados e
