package br.pucminas.matriculas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Curriculo;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.PeriodoMatricula;
import br.pucminas.matriculas.model.StatusMatricula;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CurriculoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;

class MatriculaServiceTest {

    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");
    private static final LocalDate HOJE = LocalDate.of(2026, 12, 3);

    private final MatriculaRepository matriculaRepository = mock(MatriculaRepository.class);
    private final DisciplinaRepository disciplinaRepository = mock(DisciplinaRepository.class);
    private final CurriculoRepository curriculoRepository = mock(CurriculoRepository.class);
    private final AlunoRepository alunoRepository = mock(AlunoRepository.class);
    private final ProfessorRepository professorRepository = mock(ProfessorRepository.class);
    private final SistemaCobranca sistemaCobranca = mock(SistemaCobranca.class);
    private final Clock clock = Clock.fixed(ZonedDateTime.of(HOJE.atTime(10, 0), FUSO).toInstant(), FUSO);

    private final MatriculaService service = new MatriculaService(matriculaRepository, disciplinaRepository,
            curriculoRepository, alunoRepository, professorRepository, sistemaCobranca, clock);

    private Curriculo curriculo;
    private Disciplina disciplina;

    @BeforeEach
    void configurar() {
        curriculo = new Curriculo("2027/1", new PeriodoMatricula(HOJE.minusDays(2), HOJE.plusDays(20)));
        curriculo.setId("curriculo-1");
        disciplina = new Disciplina("ES101", "Algoritmos", new BigDecimal("450.00"), "curso-1", "prof-1", "curriculo-1");
        disciplina.setId("disciplina-1");

        when(alunoRepository.existsById("aluno-1")).thenReturn(true);
        when(disciplinaRepository.findById("disciplina-1")).thenReturn(Optional.of(disciplina));
        when(curriculoRepository.findById("curriculo-1")).thenReturn(Optional.of(curriculo));
        when(matriculaRepository.findByAlunoIdAndDisciplinaId("aluno-1", "disciplina-1")).thenReturn(Optional.empty());
        when(disciplinaRepository.reservarVaga("disciplina-1")).thenReturn(true);
        when(matriculaRepository.save(any(Matricula.class))).thenAnswer(invocacao -> {
            Matricula matricula = invocacao.getArgument(0);
            if (matricula.getId() == null) {
                matricula.setId("matricula-1");
            }
            return matricula;
        });
    }

    private void jaPossui(TipoMatricula tipo, long quantidade) {
        when(matriculaRepository.countByAlunoIdAndCurriculoIdAndTipoAndStatus("aluno-1", "curriculo-1", tipo,
                StatusMatricula.ATIVA)).thenReturn(quantidade);
    }

    @Test
    void matriculaDentroDoPeriodoOcupaVagaENotificaOSistemaDeCobrancas() {
        jaPossui(TipoMatricula.OBRIGATORIA, 3);

        var resposta = service.matricular("aluno-1", "disciplina-1", TipoMatricula.OBRIGATORIA);

        assertThat(resposta.status()).isEqualTo(StatusMatricula.ATIVA);
        assertThat(resposta.tipo()).isEqualTo(TipoMatricula.OBRIGATORIA);
        verify(disciplinaRepository).reservarVaga("disciplina-1");
        verify(sistemaCobranca).notificarMatricula(any(Matricula.class), eq(disciplina), eq("2027/1"));
    }

    @Test
    void naoPermiteMaisDeQuatroObrigatorias() {
        jaPossui(TipoMatricula.OBRIGATORIA, 4);

        assertThatThrownBy(() -> service.matricular("aluno-1", "disciplina-1", TipoMatricula.OBRIGATORIA))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("no máximo 4 disciplinas obrigatórias");
        verify(disciplinaRepository, never()).reservarVaga(anyString());
        verify(sistemaCobranca, never()).notificarMatricula(any(), any(), any());
    }

