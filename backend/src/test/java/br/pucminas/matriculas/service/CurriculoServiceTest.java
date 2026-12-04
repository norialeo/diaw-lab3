package br.pucminas.matriculas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.StatusDisciplina;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.repository.CurriculoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;

class CurriculoServiceTest {

    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");
    private static final LocalDate HOJE = LocalDate.of(2026, 12, 3);

    private final CurriculoRepository curriculoRepository = mock(CurriculoRepository.class);
    private final DisciplinaRepository disciplinaRepository = mock(DisciplinaRepository.class);
    private final MatriculaRepository matriculaRepository = mock(MatriculaRepository.class);
    private final SistemaCobranca sistemaCobranca = mock(SistemaCobranca.class);
    private final Clock clock = Clock.fixed(ZonedDateTime.of(HOJE.atTime(10, 0), FUSO).toInstant(), FUSO);

    private final CurriculoService service = new CurriculoService(curriculoRepository, disciplinaRepository,
            matriculaRepository, sistemaCobranca, clock);

    private static Curriculo curriculo(String id, LocalDate inicio, LocalDate fim) {
        Curriculo curriculo = new Curriculo("2027/1", new PeriodoMatricula(inicio, fim));
        curriculo.setId(id);
        return curriculo;
    }

    private static Disciplina disciplina(String id) {
        Disciplina disciplina = new Disciplina(id, "Disciplina " + id, new BigDecimal("400.00"), "curso", "prof", "curriculo-1");
        disciplina.setId(id);
        return disciplina;
    }

    private static List<Matricula> matriculas(String disciplinaId, int quantidade) {
        return java.util.stream.IntStream.range(0, quantidade)
                .mapToObj(i -> new Matricula("aluno-" + i, disciplinaId, "curriculo-1", TipoMatricula.OBRIGATORIA, HOJE.atStartOfDay()))
                .toList();
    }

    @Test
    void encerramentoAtivaDisciplinasComTresAlunosECancelaAsDemais() {
        Curriculo curriculo = curriculo("curriculo-1", HOJE.minusDays(10), HOJE.minusDays(1));
        Disciplina comTres = disciplina("D1");
        Disciplina comDois = disciplina("D2");
        List<Matricula> matriculasD2 = matriculas("D2", 2);
        when(curriculoRepository.findById("curriculo-1")).thenReturn(Optional.of(curriculo));
        when(disciplinaRepository.findByCurriculoIdOrderByCodigoAsc("curriculo-1")).thenReturn(List.of(comTres, comDois));
        when(matriculaRepository.findByDisciplinaIdAndStatus("D1", StatusMatricula.ATIVA)).thenReturn(matriculas("D1", 3));
        when(matriculaRepository.findByDisciplinaIdAndStatus("D2", StatusMatricula.ATIVA)).thenReturn(matriculasD2);

        var resultado = service.encerrarPeriodoMatriculas("curriculo-1");

        assertThat(comTres.getStatus()).isEqualTo(StatusDisciplina.ATIVA);
        assertThat(comDois.getStatus()).isEqualTo(StatusDisciplina.CANCELADA);
        assertThat(matriculasD2).allMatch(m -> m.getStatus() == StatusMatricula.CANCELADA);
        assertThat(curriculo.isMatriculasEncerradas()).isTrue();
        assertThat(resultado.disciplinasAtivas()).isEqualTo(1);
        assertThat(resultado.disciplinasCanceladas()).isEqualTo(1);
        assertThat(resultado.matriculasCanceladas()).isEqualTo(2);
        verify(sistemaCobranca, times(2)).notificarCancelamento(any(Matricula.class), any(Disciplina.class), any());
    }

    @Test
    void naoEncerraDuasVezes() {
        Curriculo curriculo = curriculo("curriculo-1", HOJE.minusDays(10), HOJE.minusDays(1));
        curriculo.encerrarMatriculas();
        when(curriculoRepository.findById("curriculo-1")).thenReturn(Optional.of(curriculo));

        assertThatThrownBy(() -> service.encerrarPeriodoMatriculas("curriculo-1"))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void encerramentoAutomaticoProcessaSomenteOsPeriodosVencidos() {
        Curriculo vencido = curriculo("curriculo-1", HOJE.minusDays(10), HOJE.minusDays(1));
        Curriculo emAndamento = curriculo("curriculo-2", HOJE.minusDays(1), HOJE.plusDays(10));
        when(curriculoRepository.findByMatriculasEncerradasFalse()).thenReturn(List.of(vencido, emAndamento));
        when(curriculoRepository.findById("curriculo-1")).thenReturn(Optional.of(vencido));

        var resultados = service.encerrarPeriodosVencidos();

        assertThat(resultados).hasSize(1);
        assertThat(vencido.isMatriculasEncerradas()).isTrue();
        assertThat(emAndamento.isMatriculasEncerradas()).isFalse();
    }

    @Test
    void periodoComInicioDepoisDoFimEhRecusado() {
        var requisicao = new br.pucminas.matriculas.dto.CurriculoDtos.CurriculoRequest("2027/1", HOJE.plusDays(5), HOJE, null);
        when(curriculoRepository.findBySemestre("2027/1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.gerarCurriculo(requisicao))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("data de início");
    }
}
