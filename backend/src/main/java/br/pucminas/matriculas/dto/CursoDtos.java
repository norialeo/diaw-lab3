package br.pucminas.matriculas.dto;

import java.util.List;

import br.pucminas.matriculas.model.Curso;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** DTOs de entrada e saída de cursos. */
public final class CursoDtos {

    private CursoDtos() {
    }

    public record CursoRequest(
            @NotBlank(message = "Informe o nome do curso.") @Size(max = 120, message = "O nome deve ter até 120 caracteres.") String nome,
            @NotNull(message = "Informe o número de créditos.") @Positive(message = "O número de créditos deve ser maior que zero.") Integer creditos) {
    }

    /** {@code disciplinas}: disciplinas que constituem o curso (código – nome). */
    public record CursoResponse(String id, String nome, int creditos, List<String> disciplinas) {

        public static CursoResponse de(Curso curso, List<String> disciplinas) {
            return new CursoResponse(curso.getId(), curso.getNome(), curso.getCreditos(), disciplinas);
        }
    }
}
