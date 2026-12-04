package br.pucminas.matriculas.service;

import java.time.Clock;
import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.Matricula;
import br.pucminas.matriculas.model.NotificacaoCobranca;
import br.pucminas.matriculas.model.TipoNotificacao;
import br.pucminas.matriculas.repository.NotificacaoCobrancaRepository;

/**
 * Integração com o sistema de cobranças. Como o sistema de cobranças é externo ao escopo do
 * laboratório, cada notificação é registrada na coleção {@code notificacoes_cobranca}
 * (de onde o sistema de cobranças a consumiria) e no log da aplicação.
 */
@Component
public class SistemaCobrancaAdapter implements SistemaCobranca {

    private static final Logger log = LoggerFactory.getLogger(SistemaCobrancaAdapter.class);

    private final NotificacaoCobrancaRepository repository;
    private final Clock clock;

    public SistemaCobrancaAdapter(NotificacaoCobrancaRepository repository, Clock clock) {
        this.repository = repository;
        this.clock = clock;
    }

    @Override
    public void notificarMatricula(Matricula matricula, Disciplina disciplina, String semestre) {
        registrar(matricula, disciplina, semestre, TipoNotificacao.COBRANCA);
    }

    @Override
    public void notificarCancelamento(Matricula matricula, Disciplina disciplina, String semestre) {
        registrar(matricula, disciplina, semestre, TipoNotificacao.ESTORNO);
    }

    private void registrar(Matricula matricula, Disciplina disciplina, String semestre, TipoNotificacao tipo) {
        repository.save(new NotificacaoCobranca(matricula.getAlunoId(), matricula.getId(), disciplina.getId(),
                disciplina.getNome(), semestre, disciplina.getValor(), tipo, LocalDateTime.now(clock)));
        log.info("[Sistema de Cobranças] {} - aluno {} - {} ({}) - R$ {}", tipo, matricula.getAlunoId(),
                disciplina.getNome(), semestre, disciplina.getValor());
    }
}
