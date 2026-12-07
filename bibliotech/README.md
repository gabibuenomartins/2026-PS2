# BiblioTech

## 1. O projeto

A BiblioTech é um sistema de gerenciamento de biblioteca pensado para facilitar o controle dos livros e dos empréstimos. O sistema atende principalmente leitores e bibliotecários, ajudando a consultar a disponibilidade dos livros, registrar empréstimos e realizar devoluções.

O problema que o sistema busca resolver é a organização das informações da biblioteca, tornando mais simples saber quais livros estão disponíveis e quais estão emprestados.

## 2. Histórias de usuário

| Código | História de usuário |
|---|---|
| HU01 | Como leitor, quero consultar a disponibilidade de um livro, para saber se posso pegá-lo emprestado sem ir até o balcão. |
| HU02 | Como leitor, quero devolver um livro, para não ficar com pendência na biblioteca. |
| HU03 | Como bibliotecário, quero registrar um empréstimo, para saber quem está com cada exemplar. |
| HU04 | Como bibliotecário, quero cadastrar um livro novo, para que ele possa ser encontrado no sistema. |
| HU05 | Como bibliotecário, quero ver os empréstimos atrasados, para cobrar a devolução. |
| HU06 | Como leitor, quero reservar um livro que esteja emprestado, para poder utilizá-lo quando estiver disponível. |

## 3. Requisitos

### Requisitos funcionais

| Código | Requisito funcional | Veio da |
|---|---|---|
| RF01 | O sistema deve permitir que o bibliotecário cadastre um livro no acervo. | HU04 |
| RF02 | O sistema deve permitir que o bibliotecário cadastre um leitor. | Regra da biblioteca |
| RF03 | O sistema deve permitir que o leitor consulte a disponibilidade de um livro. | HU01 |
| RF04 | O sistema deve permitir que o bibliotecário registre a devolução de um livro. | HU02 |
| RF05 | O sistema deve permitir que o bibliotecário registre o empréstimo de um livro. | HU03 |
| RF06 | O sistema deve permitir que o leitor reserve um livro que esteja emprestado. | HU06 |

### Requisitos não funcionais

| Código | Requisito não funcional |
|---|---|
| RNF01 | A consulta de disponibilidade deve responder em menos de 3 segundos. |
| RNF02 | Somente usuários identificados como bibliotecários podem alterar o acervo. |

## 4. Decisão sobre a relação Bibliotecario–Emprestimo

Um bibliotecário pode registrar vários empréstimos, ou nenhum. Por isso, a multiplicidade do lado de Emprestimo é `0..*`.

Cada empréstimo é registrado por um único bibliotecário. Por isso, a multiplicidade do lado de Bibliotecario é `1`.

### Diagrama de casos de uso

![Diagrama de casos de uso do BiblioTech](docs/casos-de-uso.svg)

### Diagrama de classes

![Diagrama de classes do BiblioTech](docs/classes.svg)

## 5. Ajustes identificados durante a implementacao

Durante a implementacao das classes em Java, dois atributos foram necessarios para representar estados que nao estavam explicitos no diagrama inicial:

- `Livro`: atributo `disponivel`, usado para controlar se o livro esta disponivel para emprestimo.
- `Leitor`: atributo `livrosEmMaos`, usado para controlar quantos livros o leitor possui atualmente emprestados.

Esses atributos foram acrescentados ao codigo porque eram necessarios para implementar as operacoes `estaDisponivel()` e `podePegarEmprestado()`.

No desenvolvimento do BiblioTech, o codigo levou a criacao da classe Biblioteca,
que reune livros, leitores e emprestimos. Essa sexta classe nao aparecia no
diagrama inicial de APS, mas foi necessaria para coordenar as colecoes e as
operacoes da biblioteca.

## 6. Como recriar o banco de dados

Dentro da pasta `bibliotech`, execute:

```bash
sudo mariadb < banco.sql
```

O script cria o banco `bibliotech` e as tabelas `livros`, `leitores` e `emprestimos`, incluindo as chaves estrangeiras usadas para relacionar os empréstimos aos livros e leitores.

Configure as variáveis de ambiente para conectar o sistema ao banco:

```bash
export DB_USER=bibliotech
read -rs -p "Senha do banco: " DB_PASSWORD; echo; export DB_PASSWORD
```

Digite a senha configurada para o usuário do banco quando solicitado. Não compartilhe essa senha.

