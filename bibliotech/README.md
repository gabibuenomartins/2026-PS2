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

Para recriar o banco de dados e a tabela de livros, execute no terminal:

```bash
sudo mariadb < banco.sql
```

O script `banco.sql` cria o banco `bibliotech` e a tabela `livros`, com os campos `id`, `titulo`, `autor`, `ano` e `capa`.

Configure as variáveis de ambiente para conectar o sistema ao banco:

```bash
export DB_USER=bibliotech
export DB_PASSWORD='SUA_SENHA'
```

Substitua `SUA_SENHA` pela senha configurada para o usuário do banco de dados.

## 7. Correções realizadas na Aula 47

| Problema identificado | Correção realizada |
|---|---|
| Livro novo não iniciava disponível | Inicialização do atributo `disponivel` como `true` na classe `Livro`. |
| Cadastro de livro precisava de uma tela própria | Criação da classe `TelaCadastroLivro`, com validação e salvamento. |
| Falhas de conexão eram apresentadas como livro não encontrado | Tratamento de exceções de persistência na busca por ID. |
| Busca por título não tratava corretamente falhas de conexão | Tratamento de exceções de persistência na busca por título. |

## 8. Testes

Os testes das correções da Aula 47 foram executados com sucesso:

- TesteCorrecoes: 5 testes aprovados.
- TesteRequisitos: 17 testes aprovados e 0 falhas.

> Uso de IA: usei o ChatGPT para me ajudar a organizar e revisar a documentacao do README.

## Leitores (Aula 48)

O cadastro de leitores passou a morar no banco. O caminho de um leitor, da tabela ate a janela:

| Camada | Arquivo | O que faz |
|---|---|---|
| tabela | `banco.sql` (tabela `leitores`) | guarda nome, matricula (sem repeticao) e limite de emprestimos |
| classe | `Leitor.java` | o leitor em Java, agora com o `id` que o banco deu |
| DAO | `LeitorDAO.java` | cadastra, busca por matricula, lista e exclui |
| regras | `ValidadorLeitor.java` | nome e matricula obrigatorios, limite de 1 a 5 |
| janela | `TelaLeitores.java` | formulario de cadastro e tabela dos leitores |
| teste | `TesteLeitores.java` | 7 verificacoes do RF02 contra o banco |

Para conferir:

```
sudo mariadb < banco.sql
javac -cp ".:lib/*" *.java
java -cp ".:lib/*" TesteLeitores
java -cp ".:lib/*" TelaLeitores
```

O que ainda falta: registrar emprestimo e devolucao no banco (hoje eles so existem na memoria, na `TelaBiblioteca`) e os relatorios.

## Emprestimos (Aula 49)

O emprestimo e a devolucao passaram a morar no banco. Um livro esta disponivel quando nao existe emprestimo dele sem data de devolucao: a disponibilidade deixou de ser um atributo e virou uma pergunta ao banco.

| Camada | Arquivo | O que faz |
|---|---|---|
| tabela | `banco.sql` (tabela `emprestimos`) | liga um livro a um leitor, com a data da retirada, o prazo e a data da devolucao; duas chaves estrangeiras |
| regras | `EmprestimoDAO.registrarEmprestimo()` | recusa, com o motivo: livro que nao existe, leitor que nao existe, livro ja emprestado, leitor no limite |
| DAO | `EmprestimoDAO.java` | registra emprestimo, devolucao e renovacao, responde se um livro esta disponivel, lista os emprestados agora |
| janela | `TelaEmprestimos.java` | o balcao: emprestar, devolver, renovar e ver quem esta com cada livro |
| acervo | `TelaLivros.java` | exibe a coluna `Situacao` (disponivel ou emprestado) consultando o `EmprestimoDAO` |
| teste | `TesteEmprestimos.java` | 19 verificacoes de RF03, RF04, RF05 e renovacao contra o banco |

## O BiblioTech completo (Aula 50)

As secoes 6 a 8, acima, descrevem a primeira versao do sistema (Aula 41), que trabalhava so na memoria. Esta secao descreve o sistema como ele e hoje, com banco de dados.

### Como executar

No Codespace, dentro da pasta `bibliotech`:

```
sudo service mariadb start
sudo mariadb < banco.sql
export DB_USER=bibliotech
read -rs -p "Senha do banco: " DB_PASSWORD; echo; export DB_PASSWORD
javac -cp ".:lib/*" *.java
java -cp ".:lib/*" TelaPrincipal
```

