# Arquitetura — v2

## Componentes e camadas

```mermaid
flowchart LR
    subgraph Navegador
        UI["Front-end React + Vite<br/>(pages, components, services/api.js)"]
    end
    subgraph "Back-end Spring Boot 4"
        SEC["SecurityConfig<br/>JWT (Bearer) + BCrypt"]
        CTRL["controller<br/>REST /api/**"]
        SRV["service<br/>regras de negócio"]
        REPO["repository<br/>Spring Data MongoDB"]
        JOB["job<br/>EncerramentoMatriculasJob"]
        COB["SistemaCobranca<br/>(interface)"]
    end
    DB[("MongoDB Atlas")]

    UI -- "HTTP JSON + JWT" --> SEC --> CTRL --> SRV --> REPO --> DB
    JOB --> SRV
    SRV --> COB
    COB -. "notificacoes_cobranca" .-> REPO
```

## Pacotes do back-end

```mermaid
flowchart TB
    controller --> dto
    controller --> service
    service --> repository
    service --> model
    service --> dto
    repository --> model
    security --> model
    config --> security
    config --> service
    job --> service
    exception
    controller -.-> exception
    service -.-> exception
```

## Sequência — efetuar matrícula (UC08 + UC11)

```mermaid
sequenceDiagram
    actor A as Aluno
    participant F as Front-end
    participant C as AlunoPortalController
    participant M as MatriculaService
    participant D as DisciplinaRepository
    participant R as MatriculaRepository
    participant S as SistemaCobranca

    A->>F: escolhe disciplina e tipo
    F->>C: POST /api/aluno/matriculas (JWT)
    C->>M: matricular(alunoId, disciplinaId, tipo)
    M->>M: valida período, status, duplicidade e limite 4/2
    M->>D: reservarVaga(id) [$inc se ABERTA e < 60]
    alt sem vaga
        M-->>C: 422 inscrições encerradas
    else vaga reservada
        M->>R: save(matricula)
        M->>S: notificarMatricula(...)
        M-->>C: MatriculaResponse
    end
    C-->>F: 201 / 422
```

## Sequência — login

```mermaid
sequenceDiagram
    actor U as Usuário
    participant F as Front-end
    participant C as AuthController
    participant A as AuthService
    participant T as TokenService

    U->>F: usuário e senha
    F->>C: POST /api/auth/login
    C->>A: login(request)
    A->>A: busca em secretarias, professores e alunos + BCrypt
    A->>T: gerarToken(usuario)
    T-->>A: JWT (perfil, exp)
    A-->>F: token + usuário
    F->>F: guarda sessão e redireciona por perfil
```

## Implantação

```mermaid
flowchart LR
    B["Navegador"] -->|":5173"| V["Vite (dev) / dist estático"]
    V -->|"proxy /api"| S["Spring Boot :8080<br/>JDK 25"]
    S -->|"mongodb+srv (TLS)"| M[("MongoDB Atlas<br/>cluster")]
```
