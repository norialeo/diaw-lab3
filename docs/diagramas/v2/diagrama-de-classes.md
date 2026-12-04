# Diagrama de Classes — v2 (protótipo)

Versão atualizada após a implementação do protótipo com MongoDB Atlas. A versão anterior está em [`../v1/diagrama-de-classes.md`](../v1/diagrama-de-classes.md).

## Domínio (`model`)

```mermaid
classDiagram
    direction TB

    class Usuario {
        <<abstract>>
        -String id
        -String nome
        -String login
        -String senha
        +getPerfil()* Perfil
        +validarSenha(senhaInformada, encoder) boolean
    }
    class Aluno {
        -String matricula
        -String cursoId
        +getPerfil() Perfil
    }
    class Professor {
        +getPerfil() Perfil
    }
    class Secretaria {
        +getPerfil() Perfil
    }
    class Perfil {
        <<enumeration>>
        ALUNO
        PROFESSOR
        SECRETARIA
    }
    class Curso {
        -String id
        -String nome
        -int creditos
    }
    class Curriculo {
        -String id
        -String semestre
        -PeriodoMatricula periodoMatricula
        -boolean matriculasEncerradas
        +periodoMatriculaAberto(LocalDate hoje) boolean
        +prazoMatriculaEsgotado(LocalDate hoje) boolean
        +encerrarMatriculas() void
    }
    class PeriodoMatricula {
        -LocalDate dataInicio
        -LocalDate dataFim
        +contem(LocalDate data) boolean
        +terminouAntesDe(LocalDate data) boolean
    }
    class Disciplina {
        +int MIN_ALUNOS = 3$
        +int MAX_ALUNOS = 60$
        -String id
        -String codigo
        -String nome
        -BigDecimal valor
        -String cursoId
        -String professorId
        -String curriculoId
        -StatusDisciplina status
        -int totalMatriculados
        +possuiVagas() boolean
        +getVagasDisponiveis() int
        +aceitaMatriculas() boolean
        +encerrarPeriodoMatriculas(int totalFinal) void
    }
    class StatusDisciplina {
        <<enumeration>>
        ABERTA
        ATIVA
        CANCELADA
    }
    class Matricula {
        -String id
        -String alunoId
        -String disciplinaId
        -String curriculoId
        -TipoMatricula tipo
        -StatusMatricula status
        -LocalDateTime dataMatricula
        -LocalDateTime dataCancelamento
        +isAtiva() boolean
        +cancelar(LocalDateTime agora) void
        +reativar(TipoMatricula tipo, LocalDateTime agora) void
    }
    class TipoMatricula {
        <<enumeration>>
        OBRIGATORIA(4)
        OPTATIVA(2)
        +getLimite() int
        +getDescricao() String
    }
    class StatusMatricula {
        <<enumeration>>
        ATIVA
        CANCELADA
    }
    class NotificacaoCobranca {
        -String id
        -String alunoId
        -String matriculaId
        -String disciplinaId
        -String disciplinaNome
        -String semestre
        -BigDecimal valor
        -TipoNotificacao tipo
        -LocalDateTime dataHora
    }
    class TipoNotificacao {
        <<enumeration>>
        COBRANCA
        ESTORNO
    }

    Usuario <|-- Aluno
    Usuario <|-- Professor
    Usuario <|-- Secretaria
    Usuario ..> Perfil
    Aluno "0..*" --> "1" Curso : cursoId
    Disciplina "0..*" --> "1" Curso : cursoId
    Disciplina "0..*" --> "1" Professor : professorId
    Disciplina "0..*" --> "1" Curriculo : curriculoId
    Curriculo *-- "1" PeriodoMatricula
    Disciplina --> StatusDisciplina
    Matricula "0..60" --> "1" Disciplina : disciplinaId
    Matricula "0..6" --> "1" Aluno : alunoId
    Matricula --> TipoMatricula
    Matricula --> StatusMatricula
    NotificacaoCobranca --> Matricula : matriculaId
    NotificacaoCobranca --> TipoNotificacao
```

## Serviços (`service`)

```mermaid
classDiagram
    direction LR

    class SistemaCobranca {
        <<interface>>
        +notificarMatricula(Matricula, Disciplina, String semestre) void
        +notificarCancelamento(Matricula, Disciplina, String semestre) void
    }
    class SistemaCobrancaAdapter {
        +notificarMatricula(...) void
        +notificarCancelamento(...) void
    }
    class AuthService {
        +login(LoginRequest) LoginResponse
        +usuarioAutenticado(id, perfil) UsuarioResponse
    }
    class UsuarioService {
        +buscarPorLogin(login) Optional~Usuario~
        +garantirLoginDisponivel(login, idAtual) void
        +definirSenha(usuario, senha, obrigatoria) void
    }
    class CurriculoService {
        +gerarCurriculo(CurriculoRequest) CurriculoResponse
        +encerrarPeriodoMatriculas(id) EncerramentoResponse
        +encerrarPeriodosVencidos() void
    }
    class MatriculaService {
        +matricular(alunoId, disciplinaId, tipo) MatriculaResponse
        +cancelar(alunoId, matriculaId) MatriculaResponse
        +listarDoAluno(alunoId, curriculoId) List
    }
    class DisciplinaService {
        +criar(DisciplinaRequest) DisciplinaResponse
        +listarPorCurriculo(curriculoId) List
        +listarAlunosMatriculados(id) List
    }
    class ProfessorService {
        +listarDisciplinas(professorId) List
        +listarAlunosMatriculados(professorId, disciplinaId) List
    }
    class CursoService
    class AlunoService
    class CobrancaService {
        +listarDoAluno(alunoId) List
    }
    class TokenService {
        +gerarToken(Usuario) TokenGerado
    }

    SistemaCobranca <|.. SistemaCobrancaAdapter
    MatriculaService --> SistemaCobranca : notifica
    CurriculoService --> SistemaCobranca : estorna canceladas
    AuthService --> UsuarioService
    AuthService --> TokenService
    AlunoService --> UsuarioService
    ProfessorService --> UsuarioService
    MatriculaService --> DisciplinaService
    CurriculoService --> DisciplinaService
```

## Mudanças em relação à v1

| v1 | v2 | Motivo |
| --- | --- | --- |
| Associações por referência de objeto (`Aluno.curso: Curso`, `Disciplina.matriculas`) | Referências por id (`cursoId`, `disciplinaId`...) | Documentos do MongoDB em coleções separadas |
| Operações nas classes de ator (`Aluno.matricular()`, `Secretaria.gerarCurriculo()`) | Operações nos serviços (`MatriculaService`, `CurriculoService`) | Separação em camadas (controller → service → repository) |
| `Disciplina.matriculas` (lista) | `Disciplina.totalMatriculados` (contador atômico) | Garante o limite de 60 alunos sob concorrência |
| — | `Perfil`, `NotificacaoCobranca`, `TipoNotificacao`, `SistemaCobrancaAdapter` | Autorização por perfil e registro das notificações de cobrança |
| `Curriculo` sem estado de encerramento | `Curriculo.matriculasEncerradas` | Impede encerrar duas vezes e alterar currículo fechado |
| `TipoMatricula` só com valores | `TipoMatricula(limite, descricao)` | Limites 4 obrigatórias / 2 optativas no próprio enum |
| `Matricula` sem currículo | `Matricula.curriculoId`, `dataCancelamento`, `reativar()` | Contagem por semestre e rematrícula após cancelamento |
