# Diagrama de Classes – v1 (Projeto Estrutural)

Primeira versão do modelo de classes, feita a partir da descrição do Product Owner e dos casos de uso (v1). As associações estão representadas como referências diretas entre objetos e as operações de negócio ficam nas próprias classes de domínio.

```mermaid
classDiagram
    direction TB

    class Usuario {
        <<abstract>>
        -String id
        -String nome
        -String login
        -String senha
        +validarSenha(String senha) boolean
    }

    class Aluno {
        -String matricula
        -Curso curso
        +matricular(Disciplina disciplina, TipoMatricula tipo) Matricula
        +cancelarMatricula(Matricula matricula) void
    }

    class Professor {
        -List~Disciplina~ disciplinas
        +consultarAlunosMatriculados(Disciplina disciplina) List~Aluno~
    }

    class Secretaria {
        +gerarCurriculo(String semestre, PeriodoMatricula periodo) Curriculo
        +encerrarPeriodoMatriculas(Curriculo curriculo) void
    }

    class Curso {
        -String id
        -String nome
        -int creditos
        -List~Disciplina~ disciplinas
        +adicionarDisciplina(Disciplina disciplina) void
    }

    class Disciplina {
        +int MIN_ALUNOS$
        +int MAX_ALUNOS$
        -String id
        -String codigo
        -String nome
        -BigDecimal valor
        -Professor professor
        -StatusDisciplina status
        -List~Matricula~ matriculas
        +possuiVagas() boolean
        +adicionarMatricula(Matricula matricula) void
        +removerMatricula(Matricula matricula) void
        +encerrarMatriculas() void
    }

    class Curriculo {
        -String id
        -String semestre
        -PeriodoMatricula periodoMatricula
        -List~Disciplina~ disciplinas
        +periodoAberto(LocalDate data) boolean
    }

    class PeriodoMatricula {
        -LocalDate dataInicio
        -LocalDate dataFim
        +contem(LocalDate data) boolean
    }

    class Matricula {
        -String id
        -Aluno aluno
        -Disciplina disciplina
        -TipoMatricula tipo
        -StatusMatricula status
        -LocalDateTime dataMatricula
        +cancelar() void
    }

    class SistemaCobranca {
        <<interface>>
        +notificarMatricula(Matricula matricula) void
        +notificarCancelamento(Matricula matricula) void
    }

    class TipoMatricula {
        <<enumeration>>
        OBRIGATORIA
        OPTATIVA
    }

    class StatusMatricula {
        <<enumeration>>
        ATIVA
        CANCELADA
    }

    class StatusDisciplina {
        <<enumeration>>
        ABERTA
        ATIVA
        CANCELADA
    }

    Usuario <|-- Aluno
    Usuario <|-- Professor
    Usuario <|-- Secretaria
    Curso "1" *-- "*" Disciplina : é constituído por
    Aluno "*" --> "1" Curso : cursa
    Professor "1" -- "*" Disciplina : leciona
    Curriculo "1" o-- "*" Disciplina : oferta
    Curriculo "1" *-- "1" PeriodoMatricula : define
    Aluno "1" -- "0..6" Matricula : realiza
    Disciplina "1" -- "0..60" Matricula : recebe
    Matricula --> TipoMatricula
    Matricula --> StatusMatricula
    Disciplina --> StatusDisciplina
    Secretaria ..> Curriculo : gera
    Aluno ..> SistemaCobranca : notifica
```
