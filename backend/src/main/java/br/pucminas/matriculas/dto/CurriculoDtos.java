package br.pucminas.matriculas.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

/** DTOs do currículo semestral e do encerramento do período de matrículas. */
public final class CurriculoDtos {

    private CurriculoDtos() {
    }

    /** {@code copiarDisciplinasDe}: id de um currículo anterior cujas disciplinas serão copiadas (opcional). */
    public record CurriculoRequest(
            @NotBlank(message = "Informe o semestre.") @Pattern(regexp = "^\\d{4}/[12]$", message = "O semestre deve estar no formato AAAA/1 ou AAAA/2.") String semestre,
            @NotNull(message = "Informe a data de início das matrículas.") LocalDate dataInicioMatricula,
            @NotNull(message = "Informe a data de fim das matrículas.") LocalDate dataFimMatricula,
            String copiarDisciplinasDe) {
    }

    public record CurriculoResponse(String id, String semestre, LocalDate dataInicioMatricula,
            LocalDate dataFimMatricula, boolean matriculasEncerradas, boolean periodoAberto, String situacao,
            long totalDisciplinas) {
    }

    public record EncerramentoResponse(String semestre, int disciplinasAtivas, int disciplinasCanceladas,
            int matriculasCanceladas) {
    }
}
