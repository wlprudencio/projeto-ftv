# 🧭 Guia do projeto CT Futvôlei

Este guia é para quem acabou de abrir o projeto e quer **rodar, usar e entender o código** sem se perder.
Para a visão geral, veja o [README](../README.md).

- [1. Rodando o projeto](#1-rodando-o-projeto)
- [2. Primeiro uso: a ordem certa](#2-primeiro-uso-a-ordem-certa)
- [3. Como o código está organizado](#3-como-o-código-está-organizado)
- [4. Um pedido do começo ao fim](#4-um-pedido-do-começo-ao-fim)
- [5. Regras de negócio e onde elas ficam](#5-regras-de-negócio-e-onde-elas-ficam)
- [6. Testes](#6-testes)
- [7. Roteiro de leitura do código](#7-roteiro-de-leitura-do-código)
- [8. Problemas comuns](#8-problemas-comuns)

---

## 1. Rodando o projeto

### O que precisa estar instalado

| Ferramenta | Para quê |
|---|---|
| **Java 21** | compilar e rodar (o Maven vem junto no projeto, pelo `mvnw`) |
| **Docker Desktop** | só para a opção com MySQL |
| **Git** | clonar o repositório |

Confira o Java com `java -version`: precisa aparecer `21`.

### Opção A: Docker com MySQL (mais parecido com produção)

Com o Docker Desktop aberto, na pasta do projeto:

```bash
docker compose up --build -d     # sobe MySQL (porta 3307) + aplicação (porta 8080)
docker compose logs -f app       # acompanha o log (Ctrl+C para sair do log)
docker compose down              # desliga (os dados continuam no volume)
docker compose down -v           # desliga e APAGA os dados do banco
```

Abra **http://localhost:8080**.

### Opção B: sem Docker (H2 em memória)

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev          # Linux/Mac/Git Bash
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"     # Windows PowerShell
```

Os dados somem quando a aplicação para. O banco pode ser visto em http://localhost:8080/h2-console
(JDBC URL `jdbc:h2:mem:futvolei`, usuário `sa`, sem senha).

> As duas opções usam a porta **8080**. Desligue uma antes de subir a outra.

### Entrando no sistema

O sistema começa **vazio, sem usuário**. Clique em **Criar conta**, informe email e senha (mínimo 8 caracteres)
e depois faça login com eles.

---

## 2. Primeiro uso: a ordem certa

A ordem abaixo é a própria regra de negócio: **toda aula pertence a uma turma, e toda turma tem um professor.**

1. **Professores → Novo professor**: cadastre quem dá aula.
2. **Turmas → Nova turma**: escolha nível, dia, horário, quadra, vagas e o professor.
3. **Alunos → Novo aluno**: cadastre os alunos.
4. **Turmas → Ver turma e alunos**: matricule os alunos (a barra de vagas mostra a ocupação).
5. **Agendar aula** (no detalhe da turma ou em Agendamentos): marque as aulas.
   Professor, nível e quadra em branco são copiados da turma.

---

## 3. Como o código está organizado

```
src/main/java/com/example/futvolei
├── model/        Entidades JPA (viram tabelas)
├── repository/   Acesso ao banco (Spring Data JPA)
├── servico/      Interfaces dos serviços
│   └── impl/     Regras de negócio  ← o coração do projeto
├── controller/   Telas (*PaginaController) e API REST (/api/...)
├── config/       Login, segurança, conversores de formulário
└── dtos/         Objetos de entrada/saída (login, cadastro de usuário...)

src/main/resources
├── templates/    Páginas HTML (Thymeleaf)
├── static/css/   Estilo do projeto
└── application*.properties   Configuração (padrão = MySQL, dev = H2)

src/test/java     Testes de ponta a ponta (MockMvc + H2)
```

### As entidades e como se ligam

```
Professor 1 ──── N Turma N ──── N Aluno        (matrícula = tabela turma_alunos)
                    │
                    1
                    │
                    N
               Agendamento ──── 0..1 Aluno     (aula particular/experimental)
                    │
                    N ──── 1 Professor
```

### Os dois tipos de controller

| Tipo | Exemplo | Devolve | Endereço |
|---|---|---|---|
| Telas | `TurmaPaginaController` | página HTML | `/turmas`, `/professores`, `/agendamentos`... |
| API REST | `TurmaController` | JSON | `/api/turmas`, `/api/agendamentos` (veja no Swagger: `/swagger-ui.html`) |

Os erros da API são tratados num lugar só, o `ApiExceptionHandler`, que devolve `{ "status", "erro" }` com o status certo (400, 404, 409). Por isso os controllers da API não têm try/catch.

Os dois usam **os mesmos serviços**, então as regras valem tanto pela tela quanto pela API.

### O que tem em `config/`

| Classe | Função |
|---|---|
| `LoginInterceptor` + `WebConfig` | Bloqueiam quem não entrou: páginas vão para `/auth/login`, a API (`/api/**`) responde 401 |
| `SecurityConfig` | Fornece o `PasswordEncoder` (BCrypt). O login em si é por sessão, não pelo Spring Security |
| `ProfessorConverter`, `TurmaConverter`, `AlunoConverter` | Transformam o id escolhido num `<select>` na entidade |
| `FormBindingAdvice` | Faz campo de texto vazio virar `null` (assim "em branco" é tratado como "não informado") |

---

## 4. Um pedido do começo ao fim

Exemplo: o usuário clica em **Agendar** no formulário de aula.

```
formagendamento.html
   │  POST /agendamentos  (turma=1, data=2026-12-19, hora=07:00 ...)
   ▼
LoginInterceptor            → está logado? senão, redireciona para o login
   ▼
AgendamentoPaginaController.salvar
   │  1. os conversores já transformaram turma=1 em um objeto Turma
   │  2. completa professor/nível/local com os dados da turma
   │  3. valida (@NotNull, @Min...) e, se tiver erro, volta ao formulário
   ▼
AgendamentoServicoImpl.salvar
   │  4. turma cancelada? data no passado? término antes do início?
   │  5. já tem aula nessa quadra ou com esse professor nesse horário?
   │     → se sim, lança IllegalArgumentException com a mensagem
   ▼
AgendamentoRepository.save  → INSERT no banco
   ▼
redirect:/agendamentos  + mensagem "Aula agendada com sucesso!"
```

Se o serviço lança uma exceção, o controller a captura e mostra a mensagem em vermelho no próprio formulário.
**Esse padrão se repete em todas as telas.**

---

## 5. Regras de negócio e onde elas ficam

| Regra | Onde |
|---|---|
| Senha guardada com BCrypt; email de usuário único | `UsuarioServicoImpl` |
| CPF e email de aluno/professor não se repetem | `AlunoServicoImpl`, `ProfessorServicoImpl` |
| Editar sem preencher a senha mantém a senha atual | `*PaginaController.atualizar` |
| Não matricula em turma cheia nem aluno repetido | `TurmaServicoImpl.matricularAluno` |
| Vagas não podem ficar abaixo do número de matriculados | `TurmaPaginaController.atualizar` |
| Professor com turmas não pode ser excluído | `ProfessorServicoImpl.deletar` |
| Não agenda no passado; término depois do início | `AgendamentoServicoImpl` |
| Sem duas aulas no mesmo horário na mesma quadra ou com o mesmo professor | `AgendamentoServicoImpl.verificarConflitos` |
| Aula que já passou não pode ser cancelada; cancelada não pode ser confirmada | `Agendamento.cancelar()` / `confirmar()` |

---

## 6. Testes

```bash
./mvnw test          # Linux/Mac/Git Bash
.\mvnw.cmd test      # Windows PowerShell
```

São **35 testes** que sobem a aplicação inteira com H2 e simulam o navegador com **MockMvc**:

| Arquivo | O que cobre |
|---|---|
| `FluxoWebTest` | criar conta, login, páginas restritas, CRUD de aluno, API exige login, Swagger, 404 |
| `TurmaWebTest` | CRUD de turma, matrícula, turma cheia, vagas, excluir aluno matriculado |
| `ProfessorWebTest` | CRUD de professor, CPF repetido, senha mantida, exclusão bloqueada |
| `AgendamentoWebTest` | agendar com dados da turma, passado, conflito de quadra, confirmar/cancelar/editar/excluir |
| `ApiWebTest` | erros da API em JSON (400, 404, 409, campos inválidos), confirmar e cancelar pela API |
| `FutvoleiApplicationTests` | a aplicação sobe |

Cada teste segue o mesmo roteiro: **limpa o banco → cria uma sessão logada → faz o POST/GET → confere a resposta e o banco.**
Ler um teste é o jeito mais rápido de entender como uma regra deve se comportar.

---

## 7. Roteiro de leitura do código

Para quem está estudando, esta ordem faz o projeto "encaixar" rápido:

1. `model/Turma.java`: uma entidade com enums, validações e relacionamentos.
2. `servico/impl/TurmaServicoImpl.java`: as regras de matrícula.
3. `controller/TurmaPaginaController.java`: como a tela chama o serviço e trata erros.
4. `templates/turma-detalhe.html`: como o Thymeleaf mostra os dados.
5. `test/.../TurmaWebTest.java`: a regra sendo verificada.
6. Repita com **Agendamento**, que junta tudo (turma, professor, aluno e conflitos).
7. Por último, `config/LoginInterceptor.java` e `controller/UsuarioController.java`, para ver o login.

### Ideias para praticar

- Adicionar um filtro por data ou por turma na lista de agendamentos.
- Mostrar no detalhe da turma as próximas aulas dela.
- Escrever testes unitários de `AgendamentoServicoImpl` com Mockito.
- Criar um pipeline no GitHub Actions rodando `./mvnw test`.

---

## 8. Problemas comuns

| Sintoma | Causa provável | O que fazer |
|---|---|---|
| `Port 8080 was already in use` | outra instância rodando (Docker ou `mvnw`) | `docker compose down` ou feche o outro terminal |
| `JAVA_HOME is not defined` / versão errada | Java 21 não configurado | instale o JDK 21 e aponte `JAVA_HOME` para ele |
| App no Docker reiniciando | MySQL ainda subindo | espere uns segundos; veja `docker compose logs -f app` |
| Acentos estranhos (`manhÃ£`) em dados inseridos à mão no MySQL | cliente sem UTF-8 | use `mysql --default-character-set=utf8mb4` |
| Fui mandado para o login do nada | a sessão expirou ou a aplicação reiniciou | entre de novo |
| Banco do Docker "sujo" e quero começar do zero | dados antigos no volume | `docker compose down -v` e suba de novo |
