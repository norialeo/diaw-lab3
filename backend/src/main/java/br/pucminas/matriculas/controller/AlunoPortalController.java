package br.pucminas.matriculas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.dto.MatriculaDtos.MatriculaRequest;
import br.pucminas.matriculas.dto.MatriculaDtos.MatriculaResponse;
import br.pucminas.matriculas.dto.MatriculaDtos.NotificacaoCobrancaResponse;
import br.pucminas.matriculas.service.CobrancaService;
import br.pucminas.matriculas.service.MatriculaService;
import jakarta.validation.Valid;

/** Funcionalidades do aluno autenticado (o aluno é identificado pelo token, nunca pela URL). */
@RestController
@RequestMapping("/api/aluno")
public class AlunoPortalController {

    private final MatriculaService matriculaService;
    private final CobrancaService cobrancaService;

    public AlunoPortalController(MatriculaService matriculaService, CobrancaService cobrancaService) {
        this.matriculaService = matriculaService;
        this.cobrancaService = cobrancaService;
    }

    @GetMapping("/matriculas")
    public List<MatriculaResponse> listarMatriculas(@AuthenticationPrincipal Jwt jwt,
            @RequestParam(required = false) String curriculoId) {
        return matriculaService.listarDoAluno(jwt.getSubject(), curriculoId);
    }

    @PostMapping("/matriculas")
    @ResponseStatus(HttpStatus.CREATED)
    public MatriculaResponse matricular(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody MatriculaRequest requisicao) {
        return matriculaService.matricular(jwt.getSubject(), requisicao.disciplinaId(), requisicao.tipo());
    }

    @PostMapping("/matriculas/{id}/cancelamento")
    public MatriculaResponse cancelar(@AuthenticationPrincipal Jwt jwt, @PathVariable String id) {
        return matriculaService.cancelar(jwt.getSubject(), id);
    }

    @GetMapping("/cobrancas")
    public List<NotificacaoCobrancaResponse> listarCobrancas(@AuthenticationPrincipal Jwt jwt) {
        return cobrancaService.listarDoAluno(jwt.getSubject());
    }
}
