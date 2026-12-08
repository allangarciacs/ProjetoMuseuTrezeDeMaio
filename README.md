# Museu Treze de Maio - Modulo de Noticias

## Sobre o projeto

Este projeto foi desenvolvido como trabalho final da disciplina de Laboratorio de Desenvolvimento de Software. O sistema tem como objetivo permitir o gerenciamento e a divulgacao de noticias do Museu Treze de Maio, oferecendo diferentes funcionalidades de acordo com o perfil de acesso de cada usuario.

A aplicacao foi desenvolvida em Java, utilizando JavaFX para a interface grafica e MySQL para o armazenamento dos dados.

## Funcionalidades

- Cadastro e autenticacao de usuarios.
- Controle de acesso por perfil: Administrador, Editor e Leitor.
- Gerenciamento de usuarios pelo administrador.
- Gerenciamento de categorias pelo administrador.
- Cadastro, edicao, publicacao e arquivamento de noticias.
- Marcacao de noticias como destaque.
- Visualizacao de noticias publicadas.
- Pesquisa por palavras-chave.
- Filtro de noticias por categoria.

## Tecnologias utilizadas

- Java 21
- JavaFX 21
- MySQL 8
- JDBC
- Maven
- BCrypt para armazenamento seguro de senhas.

## Requisitos para execucao

Antes de executar o projeto, e necessario ter instalado:

- JDK 21 ou superior.
- MySQL Server 8 ou superior.
- IntelliJ IDEA ou outra IDE compativel com projetos Maven.

O MySQL Workbench e recomendado para facilitar a execucao dos scripts SQL.

## Preparacao do banco de dados

### 1. Criar o banco

Abra o MySQL Workbench e execute:

```sql
CREATE DATABASE museu_treze_maio;
```

### 2. Criar as tabelas

Na pasta `database` do projeto, abra o arquivo `create_tables.sql` e execute todo o seu conteudo.

Esse script cria as tabelas `usuario`, `categoria` e `noticia`, incluindo suas chaves primarias e estrangeiras.

### 3. Inserir as categorias iniciais

Abra e execute o arquivo `database/insert_data.sql`.

Ele insere as categorias iniciais utilizadas pelo sistema.

### 4. Configurar a conexao com o banco

Na raiz do projeto, localize o arquivo `config.example.properties`.

Crie uma copia desse arquivo e renomeie para:

`config.properties`

Edite o arquivo com as credenciais do MySQL instalado na maquina:

```properties
db.url=jdbc:mysql://localhost:3306/museu_treze_maio?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=root
db.password=SUA_SENHA
```

Substitua `SUA_SENHA` pela senha configurada para o usuario do MySQL.

## Criacao do administrador inicial

Apos preparar o banco e configurar a conexao, execute a classe:

`CriarAdministradorInicial.java`

Ela esta localizada no pacote `security`.

Informe o nome, e-mail e senha solicitados no console. O usuario sera cadastrado com o perfil `ADMINISTRADOR`.

A senha sera armazenada utilizando hash BCrypt.

Essa etapa deve ser realizada apenas uma vez para cada banco de dados.

## Execucao do projeto

1. Abra a pasta do projeto no IntelliJ IDEA.
2. Aguarde o Maven carregar e baixar as dependencias.
3. Confira se o MySQL Server esta em execucao.
4. Verifique se o arquivo `config.properties` esta configurado corretamente.
5. Execute a classe `Main.java`.

A tela de login sera apresentada. Utilize o e-mail e a senha do administrador criado anteriormente para acessar o sistema.

## Estrutura do projeto

```text
ProjetoMuseuTrezeDeMaio/
├── database/
│   ├── create_tables.sql
│   └── insert_data.sql
├── src/
│   └── main/
│       ├── java/
│       │   └── br/com/museu/projetomuseutrezedemaio/
│       │       ├── controller/
│       │       ├── dao/
│       │       ├── db/
│       │       ├── model/
│       │       ├── security/
│       │       ├── Main.java
│       │       └── module-info.java
│       └── resources/
│           └── br/com/museu/projetomuseutrezedemaio/
│               └── view/
├── .mvn/
├── config.example.properties
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

## Observacoes

- O banco de dados deve estar em execucao para que o sistema funcione.
- Cada usuario possui permissoes de acordo com seu perfil.
- O cadastro publico cria usuarios com o perfil Leitor.
- Os perfis Administrador e Editor podem ser atribuidos pelo administrador.
- As senhas sao armazenadas em formato hash, utilizando BCrypt.