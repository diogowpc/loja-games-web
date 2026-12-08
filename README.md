# Loja de Games

Aplicação web em Java para gerenciar clientes e compras de uma loja de games. Projeto final da disciplina de Banco de Dados I, do curso de TSI do IFPB, Campus Guarabira.

O foco do trabalho é o banco de dados: o modelo físico em PostgreSQL, uma aplicação com dois CRUDs relacionados e consultas SQL que mostram os dados combinados de várias tabelas.

## Funcionalidades

**Clientes**
- Cadastrar, listar, editar e excluir clientes.
- O CPF é único: o banco recusa dois clientes com o mesmo CPF.

**Compras**
- Cadastrar, listar, editar e excluir compras.
- Cada compra pertence a um cliente já cadastrado e usa uma forma de pagamento (Pix, Boleto, Cartão de crédito ou Cartão de débito). As duas escolhas são feitas em listas na tela de cadastro.
- A listagem mostra o nome do cliente e o tipo de pagamento, não apenas os códigos.

**Relação entre os CRUDs:** a compra depende do cliente. Sem ao menos um cliente cadastrado, não há como registrar uma compra. Por isso, um cliente que já tem compras não pode ser excluído.

**Consultas**

Três páginas, cada uma baseada em uma consulta SQL:

| Página | Rota | O que a consulta faz |
|---|---|---|
| Compras por jogo | `/consultas/compras-jogos` | `INNER JOIN` em 5 tabelas (compra, cliente, forma_pagamento, compra_jogo e jogo), filtrando por status da compra e por parte do título do jogo (`ILIKE`) |
| Faturamento por pagamento | `/consultas/faturamento-pagamento` | `LEFT JOIN` com `GROUP BY`, `COUNT` e `SUM`, mostrando a quantidade de compras e o total vendido em cada forma de pagamento, em ordem decrescente |
| Compras acima da média | `/consultas/compras-acima-media` | Subconsulta no `WHERE` que seleciona as compras com valor maior que a média de todas as compras |

As consultas ficam na classe `ConsultaDAO`.

## Tecnologias

- Java 21
- Spring Boot (Spring Web e Spring JDBC)
- Thymeleaf
- PostgreSQL

## Banco de dados

O script `sql/script.sql` cria as 13 tabelas do modelo:

- Tabelas principais: `cliente`, `forma_pagamento`, `jogo`, `genero`, `desenvolvedora`, `fornecedor`, `compra` e `aluguel`.
- Tabelas associativas, que resolvem as relações N:N: `compra_jogo`, `aluguel_jogo`, `jogo_genero`, `jogo_desenvolvedora` e `jogo_fornecedor`.

O script também cadastra as quatro formas de pagamento. A aplicação implementa os CRUDs de `cliente` e `compra`.

O script `sql/dados_exemplo.sql` cadastra gêneros, jogos, clientes e compras com os jogos comprados. Esses dados são necessários para as consultas, porque a aplicação ainda não tem tela para cadastrar jogos. Ele pode ser executado mais de uma vez sem duplicar as compras.

## Como executar

Pré-requisitos: Java 21 ou superior e PostgreSQL instalados.

1. Crie um banco chamado `loja_games`:
   ```sql
   CREATE DATABASE loja_games;
   ```
2. Conectado a esse banco, execute `sql/script.sql` e, em seguida, `sql/dados_exemplo.sql`.
3. Em `src/main/resources/application.properties`, ajuste o usuário e a senha do seu PostgreSQL:
   ```
   spring.datasource.url=jdbc:postgresql://localhost:5432/loja_games
   spring.datasource.username=postgres
   spring.datasource.password=SUA_SENHA
   ```
4. Execute a classe `LojaGamesApplication` pelo VS Code ou pela sua IDE. Se tiver o Maven instalado, também funciona:
   ```
   mvn spring-boot:run
   ```
5. Acesse http://localhost:8080.

## Estrutura do projeto

```
sql/                         scripts do banco (criação das tabelas e dados de exemplo)
src/main/java/.../
    model/                   classes que representam as tabelas
    dao/                     acesso ao banco (SQL com JdbcClient), incluindo ConsultaDAO
    dto/                     objetos usados para exibir o resultado de JOINs e agregações
    controller/              recebe as requisições e escolhe a página
src/main/resources/
    templates/               páginas HTML (Thymeleaf)
    static/css/              estilos
```

## Autor

Diogo Wescley