    @Test
    void naoPermiteMaisDeDuasOptativas() {
        jaPossui(TipoMatricula.OPTATIVA, 2);

        assertThatThrownBy(() -> service.matricular("aluno-1", "disciplina-1", TipoMatricula.OPTATIVA))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("no máximo 2 disciplinas optativas");
    }

    @Test
    void disciplinaComSessentaAlunosTemInscricoesEncerradas() {
        when(disciplinaRepository.reservarVaga("disciplina-1")).thenReturn(false);

        assertThatThrownBy(() -> service.matricular("aluno-1", "disciplina-1", TipoMatricula.OBRIGATORIA))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("máximo de 60 alunos");
        verify(matriculaRepository, never()).save(any());
    }

    @Test
    void naoPermiteMatriculaForaDoPeriodo() {
        curriculo.setPeriodoMatricula(new PeriodoMatricula(HOJE.plusDays(5), HOJE.plusDays(20)));

        assertThatThrownBy(() -> service.matricular("aluno-1", "disciplina-1", TipoMatricula.OBRIGATORIA))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("Fora do período de matrículas");
    }

    @Test
    void naoPermiteMatriculaDepoisDoEncerramento() {
        curriculo.encerrarMatriculas();

        assertThatThrownBy(() -> service.matricular("aluno-1", "disciplina-1", TipoMatricula.OBRIGATORIA))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("já foram encerradas");
    }

    @Test
    void naoPermiteMatriculaDuplicada() {
        Matricula ativa = new Matricula("aluno-1", "disciplina-1", "curriculo-1", TipoMatricula.OBRIGATORIA, HOJE.atStartOfDay());
        when(matriculaRepository.findByAlunoIdAndDisciplinaId("aluno-1", "disciplina-1")).thenReturn(Optional.of(ativa));

        assertThatThrownBy(() -> service.matricular("aluno-1", "disciplina-1", TipoMatricula.OPTATIVA))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("já está matriculado");
    }

    @Test
    void novaMatriculaReativaMatriculaCanceladaAnteriormente() {
        Matricula cancelada = new Matricula("aluno-1", "disciplina-1", "curriculo-1", TipoMatricula.OBRIGATORIA, HOJE.atStartOfDay());
        cancelada.setId("matricula-antiga");
        cancelada.cancelar(HOJE.atStartOfDay());
        when(matriculaRepository.findByAlunoIdAndDisciplinaId("aluno-1", "disciplina-1")).thenReturn(Optional.of(cancelada));

        var resposta = service.matricular("aluno-1", "disciplina-1", TipoMatricula.OPTATIVA);

        assertThat(resposta.id()).isEqualTo("matricula-antiga");
        assertThat(resposta.status()).isEqualTo(StatusMatricula.ATIVA);
        assertThat(resposta.tipo()).isEqualTo(TipoMatricula.OPTATIVA);
    }

    @Test
    void cancelamentoLiberaVagaENotificaEstorno() {
        Matricula ativa = new Matricula("aluno-1", "disciplina-1", "curriculo-1", TipoMatricula.OBRIGATORIA, HOJE.atStartOfDay());
        ativa.setId("matricula-1");
        when(matriculaRepository.findById("matricula-1")).thenReturn(Optional.of(ativa));

        var resposta = service.cancelar("aluno-1", "matricula-1");

        assertThat(resposta.status()).isEqualTo(StatusMatricula.CANCELADA);
        verify(disciplinaRepository).liberarVaga("disciplina-1");
        verify(sistemaCobranca).notificarCancelamento(ativa, disciplina, "2027/1");
    }

    @Test
    void alunoNaoCancelaMatriculaDeOutroAluno() {
        Matricula deOutro = new Matricula("aluno-2", "disciplina-1", "curriculo-1", TipoMatricula.OBRIGATORIA, HOJE.atStartOfDay());
        when(matriculaRepository.findById("matricula-2")).thenReturn(Optional.of(deOutro));

        assertThatThrownBy(() -> service.cancelar("aluno-1", "matricula-2"))
                .hasMessage("Matrícula não encontrada.");
        verify(disciplinaRepository, never()).liberarVaga(anyString());
    }
}
