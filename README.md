# Xands Burger · Sistema de pedidos

Projeto Integrador do 2º período de Análise e Desenvolvimento de Sistemas.
Sistema de pedidos para a **Xands Burger**, uma hamburgueria de Recife.

**Equipe Four Zé:** Antonio Sena · João Victor Omena · João Lúcio Carneiro

🔗 **Demonstração online:** https://tonysena1904-coder.github.io/xands-burger-treina/
(versão sem banco, com as mesmas regras e dados de exemplo; ao recarregar a página, tudo volta ao início)

![Tela Fazer pedido](diagramas/m1-cardapio.png)

## O que o projeto faz

O projeto junta duas disciplinas do período num sistema só:

| Parte | Disciplina | O que é |
| --- | --- | --- |
| Banco `xands_burger_v2` | Banco de Dados | 10 tabelas MySQL com chaves, CHECK, UNIQUE e ON DELETE CASCADE |
| Classes de POO | Programação Orientada a Objetos | Pessoa, Cliente, Funcionario, Categoria, ItemCardapio, Hamburguer, Bebida, Pedido, PedidoItem, Pagamento, com as regras de negócio |
| MVP | Projeto Integrador | 19 classes novas que ligam as classes de POO ao MySQL, mais um site |

Caminho de um pedido:

```
Site (HTML)  →  Java (classes de POO conferem as regras)  →  MySQL (xands_burger_v2)
```

As classes de POO e o banco foram usados **sem alteração**: as classes novas só fazem a ligação.

## Funcionalidades

- Cardápio por categoria, com hambúrgueres e bebidas
- Fazer pedido para um cliente (ou cadastrar um cliente novo na hora)
- Pagar o pedido (Pix, Cartão ou Dinheiro): o status muda de ABERTO para PAGO
- Painel de pedidos e lista de pagamentos
- Cadastro e remoção de pessoas, categorias e itens
- Regras de negócio com mensagem na tela, por exemplo:
  - o mesmo item não entra duas vezes no pedido
  - pedido pago não pode ser removido nem pago de novo
  - cliente com pedidos não pode ser removido
  - categoria com itens não pode ser removida

## Diagramas

**Modelo lógico do banco**

![Modelo lógico](diagramas/modelo-logico.png)

**Classes de POO**

![Classes do domínio](diagramas/classes-dominio.png)

**Classes de integração (MVP)**

![Classes de integração](diagramas/classes-integracao.png)

## Estrutura das pastas

```
xands-burger/
├── index.html          → demonstração online (GitHub Pages)
├── src/                → código Java (classes de POO + classes do MVP)
├── site/               → site usado pelo servidor Java
├── banco/
│   ├── Xands_v2.sql        → cria o banco xands_burger_v2 com os dados de exemplo
│   └── permissao_site.sql  → cria o usuário que o site usa no MySQL
├── lib/                → coloque aqui o driver do MySQL (.jar)
├── diagramas/          → imagens do modelo lógico, das classes e das telas
├── rodar.sh            → liga o sistema no Mac/Linux
├── rodar.bat           → liga o sistema no Windows
└── terminal.sh         → abre a versão de menu no Terminal (POO)
```

## Como rodar com o banco de verdade

Precisa de **Java 17 ou mais novo** e **MySQL 8**.

1. No MySQL Workbench, rode `banco/Xands_v2.sql` (cria o banco) e depois `banco/permissao_site.sql` (cria o usuário do site).
2. Baixe o driver [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) e coloque o arquivo `.jar` na pasta `lib`.
3. No Terminal, dentro da pasta do projeto:
   ```
   chmod +x rodar.sh
   ./rodar.sh
   ```
4. Abra **http://localhost:8080** no navegador.

O usuário e a senha do MySQL usados pelo site (`xands` / `xands123`) são só para teste no próprio computador e ficam em `src/Conexao.java`.

## Tecnologias

Java 17 (com o servidor HTTP do próprio Java, sem framework) · JDBC · MySQL 8 · HTML, CSS e JavaScript
