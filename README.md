# Projeto Museu Treze de Maio

Sistema desktop desenvolvido em Java para gerenciamento e divulgacao de noticias do Museu Treze de Maio. O sistema permite o cadastro de usuarios, gerenciamento de noticias e categorias, publicacao de conteudos e consulta ao feed de noticias.

Desenvolvido como trabalho academico da disciplina de Laboratorio de Desenvolvimento de Software.

## Tecnologias utilizadas

- Java 21
- JavaFX 21
- Maven
- MySQL 8
- JDBC
- BCrypt (hash de senhas)
- IntelliJ IDEA

## Funcionalidades

### Administrador
- Gerenciar usuarios.
- Cadastrar, editar e desativar usuarios.
- Gerenciar categorias.

### Editor
- Criar e editar noticias.
- Publicar e arquivar noticias.
- Marcar noticias como destaque.

### Leitor
- Realizar cadastro e login.
- Visualizar noticias publicadas.
- Pesquisar noticias por palavras-chave.
- Filtrar noticias por categoria.

## Organizacao do projeto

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
│           └── br/com/museu/projetomuseutrezedemaio/view/
├── config.example.properties
├── pom.xml
└── README.md
```

## Requisitos para execucao

- JDK 21 instalado.
- MySQL Server instalado e em execucao.
- IntelliJ IDEA ou outra IDE compativel com Maven.

## Preparacao do banco de dados

### 1. Criar o banco de dados e as tabelas

Abra o MySQL Workbench, conecte-se ao servidor MySQL e execute o arquivo:

```text
database/create_tables.sql
```

Esse script cria automaticamente o banco de dados `museu_treze_maio` e suas tres tabelas: `usuario`, `categoria` e `noticia`.

Nao e necessario criar o banco de dados manualmente antes de executar esse arquivo.

### 2. Configurar a conexao com o banco

Na raiz do projeto, copie o arquivo `config.example.properties` e renomeie a copia para:

```text
config.properties
```

Configure os dados de acesso ao MySQL:

```properties
db.url=jdbc:mysql://localhost:3306/museu_treze_maio?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.user=root
db.password=SUA_SENHA
```

Substitua `SUA_SENHA` pela senha do usuario MySQL utilizado.

### 3. Criar o administrador inicial

Antes de executar o sistema, abra a classe:

```text
security/CriarAdministradorInicial.java
```

Execute a classe pelo IntelliJ IDEA e informe:

- Nome do administrador.
- E-mail: `admin@museu.com`.
- Senha.

**Importante:** utilize exatamente o e-mail `admin@museu.com`, pois o script de dados utiliza esse endereco para associar as noticias de exemplo ao administrador.

A senha sera armazenada no banco utilizando hash BCrypt.

Essa etapa deve ser realizada uma unica vez para criar o primeiro administrador.

### 4. Inserir os dados iniciais

No MySQL Workbench, execute o arquivo:

```text
database/insert_data.sql
```

Esse script insere:

- As cinco categorias iniciais.
- Tres noticias de exemplo, associadas ao administrador criado anteriormente.

### 5. Executar o projeto

1. Abra o projeto no IntelliJ IDEA.
2. Aguarde o Maven carregar as dependencias.
3. Confira se o MySQL Server esta em execucao.
4. Verifique se o arquivo `config.properties` esta configurado corretamente.
5. Execute a classe `Main.java`.

A tela de login sera apresentada.

## Seguranca

- As senhas dos usuarios sao armazenadas utilizando BCrypt.
- O acesso ao banco de dados utiliza JDBC e PreparedStatement.
- As credenciais de conexao ficam em arquivo externo ao codigo-fonte.
- O sistema possui controle de acesso conforme o perfil do usuario.

## Banco de dados

O banco de dados possui tres tabelas principais:

- **usuario:** armazena os dados dos usuarios, seus perfis e status.
- **categoria:** armazena as categorias das noticias.
- **noticia:** armazena os conteudos publicados, seus autores, categorias e situacoes.