## Leitores (Aula 48)

O cadastro de leitores passou a morar no banco. O caminho de um leitor, da tabela ate a janela:

| Camada | Arquivo | O que faz |
|---|---|---|
| tabela | `banco.sql` (tabela `leitores`) | guarda nome, matricula (sem repeticao) e limite de emprestimos |
| classe | `Leitor.java` | o leitor em Java, agora com o `id` que o banco deu |
| DAO | `LeitorDAO.java` | cadastra, busca por matricula, lista e exclui |
| regras | `ValidadorLeitor.java` | nome e matricula obrigatorios, limite de 1 a 5 |
| janela | `TelaLeitores.java` | formulario de cadastro e tabela dos leitores |
| teste | `TesteLeitores.java` | verificacoes do RF02 contra o banco |

## Emprestimos (Aula 49)

O emprestimo e a devolucao passaram a morar no banco. Um livro esta disponivel quando nao existe emprestimo dele sem data de devolucao: a disponibilidade e consultada no banco.

| Camada | Arquivo | O que faz |
|---|---|---|
| tabela | `banco.sql` (tabela `emprestimos`) | liga um livro a um leitor, com data da retirada, prazo e data da devolucao |
| regras | `EmprestimoDAO.registrarEmprestimo()` | recusa livro inexistente, leitor inexistente, livro ja emprestado e leitor no limite |
| DAO | `EmprestimoDAO.java` | registra emprestimo, devolucao e renovacao, consulta disponibilidade e lista emprestimos em aberto |
| janela | `TelaEmprestimos.java` | permite emprestar, devolver, renovar e ver quem esta com cada livro |
| teste | `TesteEmprestimos.java` | verifica RF03, RF04, RF05 e renovacao contra o banco |

## O BiblioTech completo (Aula 50)

### Como executar

No Codespace, dentro da pasta `bibliotech`:

```bash
sudo service mariadb start
sudo mariadb < banco.sql
export DB_USER=bibliotech
read -rs -p "Senha do banco: " DB_PASSWORD; echo; export DB_PASSWORD
javac -cp ".:lib/*" *.java
java -cp ".:lib/*" TelaPrincipal
```

A `TelaPrincipal` abre na area de trabalho do Codespace (porta 6080) e tem botoes para Livros, Leitores, Emprestimos e Relatorios.

### Requisitos, onde estao e como verifico

| # | O que o sistema faz | Onde esta | Como verifico |
|---|---|---|---|
| RF01 | cadastrar um livro | `LivroDAO`, `TelaCadastroLivro` | `TesteCorrecoes` |
| RF02 | cadastrar um leitor | `LeitorDAO`, `TelaLeitores` | `TesteLeitores` |
| RF03 | consultar disponibilidade | `EmprestimoDAO.livroDisponivel()`, `RelatorioDAO` | `TesteEmprestimos`, `TesteRelatorios` |
| RF04 | registrar devolucao | `EmprestimoDAO.registrarDevolucao()`, `TelaEmprestimos` | `TesteEmprestimos` |
| RF05 | registrar emprestimo | `EmprestimoDAO.registrarEmprestimo()`, `TelaEmprestimos` | `TesteEmprestimos` |
| HU05 | ver emprestimos atrasados | `RelatorioDAO.emprestimosAtrasados()`, `TelaRelatorios` | `TesteRelatorios` |

Os quatro relatorios sao: Acervo e situacao, Emprestados agora, Atrasados e Por leitor. A tela tambem permite exportar o relatorio exibido para CSV.

### Testes

Dentro da pasta `bibliotech`, execute:

```bash
javac -cp ".:lib/*" *.java
java -cp ".:lib/*" TesteCorrecoes
java -cp ".:lib/*" TesteLeitores
java -cp ".:lib/*" TesteEmprestimos
java -cp ".:lib/*" TesteRelatorios
java TesteRequisitos
```

### O que o BiblioTech ainda nao faz

- RNF02: nao ha login. Qualquer pessoa que abre o sistema pode cadastrar, emprestar e devolver.
- Dois balcoes ao mesmo tempo: o emprestimo pergunta e depois grava, sem transacao.
- Cobrar multa e excluir leitor pela janela.
- A `TelaBiblioteca` da Aula 40 continua no projeto como registro da primeira versao; ela nao usa o banco.

> Uso de IA: usei o ChatGPT para me ajudar a organizar e revisar a documentacao do README.
