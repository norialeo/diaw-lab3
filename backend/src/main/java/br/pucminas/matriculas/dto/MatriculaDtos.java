package br.pucminas.matriculas.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import br.pucminas.matriculas.model.NotificacaoCobranca;
import br.pucminas.matriculas.model.StatusDisciplina;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.model.TipoNotificacao;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** DTOs das matrículas do aluno e das notificações ao sistema de cobranças. */
public final class MatriculaDtos {

    private MatriculaDtos() {
    }

    public record MatriculaRequest(
            @NotBlank(message = "Informe a disciplina.") String disciplinaId,
            @NotNull(message = "Informe o tipo da matrícula (OBRIGATORIA ou OPTATIVA).") TipoMatricula tipo) {
    }

    public record MatriculaResponse(String id, String disciplinaId, String disciplinaCodigo, String disciplinaNome,
            String professorNome, String curriculoId, String semestre, TipoMatricula tipo, StatusMatricula status,
            StatusDisciplina statusDisciplina, BigDecimal valor, LocalDateTime dataMatricula,
            LocalDateTime dataCancelamento) {
    }

    public record NotificacaoCobrancaResponse(String id, String semestre, String disciplinaNome, BigDecimal valor,
            TipoNotificacao tipo, LocalDateTime dataHora) {

        public static NotificacaoCobrancaResponse de(NotificacaoCobranca notificacao) {
            return new NotificacaoCobrancaResponse(notificacao.getId(), notificacao.getSemestre(),
                    notificacao.getDisciplinaNome(), notificacao.getValor(), notificacao.getTipo(),
                    notificacao.getDataHora());
        }
    }
}
