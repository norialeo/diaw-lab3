package br.pucminas.matriculas.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class ModeloDominioTest {

    private static Disciplina disciplinaCom(int matriculados) {
        Disciplina disciplina = new Disciplina("ES101", "Algoritmos", BigDecimal.TEN, "c", "p", "cur");
        disciplina.setTotalMatriculados(matriculados);
        return disciplina;
    }

    @Test
    void disciplinaEncerraInscricoesAoAtingirSessentaAlunos() {
        assertThat(disciplinaCom(59).aceitaMatriculas()).isTrue();
        assertThat(disciplinaCom(59).getVagasDisponiveis()).isEqualTo(1);
        assertThat(disciplinaCom(60).possuiVagas()).isFalse();
        assertThat(disciplinaCom(60).aceitaMatriculas()).isFalse();
    }

    @Test
    void disciplinaSoFicaAtivaComPeloMenosTresAlunos() {
        Disciplina comDois = disciplinaCom(0);
        comDois.encerrarPeriodoMatriculas(2);
        Disciplina comTres = disciplinaCom(0);
        comTres.encerrarPeriodoMatriculas(3);

        assertThat(comDois.getStatus()).isEqualTo(StatusDisciplina.CANCELADA);
        assertThat(comTres.getStatus()).isEqualTo(StatusDisciplina.ATIVA);
        assertThat(comTres.aceitaMatriculas()).isFalse();
    }

    @Test
    void periodoDeMatriculaIncluiAsDatasDeInicioEFim() {
        PeriodoMatricula periodo = new PeriodoMatricula(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 15));

        assertThat(periodo.contem(LocalDate.of(2026, 11, 30))).isFalse();
        assertThat(periodo.contem(LocalDate.of(2026, 12, 1))).isTrue();
        assertThat(periodo.contem(LocalDate.of(2026, 12, 15))).isTrue();
        assertThat(periodo.contem(LocalDate.of(2026, 12, 16))).isFalse();
        assertThat(periodo.terminouAntesDe(LocalDate.of(2026, 12, 16))).isTrue();
    }

    @Test
    void limitesDeMatriculaPorTipo() {
        assertThat(TipoMatricula.OBRIGATORIA.getLimite()).isEqualTo(4);
        assertThat(TipoMatricula.OPTATIVA.getLimite()).isEqualTo(2);
    }

    @Test
    void cancelarEReativarMatricula() {
        Matricula matricula = new Matricula("a", "d", "c", TipoMatricula.OBRIGATORIA, LocalDate.of(2026, 12, 3).atStartOfDay());
        matricula.cancelar(LocalDate.of(2026, 12, 4).atStartOfDay());
        assertThat(matricula.isAtiva()).isFalse();
        assertThat(matricula.getDataCancelamento()).isNotNull();

        matricula.reativar(TipoMatricula.OPTATIVA, LocalDate.of(2026, 12, 5).atStartOfDay());
        assertThat(matricula.isAtiva()).isTrue();
        assertThat(matricula.getTipo()).isEqualTo(TipoMatricula.OPTATIVA);
        assertThat(matricula.getDataCancelamento()).isNull();
    }
}
