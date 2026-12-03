# BiblioTech
​
Sistema de emprestimo de livros para a biblioteca do campus.

## Executar a interface

Inicie o MariaDB e, na raiz do repositório, compile e execute a janela
principal. As variáveis locais de conexão ficam em `bibliotech/.env`:

```sh
mkdir -p /tmp/bibliotech-build
javac -cp "bibliotech/lib/*" -d /tmp/bibliotech-build bibliotech/*.java
set -a
. bibliotech/.env
set +a
java -cp "/tmp/bibliotech-build:bibliotech/lib/*" TelaBiblioteca
```

A interface permite consultar o acervo, emprestar e devolver livros. Ela inicia
com livros e leitores de demonstração; os dados ficam na memória e voltam ao
estado inicial quando o programa é reiniciado. O botão **Consultar livros**
abre a janela JDBC com os registros persistidos no MariaDB. O Codespace
encaminha a porta 6080 para a área de trabalho remota.

​
## 1. O projeto
​
(escreva aqui, com as suas palavras: quem e o cliente, qual problema o sistema resolve e para quem)

## 2. Historias de usuario
​
| # | Historia de usuario |
|---|---|
| HU01 | Como leitor, quero consultar a disponibilidade de um livro, para saber se posso pega-lo emprestado sem ir ate o balcao. |
| HU02 | Como leitor, quero devolver um livro, para nao ficar com pendencia na biblioteca. |
| HU03 | Como bibliotecaria, quero registrar um emprestimo, para saber quem esta com cada exemplar. |
| HU04 | Como bibliotecaria, quero cadastrar um livro novo, para que ele possa ser encontrado no sistema. |
| HU05 | Como bibliotecaria, quero ver os emprestimos atrasados, para cobrar a devolucao. |
| HU06 | Como leitor, quero reservar um livro, para levar e pegar emprestado. |

## 3. Requisitos
​
### Requisitos funcionais
​
| # | Requisito funcional | Veio da |
|---|---|---|
| RF01 | O sistema deve permitir que a bibliotecaria cadastre um livro no acervo. | HU04 |
| RF02 | O sistema deve permitir que a bibliotecaria cadastre um leitor. | regra de acesso: so quem tem cadastro leva livro |
| RF03 | O sistema deve permitir que o leitor consulte a disponibilidade de um livro. | HU01 |
| RF04 | O sistema deve permitir que a bibliotecaria registre a devolucao de um livro. | HU02 |
| RF05 | O sistema deve permitir que a bibliotecaria registre o emprestimo de um livro. | HU03 |
| RF06 | O sistema deve reservar um livro | (de onde veio) |
​
### Requisitos nao funcionais
​
| # | Requisito nao funcional |
|---|---|
| RNF01 | A consulta de disponibilidade deve responder em menos de 3 segundos. |
| RNF02 | Somente usuarios identificados como bibliotecarios podem alterar o acervo. |

## 4. Diagramas (feitos em APS)
​
### Casos de uso
​
![Diagrama de casos de uso do BiblioTech](docs/casos-de-uso.svg)
​
### Classes
​
![Diagrama de classes do BiblioTech](docs/classes.svg)

## 5. O que o codigo devolveu ao diagrama (Aula 37)

- Livro ganhou o atributo disponivel: boolean, porque estaDisponivel() precisa.
- Leitor ganhou livrosEmMaos: int, porque podePegarEmprestado() compara com o limite.

## 6. Executar os testes

Dentro de `bibliotech/`, compile e execute os testes do modelo:

```sh
mkdir -p /tmp/bibliotech-build
javac -d /tmp/bibliotech-build *.java
java -cp /tmp/bibliotech-build TesteBiblioteca
java -cp /tmp/bibliotech-build TesteRequisitos
```

Para abrir a interface, use `java TelaBiblioteca` no Codespace com a área de
trabalho remota disponível na porta 6080.

## 7. Verificação dos requisitos

`TesteRequisitos` executa 12 verificações: cadastro e busca de livro e leitor,
disponibilidade, empréstimo, limite do leitor, devolução e rejeição de operações
inválidas. Resultado esperado: **12 passaram, 0 falharam**.

| Requisito | Verificação | Resultado |
|---|---|---|
| RF01 | Livro cadastrado aparece na busca. | OK |
| RF02 | Leitor cadastrado aparece na busca. | OK |
| RF03 | Livro novo está disponível e título ausente não é encontrado. | OK |
| RF04 | Devolução ativa é aceita, reabre disponibilidade e não pode ser repetida. | OK |
| RF05 | Empréstimo válido é aceito; indisponibilidade e limite são respeitados. | OK |
| RF06 | Reserva de livro. | Ainda não implementado. |

## 8. Limites conhecidos

- **HU05:** o sistema não lista empréstimos atrasados nem calcula atraso.
- **HU06 / RF06:** não há reserva de livros.
- **RF01 / RF02:** a interface não oferece formulários para cadastrar livros ou
  leitores; inicia com dados de demonstração.
