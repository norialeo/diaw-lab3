package br.pucminas.matriculas.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.StatusDisciplina;
import br.pucminas.matriculas.model.TipoMatricula;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/** DTOs de disciplinas e da lista de alunos matriculados. */
public final class DisciplinaDtos {

    private DisciplinaDtos() {
    }

    public record DisciplinaRequest(
            @NotBlank(message = "Informe o código.") @Size(max = 20, message = "O código deve ter até 20 caracteres.") String codigo,
            @NotBlank(message = "Informe o nome.") @Size(max = 120, message = "O nome deve ter até 120 caracteres.") String nome,
            @NotNull(message = "Informe o valor.") @PositiveOrZero(message = "O valor não pode ser negativo.") @Digits(integer = 7, fraction = 2, message = "Valor inválido.") BigDecimal valor,
            @NotBlank(message = "Informe o curso.") String cursoId,
            @NotBlank(message = "Informe o professor.") String professorId,
            @NotBlank(message = "Informe o currículo.") String curriculoId) {
    }

    /** {@code inscricoesAbertas}: falso quando o período acabou ou a disciplina atingiu 60 alunos. */
    public record DisciplinaResponse(String id, String codigo, String nome, BigDecimal valor, String cursoId,
            String cursoNome, String professorId, String professorNome, String curriculoId, String semestre,
            StatusDisciplina status, int totalMatriculados, int vagasDisponiveis, int minimoAlunos,
            int maximoAlunos, boolean inscricoesAbertas) {

        public static DisciplinaResponse de(Disciplina disciplina, String cursoNome, String professorNome,
                String semestre) {
            return new DisciplinaResponse(disciplina.getId(), disciplina.getCodigo(), disciplina.getNome(),
                    disciplina.getValor(), disciplina.getCursoId(), cursoNome, disciplina.getProfessorId(),
                    professorNome, disciplina.getCurriculoId(), semestre, disciplina.getStatus(),
                    disciplina.getTotalMatriculados(), disciplina.getVagasDisponiveis(), Disciplina.MIN_ALUNOS,
                    Disciplina.MAX_ALUNOS, disciplina.aceitaMatriculas());
        }
    }

    public record AlunoMatriculadoResponse(String alunoId, String nome, String matricula, String cursoNome,
            TipoMatricula tipo, LocalDateTime dataMatricula) {
    }
}
