package br.pucminas.matriculas.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.MatriculaDtos.NotificacaoCobrancaResponse;
import br.pucminas.matriculas.repository.NotificacaoCobrancaRepository;

/**
 * Consulta das notificações enviadas ao sistema de cobranças.
 */
@Service
public class CobrancaService {

    private final NotificacaoCobrancaRepository repository;

    public CobrancaService(NotificacaoCobrancaRepository repository) {
        this.repository = repository;
    }

    public List<NotificacaoCobrancaResponse> listarDoAluno(String alunoId) {
        return repository.findByAlunoIdOrderByDataHoraDesc(alunoId).stream()
                .map(NotificacaoCobrancaResponse::de)
                .toList();
    }
}