- **RNF02:** não há autenticação nem controle de perfil de bibliotecário na tela.
- A `TelaBiblioteca` ainda usa a `Biblioteca` em memória; seus dados voltam ao
  estado inicial quando o programa é fechado. A janela separada `TelaLivros`
  consulta os dados persistidos por meio do `LivroDAO`.
- A busca de livros exige o título exato, inclusive maiúsculas e minúsculas.

## 9. Persistência de livros

`LivroDAO` oferece operações JDBC para adicionar, atualizar e excluir livros
na tabela `livros` (colunas `id`, `titulo`, `autor` e `ano`). Cada método usa
`PreparedStatement` e retorna `true` quando o banco informa que ao menos um
registro foi alterado. O arquivo `sql/setup.sql.example` mantém os comandos
para criar o banco, o usuário e a tabela, além de inserir os três livros de
referência somente quando seus títulos ainda não existem. Os IDs são gerados
pelo banco e podem variar entre ambientes.

A conexão atual está configurada para MariaDB em `localhost:3306/bibliotech`.
Ela lê as credenciais das variáveis de ambiente `DB_USER` e `DB_PASSWORD`. O
driver está em `lib/mariadb-java-client.jar`. Para instalar e copiar o driver
no Codespace, a partir da raiz do repositório:

```sh
sudo apt-get update
sudo apt-get install -y libmariadb-java
cp /usr/share/java/mariadb-java-client.jar bibliotech/lib/
```

O arquivo de preparação é um modelo: substitua o marcador de senha antes de
executá-lo e nunca salve uma senha real nele. As credenciais deste ambiente
ficam no arquivo local ignorado `bibliotech/.env`.

A classe `Livro` possui um campo `id` para representar o identificador gerado
pelo banco, além do construtor original usado pelos livros em memória. O
`LivroDAO` inclui os métodos JDBC para listar e buscar livros como objetos.

Para validar a conexão no Codespace, a partir da raiz do repositório:

```sh
mkdir -p /tmp/bibliotech-build
javac -cp bibliotech/lib/mariadb-java-client.jar \
  -d /tmp/bibliotech-build bibliotech/*.java
set -a
. bibliotech/.env
set +a
java -cp "/tmp/bibliotech-build:bibliotech/lib/mariadb-java-client.jar" TesteConexao
```

Com o banco e a tabela preparados, execute uma vez o desafio CRUD:

```sh
java -cp "/tmp/bibliotech-build:bibliotech/lib/mariadb-java-client.jar" TesteLivroDAO
```

O teste adiciona `O Pequeno Príncipe` e `O Hobbit`, atualiza o primeiro e
exclui o segundo. A consulta SQL no teste serve apenas para localizar IDs e
confirmar os resultados; INSERT, UPDATE e DELETE passam pelo `LivroDAO`.

`TelaBiblioteca` continua usando a `Biblioteca` em memória. A nova janela
`TelaLivros` consulta os livros persistidos por meio do `LivroDAO`.

## 10. Consulta de livros

`LivroDAO.listarLivros()` consulta as colunas `id`, `titulo`, `autor` e `ano`
com JDBC, percorre o `ResultSet` e devolve uma `List<Livro>`. O identificador
do banco é guardado no objeto `Livro`, sem alterar o construtor usado pela
biblioteca em memória. A consulta está ordenada pelo título. `TesteListarLivros`
exibe os livros publicados a partir de 2000; compile com o driver MariaDB no
classpath e carregue as variáveis de `bibliotech/.env`, como no comando de
`TesteConexao` acima.

## 11. Busca por identificador

`LivroDAO.buscarLivroPorId(int id)` utiliza `WHERE id = ?` e `setInt()` para
consultar um único registro. Retorna um objeto `Livro` ou `null` se não
encontrar o ID. `TesteBuscarLivro` permite repetir buscas até receber `0` e
exibe os atributos do objeto; a consulta usa o mesmo classpath JDBC e as
mesmas variáveis de ambiente de `TesteConexao`.

## 12. Janela de consulta de livros

`TelaLivros` apresenta ID, título, autor e ano em uma tabela não editável.
Abra-a pelo botão **Consultar livros** na `TelaBiblioteca` ou execute sua
classe diretamente. Use **Atualizar listagem** ou **Mostrar todos** para
consultar novamente o MariaDB, ou informe um ID positivo para buscar um
registro específico.
Compile e execute a partir da raiz do repositório, com o MariaDB ativo:

```sh
mkdir -p /tmp/bibliotech-build
javac -cp "bibliotech/lib/*" -d /tmp/bibliotech-build bibliotech/*.java
set -a
. bibliotech/.env
set +a
java -cp "/tmp/bibliotech-build:bibliotech/lib/*" TelaLivros
```

Essa janela é separada da `TelaBiblioteca`, que continua demonstrando os
empréstimos em memória.

### Busca parcial por título

O campo **Título** pesquisa trechos do título com `LIKE` e
`PreparedStatement`; todos os resultados são exibidos em ordem alfabética.
Pressionar Enter inicia a busca, **Limpar título** esvazia o campo e
**Mostrar todos** restaura a listagem completa.