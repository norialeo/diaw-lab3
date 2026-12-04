package br.pucminas.matriculas.job;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import br.pucminas.matriculas.service.CurriculoService;

/**
 * Encerra automaticamente os períodos de matrícula que já terminaram
 * ("no final do período de matrículas" a disciplina fica ativa ou é cancelada).
 */
@Component
public class EncerramentoMatriculasJob {

    private final CurriculoService curriculoService;

    public EncerramentoMatriculasJob(CurriculoService curriculoService) {
        this.curriculoService = curriculoService;
    }

    @Scheduled(cron = "${app.matriculas.encerramento-cron:0 */15 * * * *}", zone = "${app.timezone:America/Sao_Paulo}")
    public void encerrarPeriodosVencidos() {
        curriculoService.encerrarPeriodosVencidos();
    }
}
