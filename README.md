# 🎓 Sistema de Matrículas 👨‍💻

> [!NOTE]
> Sistema web para a universidade informatizar as matrículas: a secretaria gera o currículo do semestre, os alunos se matriculam e cancelam matrículas dentro do período e os professores consultam os alunos de cada disciplina.

<table>
  <tr>
    <td width="800px">
      <div align="justify">
        Projeto do <b>Laboratório 03</b> da disciplina <b>Desenvolvimento e Integração de Aplicações Web (DIAW)</b>, do curso de <b>Engenharia de Software da PUC Minas</b>. O repositório contém o <i>Modelo de Análise</i> (casos de uso e histórias de usuário), o <i>Projeto Estrutural</i> (diagrama de classes), a <i>autenticação</i> e o <i>protótipo</i> com back-end <b>Spring Boot</b>, front-end <b>React + Vite</b> e persistência no <b>MongoDB Atlas</b>. Todas as versões dos modelos UML ficam guardadas em <code>docs/diagramas</code>.
      </div>
    </td>
    <td>
      <div>
        <img src="docs/logo.svg" alt="Logo do Sistema de Matrículas" width="120px"/>
      </div>
    </td>
  </tr>
</table>

---

## 🚧 Status do Projeto

![Java](https://img.shields.io/badge/Java-25-007ec6?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0.10-007ec6?style=for-the-badge&logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-wrapper-007ec6?style=for-the-badge&logo=apachemaven&logoColor=white)
![React](https://img.shields.io/badge/React-19-007ec6?style=for-the-badge&logo=react&logoColor=white)
![Vite](https://img.shields.io/badge/Vite-8-007ec6?style=for-the-badge&logo=vite&logoColor=white)
![MongoDB Atlas](https://img.shields.io/badge/MongoDB-Atlas-007ec6?style=for-the-badge&logo=mongodb&logoColor=white)
![Licença](https://img.shields.io/github/license/norialeo/diaw-lab3?style=for-the-badge&color=007ec6)

---

## 📚 Índice
- [Links Úteis](#-links-úteis)
- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Arquitetura](#-arquitetura)
- [Modelo de Análise](#-modelo-de-análise)
- [Projeto Estrutural](#-projeto-estrutural)
- [Evolução dos Modelos](#-evolução-dos-modelos)
- [Instalação e Execução](#-instalação-e-execução)
- [Estrutura de Pastas](#-estrutura-de-pastas)
- [Demonstração](#-demonstração)
- [Testes](#-testes)
- [Documentações utilizadas](#-documentações-utilizadas)
- [Autores](#-autores)
- [Contribuição](#-contribuição)
- [Agradecimentos](#-agradecimentos)
- [Licença](#-licença)

---

## 🔗 Links Úteis
* 💻 **Repositório:** [github.com/norialeo/diaw-lab3](https://github.com/norialeo/diaw-lab3)
* 📖 **Swagger (local):** `http://localhost:8080/swagger-ui.html`
* 🌐 **Front-end (local):** `http://localhost:5173`

---

## 📝 Sobre o Projeto

Uma universidade pretende informatizar seu sistema de matrículas. A secretaria gera o currículo de cada semestre e mantém as informações sobre disciplinas, professores e alunos. Cada curso tem um nome, um número de créditos e é constituído por diversas disciplinas. Os alunos podem se matricular em 4 disciplinas como 1ª opção (obrigatórias) e em mais 2 alternativas (optativas), dentro do período de matrículas. Uma disciplina só ocorre se tiver pelo menos 3 alunos ao final do período; o máximo é 60 alunos por disciplina, e ao atingir esse limite as inscrições nela são encerradas. Após cada matrícula o sistema de cobranças é notificado. Os professores consultam os alunos matriculados em suas disciplinas. Todos os usuários entram com login e senha.

---

## ✨ Funcionalidades Principais

- 🔐 **Login obrigatório** (usuário e senha) para aluno, professor e secretaria, com senha em BCrypt e token JWT.
- 🏫 **Secretaria:** mantém cursos, professores, alunos e disciplinas; gera o currículo do semestre (com cópia opcional das disciplinas de outro semestre) e encerra o período de matrículas.
- 📋 **Aluno:** matricula-se em até **4 obrigatórias + 2 optativas**, cancela matrículas dentro do período e acompanha as cobranças.
- 🚦 **Regras de vagas:** máximo de **60 alunos** por disciplina (reserva atômica no MongoDB); ao encerrar o período, disciplinas com **pelo menos 3 alunos** ficam ativas e as demais são canceladas. Um job agendado encerra automaticamente os períodos vencidos.
- 💳 **Sistema de cobranças:** notificado a cada matrícula (cobrança) e cancelamento (estorno).
- 👨‍🏫 **Professor:** consulta os alunos matriculados em cada disciplina que leciona.

---

## 🛠 Tecnologias Utilizadas

### 💻 Front-end
* **Biblioteca:** React 19
* **Build:** Vite 8
* **Rotas:** React Router 8
* **Lint:** ESLint 10

### 🖥️ Back-end
* **Linguagem:** Java – JDK 25
* **Framework:** Spring Boot 4.0.10 (Web MVC, Data MongoDB, Security, OAuth2 Resource Server, Validation)
* **Build e dependências:** Apache Maven (wrapper `mvnw`)
* **Banco de dados:** MongoDB Atlas
* **Autenticação:** Spring Security + JWT (HS256) + BCrypt
* **Documentação da API:** springdoc-openapi (Swagger UI)
* **Testes:** JUnit 5, Mockito e MockMvc

---

## 🏗 Arquitetura

Arquitetura em camadas: o front-end React consome a API REST do Spring Boot (`controller` → `service` → `repository`), que persiste os dados no MongoDB Atlas. A segurança é *stateless* (JWT no cabeçalho `Authorization: Bearer`) e cada rota exige o perfil adequado: `/api/aluno/**` exige ALUNO, `/api/professor/**` exige PROFESSOR e os cadastros exigem SECRETARIA. O sistema de cobranças é uma interface (`SistemaCobranca`) com um adaptador que registra as notificações.

Os diagramas de componentes, pacotes, sequência (login e matrícula) e implantação estão em [`docs/diagramas/v2/arquitetura.md`](docs/diagramas/v2/arquitetura.md).

```mermaid
flowchart LR
    UI["React + Vite"] -- "HTTP JSON + JWT" --> API["Spring Boot 4<br/>controller → service → repository"]
    API --> DB[("MongoDB Atlas")]
    API --> COB["SistemaCobranca"]
```

---

## 🧭 Modelo de Análise

### Diagrama de Casos de Uso (v2)

<p align="center">
  <img src="docs/diagramas/v2/casos-de-uso.svg" alt="Diagrama de Casos de Uso (v2)" width="900px">
</p>

### Histórias de Usuário

| ID | Caso de uso | Ator |
| :-- | :-- | :-- |
| HU01 | UC01 Efetuar login | Usuário (aluno, professor, secretaria) |
| HU02 | UC02 Manter cursos | Secretaria |
| HU03 | UC03 Manter disciplinas | Secretaria |
| HU04 | UC04 Manter professores | Secretaria |
| HU05 | UC05 Manter alunos | Secretaria |
| HU06 | UC06 Gerar currículo do semestre | Secretaria |
| HU07 | UC07 Encerrar período de matrículas | Secretaria |
| HU08 | UC08 Efetuar matrícula em disciplinas | Aluno |
| HU09 | UC09 Cancelar matrícula | Aluno |
| HU10 | UC10 Consultar alunos matriculados por disciplina | Professor |
| HU11 | UC11 Notificar sistema de cobranças | Sistema de Cobranças |
| HU12 | UC12 Consultar matrículas e cobranças | Aluno |

#### HU01 – Efetuar login
**Como** usuário do sistema (aluno, professor ou secretaria), **quero** entrar com meu login e minha senha, **para** acessar apenas as funcionalidades do meu perfil.

**Critérios de aceitação**
- Login e senha são obrigatórios e a senha é validada contra o valor armazenado de forma criptografada.
- Com credenciais inválidas, o sistema exibe *"Usuário ou senha inválidos."*, sem indicar qual dos dois está errado.
- Sem login, nenhuma tela ou funcionalidade (exceto a própria tela de login) pode ser acessada.
- Após o login, o usuário vê a tela inicial do seu perfil e pode sair do sistema a qualquer momento.

#### HU02 – Manter cursos
**Como** secretaria, **quero** cadastrar, consultar, editar e excluir cursos, informando nome e número de créditos, **para** manter a estrutura acadêmica da universidade.

**Critérios de aceitação**
- Nome é obrigatório e único; o número de créditos é um inteiro maior que zero.
- Um curso é constituído por diversas disciplinas.
- Não é possível excluir um curso que tenha disciplinas ou alunos vinculados.

#### HU03 – Manter disciplinas
**Como** secretaria, **quero** cadastrar as disciplinas do currículo do semestre (código, nome, curso, professor e valor), **para** definir o que será ofertado.

**Critérios de aceitação**
- Código é único dentro do currículo; curso, professor e valor são obrigatórios.
- Cada disciplina aceita no máximo 60 alunos e precisa de pelo menos 3 para ficar ativa.
- Não é possível excluir uma disciplina com matrículas ativas nem alterar disciplinas de um currículo já encerrado.

#### HU04 – Manter professores
**Como** secretaria, **quero** cadastrar professores com login e senha, **para** que eles acessem o sistema e sejam vinculados às disciplinas.

**Critérios de aceitação**
- Nome, login e senha (mínimo de 6 caracteres) são obrigatórios no cadastro; o login é único entre todos os usuários.
- Na edição, a senha é opcional (em branco mantém a atual).
- Não é possível excluir um professor vinculado a disciplinas.

#### HU05 – Manter alunos
**Como** secretaria, **quero** cadastrar alunos com número de matrícula, curso, login e senha, **para** que eles possam se matricular nas disciplinas.

**Critérios de aceitação**
- Número de matrícula e login são únicos; a senha tem no mínimo 6 caracteres.
- Na edição, a senha é opcional (em branco mantém a atual).
- Não é possível excluir um aluno com matrículas ativas.

#### HU06 – Gerar currículo do semestre
**Como** secretaria, **quero** gerar o currículo de cada semestre e definir o período de matrículas, **para** que os alunos saibam o que será ofertado e quando podem se matricular.

**Critérios de aceitação**
- O semestre segue o formato `AAAA/1` ou `AAAA/2` e é único.
- A data de início do período de matrículas é menor ou igual à data de fim.
- É possível copiar as disciplinas de um currículo anterior.
- O período pode ser ajustado enquanto as matrículas do semestre não forem encerradas.

#### HU07 – Encerrar período de matrículas
**Como** secretaria, **quero** encerrar o período de matrículas de um semestre, **para** que o sistema defina quais disciplinas vão ocorrer.

**Critérios de aceitação**
- Disciplinas com 3 ou mais alunos ficam **ativas**; com menos de 3, são **canceladas**.
- Após o encerramento não são aceitas novas matrículas nem cancelamentos naquele semestre.
- O encerramento também acontece automaticamente depois da data final do período.

#### HU08 – Efetuar matrícula em disciplinas
**Como** aluno, **quero** me matricular em até 4 disciplinas como 1ª opção (obrigatórias) e em até 2 alternativas (optativas), **para** montar o meu semestre.

**Critérios de aceitação**
- Só é possível se matricular durante o período de matrículas do currículo.
- O limite é de 4 matrículas obrigatórias e 2 optativas ativas por semestre.
- Não é possível se matricular duas vezes na mesma disciplina.
- Quando a disciplina atinge 60 alunos, as inscrições para ela são encerradas.
- Após a matrícula, o sistema de cobranças é notificado (HU11).

#### HU09 – Cancelar matrícula
**Como** aluno, **quero** cancelar uma matrícula feita anteriormente, **para** ajustar o meu semestre.

**Critérios de aceitação**
- O cancelamento só é permitido durante o período de matrículas.
- A vaga é liberada, reabrindo as inscrições caso a disciplina estivesse lotada.
- O sistema de cobranças é notificado do cancelamento (HU11).

#### HU10 – Consultar alunos matriculados por disciplina
**Como** professor, **quero** ver quais alunos estão matriculados em cada disciplina que leciono, **para** me planejar para o semestre.

**Critérios de aceitação**
- O professor vê apenas as disciplinas em que é o responsável.
- Para cada disciplina são exibidos a situação, o total de inscritos e a lista de alunos (nome, matrícula e curso).

#### HU11 – Notificar sistema de cobranças
**Como** sistema de cobranças, **quero** ser notificado pelo sistema de matrículas a cada matrícula e cancelamento, **para** cobrar o aluno pelas disciplinas daquele semestre.

**Critérios de aceitação**
- Cada matrícula gera uma notificação de **cobrança** com aluno, disciplina, semestre e valor.
- Cada cancelamento gera uma notificação de **estorno** do valor cobrado.

#### HU12 – Consultar matrículas e cobranças
**Como** aluno, **quero** ver minhas matrículas do semestre e as cobranças geradas, **para** acompanhar quantas vagas de obrigatórias e optativas ainda posso usar e quanto vou pagar.

**Critérios de aceitação**
- A tela de matrícula mostra os contadores *x/4* obrigatórias e *y/2* optativas do semestre selecionado.
- A tela de cobranças lista cada cobrança e estorno enviados ao sistema de cobranças e o total a pagar por semestre.

---

## 🧱 Projeto Estrutural

O diagrama de classes atual (domínio e serviços) está em [`docs/diagramas/v2/diagrama-de-classes.md`](docs/diagramas/v2/diagrama-de-classes.md). As classes ficam em `backend/src/main/java/br/pucminas/matriculas/model` e seguem o diagrama: `Usuario` (abstrata), especializada em `Aluno`, `Professor` e `Secretaria`; `Curso`, `Curriculo` (com `PeriodoMatricula`), `Disciplina`, `Matricula` e `NotificacaoCobranca`; e os enums `Perfil`, `StatusDisciplina`, `TipoMatricula`, `StatusMatricula` e `TipoNotificacao`.

---

## 🔄 Evolução dos Modelos

Todas as versões dos modelos estão versionadas no repositório:

| Versão | Casos de uso | Classes | Arquitetura |
| --- | --- | --- | --- |
| v1 (análise e projeto estrutural) | [casos-de-uso.svg](docs/diagramas/v1/casos-de-uso.svg) | [diagrama-de-classes.md](docs/diagramas/v1/diagrama-de-classes.md) | — |
| v2 (protótipo) | [casos-de-uso.svg](docs/diagramas/v2/casos-de-uso.svg) | [diagrama-de-classes.md](docs/diagramas/v2/diagrama-de-classes.md) | [arquitetura.md](docs/diagramas/v2/arquitetura.md) |

Principais correções da v1 para a v2:
- **Casos de uso:** novo UC12 *Consultar matrículas e cobranças*; o UC07 *Encerrar período de matrículas* passa a incluir o UC11 (estorno das matrículas em disciplinas canceladas).
- **Classes:** referências por id (documentos do MongoDB); operações movidas das classes de ator para os serviços; contador atômico `totalMatriculados` no lugar da lista de matrículas; novos `Perfil`, `NotificacaoCobranca` e `SistemaCobrancaAdapter`; `Curriculo.matriculasEncerradas`; limites dentro do enum `TipoMatricula`. A tabela completa está no fim do diagrama de classes v2.

---

## 🔧 Instalação e Execução

### Pré-requisitos
* **JDK 25**
* **Node.js** (LTS) e npm
* Um cluster no **MongoDB Atlas** (o plano gratuito serve), com o seu IP liberado em *Network Access*
* Git

### 🔑 Variáveis de Ambiente

Copie `backend/.env.example` para `backend/.env` (o arquivo é ignorado pelo Git) e preencha:

| Variável | Descrição | Exemplo |
| --- | --- | --- |
| `MONGODB_URI` | String de conexão do Atlas | `mongodb+srv://usuario:senha@cluster.xxxxx.mongodb.net/` |
| `MONGODB_DATABASE` | Nome do banco | `sistema_matriculas` |
| `JWT_SECRET` | Segredo de assinatura do JWT (mínimo de 32 caracteres) | `troque-por-um-segredo-longo-e-aleatorio` |
| `JWT_EXPIRACAO` | Validade do token | `8h` |
| `CORS_ALLOWED_ORIGINS` | Origem do front-end | `http://localhost:5173` |
| `SECRETARIA_LOGIN` / `SECRETARIA_SENHA` | Usuário da secretaria criado na primeira execução | `secretaria` / `secretaria123` |

No front-end, `frontend/.env.example` define `VITE_API_URL=/api`, e o Vite faz proxy de `/api` para `http://localhost:8080`.

### Executando

1. Clone o repositório:
```bash
git clone https://github.com/norialeo/diaw-lab3.git
cd diaw-lab3
```

2. Back-end (terminal 1):
```bash
cd backend
./mvnw spring-boot:run
```
A API sobe em `http://localhost:8080`. Na primeira execução ela cria a secretaria e os dados de demonstração: cursos, professores, alunos, um currículo com período aberto e algumas matrículas.

3. Front-end (terminal 2):
```bash
cd frontend
npm install
npm run dev
```
Acesse `http://localhost:5173`.

### 👤 Usuários de demonstração

| Perfil | Usuário | Senha |
| --- | --- | --- |
| Secretaria | `secretaria` | `secretaria123` |
| Professor | `ana.souza`, `carlos.lima`, `mariana.rocha` | `prof123` |
| Aluno | `ana.martins`, `bruno.alves`, `camila.ferreira`, `diego.santos`, ... | `aluno123` |

---

## 📂 Estrutura de Pastas

```
.
├── backend/                         # API Spring Boot 4 (JDK 25, Maven)
│   └── src/main/java/br/pucminas/matriculas/
│       ├── config/                  # Segurança, OpenAPI, Clock, carga inicial
│       ├── controller/              # Endpoints REST
│       ├── dto/                     # Records de requisição e resposta
│       ├── exception/               # Tratamento de erros (ProblemDetail)
│       ├── job/                     # Encerramento automático de períodos
│       ├── model/                   # Classes do diagrama de classes
│       ├── repository/              # Spring Data MongoDB
│       ├── security/                # Geração do JWT
│       └── service/                 # Regras de negócio e SistemaCobranca
├── frontend/                        # React + Vite
│   └── src/
│       ├── components/              # Layout, rotas protegidas, badges, alertas
│       ├── contexts/ hooks/         # Sessão do usuário
│       ├── pages/                   # secretaria/, aluno/, professor/, Login
│       ├── services/api.js          # Cliente HTTP com JWT
│       └── styles/
├── docs/
│   └── diagramas/
│       ├── v1/                      # Casos de uso e classes (primeira versão)
│       └── v2/                      # Casos de uso, classes e arquitetura atualizados
├── LICENSE
└── README.md
```

---

## 🎥 Demonstração

### 🌐 Fluxo principal
1. A **secretaria** entra, cadastra cursos, professores e alunos, gera o currículo do semestre e adiciona as disciplinas.
2. O **aluno** entra e escolhe até 4 disciplinas como obrigatórias e 2 como optativas. Cada matrícula notifica o sistema de cobranças.
3. O **professor** entra e vê os alunos matriculados em cada disciplina.
4. Ao fim do período, a secretaria encerra as matrículas: disciplinas com 3 ou mais alunos ficam ativas e as demais são canceladas, com estorno.

### 📸 Telas do protótipo

Capturas tiradas com o sistema rodando no MongoDB Atlas e os dados de demonstração.

**Login**

<img src="docs/prints/01-login.png" alt="Tela de login" width="800px">

**Secretaria – currículos semestrais**

<img src="docs/prints/02-secretaria-curriculos.png" alt="Currículos semestrais" width="800px">

**Secretaria – disciplinas do currículo**

<img src="docs/prints/03-secretaria-disciplinas.png" alt="Disciplinas do currículo" width="800px">

**Secretaria – alunos**

<img src="docs/prints/04-secretaria-alunos.png" alt="Cadastro de alunos" width="800px">

**Aluno – matrícula (4 obrigatórias + 2 optativas)**

<img src="docs/prints/05-aluno-matricula.png" alt="Matrícula do aluno" width="800px">

**Aluno – cobranças**

<img src="docs/prints/06-aluno-cobrancas.png" alt="Cobranças do aluno" width="800px">

**Professor – alunos matriculados por disciplina**

<img src="docs/prints/07-professor-disciplinas.png" alt="Disciplinas do professor" width="800px">

### 🔌 Exemplo de uso da API
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"login":"ana.martins","senha":"aluno123"}'

curl -X POST http://localhost:8080/api/aluno/matriculas \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"disciplinaId":"<id>","tipo":"OBRIGATORIA"}'
```

---

## 🧪 Testes

Back-end (testes unitários e de integração com MockMvc, sem precisar de banco):
```bash
cd backend
./mvnw test
```

Front-end (lint e build):
```bash
cd frontend
npm run lint
npm run build
```

---

## 🔗 Documentações utilizadas

* [Spring Boot](https://docs.spring.io/spring-boot/index.html)
* [Spring Security – OAuth2 Resource Server (JWT)](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html)
* [Spring Data MongoDB](https://docs.spring.io/spring-data/mongodb/reference/)
* [MongoDB Atlas](https://www.mongodb.com/docs/atlas/)
* [React](https://react.dev/)
* [Vite](https://vite.dev/guide/)
* [React Router](https://reactrouter.com/)
* [Mermaid](https://mermaid.js.org/)

---

## 👥 Autores

| 👤 Nome | 🖼️ Foto | :octocat: GitHub |
| --- | --- | --- |
| Leonardo Noria | <img src="https://github.com/norialeo.png" width="80px"> | [norialeo](https://github.com/norialeo) |

---

## 🤝 Contribuição

1. Faça um fork do projeto.
2. Crie uma branch: `git checkout -b feature/minha-feature`.
3. Faça commit das alterações: `git commit -m "feat: minha feature"`.
4. Envie a branch: `git push origin feature/minha-feature`.
5. Abra um Pull Request.

---

## 🙏 Agradecimentos

* **PUC Minas** – Engenharia de Software.
* **Prof. João Paulo Aramuni** – disciplina Desenvolvimento e Integração de Aplicações Web.

---

## 📄 Licença

Este projeto é distribuído sob a **[Licença MIT](LICENSE)**.
