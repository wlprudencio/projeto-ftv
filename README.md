<h1 align="center">☀️ CT Futvôlei</h1>

<p align="center">
  Sistema de gestão para um centro de treinamento de futvôlei<br>
  <em>"Um lugar de sorrisos e aprendizado"</em>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white" alt="Java 21">
  <img src="https://img.shields.io/badge/Spring%20Boot-3.3-6DB33F?logo=springboot&logoColor=white" alt="Spring Boot 3.3">
  <img src="https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white" alt="MySQL 8">
  <img src="https://img.shields.io/badge/Thymeleaf-Bootstrap%205-7952B3?logo=bootstrap&logoColor=white" alt="Thymeleaf + Bootstrap 5">
  <img src="https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white" alt="Docker Compose">
  <img src="https://img.shields.io/badge/testes-35%20passando-brightgreen" alt="Testes">
</p>

<p align="center">
  <img src="docs/screenshots/inicio.png" alt="Página inicial do CT Futvôlei" width="850">
</p>

---

## 📌 Sumário

- [A ideia](#-a-ideia)
- [Funcionalidades](#-funcionalidades)
- [Telas](#-telas)
- [Tecnologias](#-tecnologias)
- [Como rodar](#-como-rodar)
- [Como entrar no sistema](#-como-entrar-no-sistema)
- [API REST](#-api-rest)
- [Testes](#-testes)
- [Estrutura do projeto](#-estrutura-do-projeto)
- [Próximos passos](#-próximos-passos)
- 🧭 [Guia completo: rodar, usar e entender o código](docs/GUIA.md)

---

## 💡 A ideia

Um CT (centro de treinamento) de futvôlei costuma controlar tudo pelo WhatsApp e por planilha: quem é aluno, quem dá aula, em que turma cada um está e quando é a próxima aula. A ideia do **CT Futvôlei** é juntar isso num sistema só.

- **Alunos:** cadastro com CPF, email e telefone, e status ativo ou inativo.
- **Professores:** cada um com a sua especialidade e o seu CREF.
- **Turmas:** organizadas por **nível** (iniciante, intermediário e avançado), dia da semana, horário, quadra e limite de vagas.
- **Agendamentos:** aulas com data, hora, local e status (agendado, confirmado ou cancelado).

Além de resolver um problema real, o projeto é o meu laboratório de **back-end com Java e Spring Boot**. Nele pratiquei, na prática:
- modelagem de entidades e relacionamentos com JPA;
- regras de negócio nos services (por exemplo, turma cheia ou agendamento no passado);
- segurança de senhas com BCrypt;
- páginas com Thymeleaf e uma API REST documentada;
- banco em container com Docker;
- testes automatizados.

---

## ✨ Funcionalidades

- 🔐 **Criação de conta e login.** A senha é guardada com hash BCrypt, nunca em texto puro.
- 🛡️ **Páginas restritas.** Quem não está logado é redirecionado para o login.
- 📊 **Painel** com o total de alunos, professores, turmas e agendamentos.
- 👥 **CRUD de alunos** (cadastrar, listar, editar e excluir), com validação de CPF, email, telefone e senha.
- 🏐 **Turmas** por nível, dia, horário e quadra: criar, editar, excluir e **matricular alunos**, com barra de vagas. O sistema não deixa matricular numa turma cheia nem reduzir as vagas para menos que o número de alunos matriculados.
- 🧑‍🏫 **CRUD de professores** com especialidade, CREF e status. Um professor que ainda é responsável por alguma turma não pode ser excluído.
- 📅 **Agendamentos de aulas:** agendar, editar, confirmar, cancelar e excluir, com filtro de próximas aulas. Professor, nível e quadra vêm da turma se ficarem em branco. O sistema não deixa agendar no passado nem marcar duas aulas no mesmo horário na mesma quadra ou com o mesmo professor.
- 🔌 **API REST** de turmas e agendamentos (matrícula, confirmar e cancelar aula). Exige login e devolve os erros em JSON, com o status HTTP certo e a mensagem.
- 📖 **Swagger:** documentação interativa da API.
- 🐳 **Docker Compose:** sobe o banco e a aplicação com um comando.

---

## 🖼️ Telas

| Login | Painel |
|---|---|
| ![Tela de login](docs/screenshots/login.png) | ![Painel com totais](docs/screenshots/painel.png) |

| Alunos | Cadastro de aluno |
|---|---|
| ![Lista de alunos](docs/screenshots/alunos.png) | ![Formulário de cadastro de aluno](docs/screenshots/cadastro-aluno.png) |

| Turmas | Turma: vagas e alunos matriculados |
|---|---|
| ![Lista de turmas](docs/screenshots/turmas.png) | ![Detalhe da turma com matrícula de alunos](docs/screenshots/turma-detalhe.png) |

| Professores | Cadastro de professor |
|---|---|
| ![Lista de professores](docs/screenshots/professores.png) | ![Formulário de cadastro de professor](docs/screenshots/cadastro-professor.png) |

| Agendamentos | Agendar aula |
|---|---|
| ![Lista de agendamentos](docs/screenshots/agendamentos.png) | ![Formulário para agendar aula](docs/screenshots/cadastro-agendamento.png) |

| API (Swagger) |
|---|
| ![Swagger da API](docs/screenshots/swagger.png) |

---

## 🛠️ Tecnologias

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 21 |
| Framework | Spring Boot 3.3 (Web, Data JPA, Validation, Security) |
| Páginas | Thymeleaf + Bootstrap 5 + Bootstrap Icons |
| Banco de dados | MySQL 8 (produção) · H2 em memória (desenvolvimento e testes) |
| Documentação da API | SpringDoc OpenAPI (Swagger UI) |
| Testes | JUnit 5 + MockMvc + AssertJ |
| Infraestrutura | Docker + Docker Compose |
| Build | Maven (com Maven Wrapper) |

> 📘 Novo no projeto? O [guia](docs/GUIA.md) explica como rodar, a ordem de uso, a arquitetura e onde fica cada regra de negócio.

---

## 🚀 Como rodar

Primeiro, clone o repositório:

```bash
git clone https://github.com/wlprudencio/projeto-ftv.git
cd projeto-ftv
```

### Opção 1: Docker (recomendado)

É preciso ter o Docker Desktop aberto. Depois rode:

```bash
docker compose up --build
```

O comando sobe o **MySQL** (porta `3307` da máquina) e a **aplicação** (porta `8080`). Os dados ficam salvos num volume do Docker.

Para desligar:

```bash
docker compose down
```

### Opção 2: sem instalar nada (perfil `dev`, banco H2 em memória)

É preciso ter só o Java 21:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

No Windows (PowerShell):

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

> Nesse modo os dados somem quando a aplicação para. O console do banco fica em http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:futvolei`, usuário `sa`, sem senha).

### Opção 3: com um MySQL já instalado

A aplicação lê o banco destas variáveis de ambiente (entre parênteses, o valor padrão):

| Variável | Padrão |
|---|---|
| `DB_HOST` | `localhost` |
| `DB_PORT` | `3307` |
| `DB_NAME` | `futvolei` (o banco é criado automaticamente) |
| `DB_USER` | `root` |
| `DB_PASSWORD` | `root` |

Depois de ajustar, rode:

```bash
./mvnw spring-boot:run
```

---

## 🔑 Como entrar no sistema

O sistema **não vem com usuário pronto**: o primeiro passo é criar a sua conta.

1. Com a aplicação rodando, acesse **http://localhost:8080**.
2. Clique em **Criar conta** (ou acesse http://localhost:8080/auth/registro).
3. Informe um **email** e uma **senha de no mínimo 8 caracteres**, e confirme a senha.
4. Você volta para a tela de **login**. Entre com o mesmo email e senha.
5. Pronto: você cai no **Painel**, e o menu passa a mostrar **Alunos**, **Turmas**, **Professores** e **Agendamentos**.

| Página | Endereço | Precisa de login? |
|---|---|---|
| Início | http://localhost:8080 | Não |
| Criar conta | http://localhost:8080/auth/registro | Não |
| Login | http://localhost:8080/auth/login | Não |
| Painel | http://localhost:8080/home | Sim |
| Alunos | http://localhost:8080/alunos | Sim |
| Turmas | http://localhost:8080/turmas | Sim |
| Professores | http://localhost:8080/professores | Sim |
| Agendamentos | http://localhost:8080/agendamentos | Sim |
| Meu perfil | http://localhost:8080/auth/perfil | Sim |
| Swagger (API) | http://localhost:8080/swagger-ui.html | Não |

---

## 🔌 API REST

A documentação completa e interativa fica em **http://localhost:8080/swagger-ui.html** (aberta a todos).

> 🔒 **A API exige login.** Entre pelo sistema no navegador e use o Swagger na mesma janela: o cookie da sessão vai junto. Sem login, a API responde `401`.

Os principais endpoints são:

| Método | Endpoint | Descrição |
|---|---|---|
| `GET` | `/api/turmas` | Lista as turmas |
| `POST` | `/api/turmas` | Cria uma turma |
| `PUT` | `/api/turmas/{id}` | Atualiza uma turma |
| `DELETE` | `/api/turmas/{id}` | Exclui uma turma |
| `POST` | `/api/turmas/{turmaId}/matricular/{alunoId}` | Matricula um aluno na turma |
| `DELETE` | `/api/turmas/{turmaId}/remover/{alunoId}` | Remove um aluno da turma |
| `GET` | `/api/agendamentos` | Lista os agendamentos |
| `POST` | `/api/agendamentos` | Cria um agendamento (recusa data no passado e conflito de horário) |
| `GET` | `/api/agendamentos/data/{yyyy-MM-dd}` | Agendamentos de uma data |
| `GET` | `/api/agendamentos/nivel/{nivel}` | Agendamentos por nível (`INICIANTE`, `INTERMEDIARIO`, `AVANCADO`) |
| `POST` | `/api/agendamentos/{id}/confirmar` | Confirma a aula |
| `POST` | `/api/agendamentos/{id}/cancelar` | Cancela a aula (o registro continua) |
| `DELETE` | `/api/agendamentos/{id}` | Exclui um agendamento |

Quando algo dá errado, a resposta explica o motivo:

```json
{ "status": 400, "erro": "Já existe uma aula na Quadra 2 nesse dia e horário" }
```

| Status | Quando |
|---|---|
| `400` | dado inválido ou regra de negócio (data no passado, conflito de horário). Erros de validação trazem também `campos` |
| `401` | sem login |
| `404` | id que não existe |
| `409` | ação que o estado atual não permite (turma cheia, confirmar aula cancelada) |

---

## 🧪 Testes

```bash
./mvnw test
```

São **35 testes** de ponta a ponta. Eles sobem a aplicação inteira com um banco H2 em memória e verificam:

- ✅ se as páginas públicas abrem e se as restritas redirecionam para o login;
- ✅ a criação de conta e o login, e que a senha fica salva com BCrypt;
- ✅ a mensagem de erro para senha errada e para senhas que não conferem;
- ✅ o cadastro, a edição (sem trocar a senha) e a exclusão de aluno;
- ✅ a validação do formulário de aluno (CPF, email e senha inválidos);
- ✅ a criação, a edição e a exclusão de turmas, e a validação do formulário;
- ✅ a matrícula e a remoção de alunos na turma, e a recusa quando a turma está cheia;
- ✅ que a capacidade não fica menor que o número de alunos matriculados;
- ✅ o cadastro, a edição (sem trocar a senha) e a exclusão de professor, a recusa de CPF repetido e a recusa de excluir professor com turmas;
- ✅ o agendamento de aulas com os dados da turma, a confirmação, o cancelamento, a edição e a exclusão;
- ✅ a recusa de aula no passado, de término antes do início e de duas aulas na mesma quadra e horário;
- ✅ a API: login obrigatório (401), erros com status e mensagem (400, 404, 409), confirmar e cancelar aula;
- ✅ a exclusão de aluno matriculado (sai da turma antes de ser excluído);
- ✅ o Swagger e a página 404.

---

## 📁 Estrutura do projeto

```
projeto-ftv/
├── Dockerfile
├── docker-compose.yml
├── pom.xml
├── docs/screenshots/          # Prints usados neste README
└── src/
    ├── main/
    │   ├── java/com/example/futvolei/
    │   │   ├── config/        # Segurança (BCrypt), proteção das páginas, binding de formulários
    │   │   ├── controller/    # Páginas (Thymeleaf) e API REST
    │   │   ├── dtos/          # Objetos de entrada (login, registro...)
    │   │   ├── model/         # Entidades: Aluno, Professor, Turma, Agendamento, Usuario
    │   │   ├── repository/    # Spring Data JPA + consultas personalizadas
    │   │   └── servico/       # Regras de negócio
    │   └── resources/
    │       ├── templates/     # Páginas HTML (layout comum + telas)
    │       ├── static/css/    # Estilo do projeto
    │       ├── application.properties       # MySQL
    │       └── application-dev.properties   # H2 em memória
    └── test/                  # Testes de ponta a ponta (MockMvc + H2)
```

---

## 🗺️ Próximos passos

- [x] Telas de turmas, com matrícula de alunos
- [x] Telas de professores
- [x] Telas de agendamentos (agendar, confirmar, cancelar)
- [ ] Login com Spring Security completo, com perfis (aluno, professor e administrador)
- [ ] Migrations do banco com Flyway
- [ ] Testes unitários dos services com Mockito
- [ ] Pipeline de CI no GitHub Actions rodando os testes a cada push
- [ ] Deploy em nuvem
- [ ] Front-end em React consumindo a API

---

<p align="center">
  Feito com ☕ e 🏐 por <a href="https://github.com/wlprudencio">wlprudencio</a>
</p>
