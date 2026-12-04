# 🎓 Sistema de Matrículas 👨‍💻

> [!NOTE]
> Sistema web para a universidade informatizar as matrículas: a secretaria gera o currículo do semestre, os alunos se matriculam e cancelam matrículas dentro do período e os professores consultam os alunos de cada disciplina.

<table>
  <tr>
    <td width="800px">
      <div align="justify">
        Projeto do <b>Laboratório 03</b> da disciplina <b>Desenvolvimento e Integração de Aplicações Web (DIAW)</b>, do curso de <b>Engenharia de Software da PUC Minas</b>. Esta primeira entrega contém o <i>Modelo de Análise</i>: o <b>Diagrama de Casos de Uso</b> e a descrição do sistema em <b>Histórias de Usuário</b>.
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

## 📝 Sobre o Projeto

Uma universidade pretende informatizar seu sistema de matrículas. A secretaria gera o currículo de cada semestre e mantém as informações sobre disciplinas, professores e alunos. Cada curso tem um nome, um número de créditos e é constituído por diversas disciplinas. Os alunos podem se matricular em 4 disciplinas como 1ª opção (obrigatórias) e em mais 2 alternativas (optativas), dentro do período de matrículas. Uma disciplina só ocorre no semestre seguinte se tiver pelo menos 3 alunos ao final do período; o máximo é 60 alunos por disciplina. Após a matrícula, o sistema de cobranças é notificado. Todos os usuários entram com login e senha.

---

## 🧭 Modelo de Análise

### Diagrama de Casos de Uso

<p align="center">
  <img src="docs/diagramas/v1/casos-de-uso.svg" alt="Diagrama de Casos de Uso (v1)" width="900px">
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

---

## 🧱 Projeto Estrutural

O diagrama de classes da primeira versão está em [`docs/diagramas/v1/diagrama-de-classes.md`](docs/diagramas/v1/diagrama-de-classes.md). O projeto Spring Boot foi criado em [`backend/`](backend) com as classes de domínio, seus atributos e os *stubs* dos métodos modelados (pacote `br.pucminas.matriculas.model`).

---

## 🔐 Autenticação

Login obrigatório para alunos, professores e secretaria (`POST /api/auth/login`). A senha é validada contra o hash **BCrypt** armazenado no MongoDB e, se estiver correta, a API devolve um token **JWT** que deve ser enviado no cabeçalho `Authorization: Bearer <token>`. Cada rota da API exige o perfil adequado (`ALUNO`, `PROFESSOR` ou `SECRETARIA`).

---

## 🛠 Tecnologias Utilizadas

* **Linguagem:** Java – JDK 25
* **Back-end:** Spring Boot 4.0.x
* **Build e dependências:** Apache Maven
* **Front-end:** React + Vite
* **Banco de dados:** MongoDB Atlas
* **Autenticação:** login obrigatório (usuário e senha)