A `TelaPrincipal` abre na area de trabalho do Codespace (porta 6080) e tem um botao para cada janela: Livros, Leitores, Emprestimos e Relatorios.

### Requisitos, onde estao e como verifico

| # | O que o sistema faz | Onde esta | Como verifico |
|---|---|---|---|
| RF01 | cadastrar um livro | `LivroDAO`, `TelaCadastroLivro` | `TesteCorrecoes` |
| RF02 | cadastrar um leitor | `LeitorDAO`, `TelaLeitores` | `TesteLeitores` |
| RF03 | consultar a disponibilidade de um livro | `EmprestimoDAO.livroDisponivel()`; relatorio Acervo e situacao | `TesteEmprestimos`, `TesteRelatorios` |
| RF04 | registrar a devolucao | `EmprestimoDAO.registrarDevolucao()`, `TelaEmprestimos` | `TesteEmprestimos` |
| RF05 | registrar o emprestimo | `EmprestimoDAO.registrarEmprestimo()`, `TelaEmprestimos` | `TesteEmprestimos` |
| HU05 | ver os emprestimos atrasados | `RelatorioDAO.emprestimosAtrasados()`, `TelaRelatorios` | `TesteRelatorios` |

Os quatro relatorios: Acervo e situacao, Emprestados agora, Atrasados e Por leitor.

Exportacao em CSV (Nivel A): na `TelaRelatorios`, clique em **Salvar CSV** para exportar o relatorio exibido na tela para `relatorio_<nome>.csv` na pasta `bibliotech/` (ignorado pelo Git via `.gitignore`).

Para rodar todos os testes:

```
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


## Persistência de Dados (Aula 42)

O BiblioTech utiliza **MariaDB** como sistema gerenciador de banco de dados e **JDBC** para a comunicação entre Java e o banco.

- **`Conexao.java`**: centraliza a abertura da conexão JDBC com o banco `bibliotech`, utilizando as configurações fornecidas por `ConfiguracaoBanco`.
- **`LivroDAO.java`**: concentra o acesso à tabela `livros`, utilizando `PreparedStatement` para executar comandos SQL com parâmetros.
- **Operações disponíveis**:
  - `adicionarLivro(titulo, autor, ano)`: insere um livro.
  - `atualizarLivro(id, titulo, autor, ano)`: atualiza os dados do livro identificado pelo ID.
  - `excluirLivro(id)`: remove o livro identificado pelo ID.
  - `buscarLivroPorId(id)`, `buscarLivrosPorTitulo(titulo)` e `listarLivros()`: consultam os livros.

### Configuração das credenciais

Com o serviço MariaDB iniciado, configure as variáveis no mesmo terminal em que os comandos Java serão executados:

```bash
sudo service mariadb start
export DB_USER=bibliotech
read -rs -p "Senha do banco: " DB_PASSWORD
echo
export DB_PASSWORD
```

A senha deve ser a configurada localmente para o usuário do banco. **Não coloque credenciais no código-fonte nem no GitHub.** As variáveis precisam ser configuradas novamente em cada novo terminal.

### Como testar

Dentro da pasta `bibliotech`, execute:

```bash
javac -cp ".:lib/*" *.java
java -cp ".:lib/*" TesteConexao
java -cp ".:lib/*" TesteLivroDAO
```

O teste `TesteLivroDAO` cria três livros de demonstração com identificadores de título exclusivos, atualiza o primeiro, exclui o segundo e testa atualização/exclusão de um identificador inexistente. Ao final, dois livros de demonstração permanecem no banco.

Para conferir os dados diretamente no MariaDB:

```bash
mariadb -u bibliotech -p bibliotech
```

```sql
SELECT id, titulo, autor, ano FROM livros ORDER BY id;
EXIT;
```

Para verificar a persistência, encerre a execução Java e consulte novamente a tabela. Os registros devem continuar armazenados.

### Evidências da Aula 42

As capturas reais de tela devem ser salvas na pasta `evidencias/`:

1. `01-insercao.png`: os três livros inseridos e seus IDs.
2. `02-atualizacao-exclusao.png`: título atualizado e registro excluído.
3. `03-persistencia.png`: consulta após encerrar o programa Java, mostrando os dois registros restantes.

As imagens devem ser capturadas no Codespace após executar os testes; não devem ser substituídas por imagens ilustrativas.
