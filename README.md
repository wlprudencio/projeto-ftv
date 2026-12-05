# CT Futvôlei

Sistema de gestão para um centro de treinamento de futvôlei: cadastro de alunos, professores e turmas, e agendamento de aulas por nível (iniciante, intermediário e avançado).

> O código da aplicação fica na pasta [`futvolei/`](futvolei).

## Funcionalidades

- Criação de conta e login (senhas guardadas com BCrypt)
- Painel com totais de alunos, professores, turmas e agendamentos
- Cadastro, edição e exclusão de alunos, com validação dos campos
- Lista de agendamentos
- API REST de turmas e agendamentos, documentada com Swagger

## Tecnologias

- Java 21 e Spring Boot 3.3 (Web, Data JPA, Validation, Security)
- Thymeleaf e Bootstrap 5
- MySQL 8, ou H2 em memória no perfil de desenvolvimento
- SpringDoc OpenAPI (Swagger)
- JUnit 5 e MockMvc
- Docker e Docker Compose

## Como rodar

Todos os comandos abaixo são executados dentro da pasta `futvolei/`.

### Opção 1: sem instalar banco (perfil `dev`, H2 em memória)

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

No Windows (PowerShell): `.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"`

Os dados somem quando a aplicação para. O console do banco fica em http://localhost:8080/h2-console.

### Opção 2: com MySQL no Docker

```bash
docker compose up --build
```

Esse comando sobe o MySQL (exposto na porta 3307 da máquina) e a aplicação.

### Opção 3: MySQL já instalado na máquina

Ajuste as variáveis `DB_HOST`, `DB_PORT`, `DB_USER` e `DB_PASSWORD`, ou mantenha os padrões: `localhost`, `3307`, `root` e `root`. Depois rode:

```bash
./mvnw spring-boot:run
```

## Endereços

| Página | URL |
|---|---|
| Início | http://localhost:8080 |
| Login / criar conta | http://localhost:8080/auth/login |
| Swagger (API) | http://localhost:8080/swagger-ui.html |

## Testes

```bash
./mvnw test
```

Os testes usam H2 em memória e cobrem o seguinte:
- páginas públicas e redirecionamento para o login;
- criação de conta e login, incluindo senha errada e senhas que não conferem;
- cadastro, edição e exclusão de aluno, e validação do formulário;
- respostas da API e do Swagger.
