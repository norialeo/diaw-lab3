package br.pucminas.matriculas.controller;

import java.util.List;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.dto.DisciplinaDtos.AlunoMatriculadoResponse;
import br.pucminas.matriculas.dto.DisciplinaDtos.DisciplinaResponse;
import br.pucminas.matriculas.service.ProfessorService;

/** Funcionalidades do professor autenticado. */
@RestController
@RequestMapping("/api/professor")
public class ProfessorPortalController {

    private final ProfessorService professorService;

    public ProfessorPortalController(ProfessorService professorService) {
        this.professorService = professorService;
    }

    @GetMapping("/disciplinas")
    public List<DisciplinaResponse> listarDisciplinas(@AuthenticationPrincipal Jwt jwt) {
        return professorService.listarDisciplinas(jwt.getSubject());
    }

    @GetMapping("/disciplinas/{id}/alunos")
    public List<AlunoMatriculadoResponse> listarAlunosMatriculados(@AuthenticationPrincipal Jwt jwt,
            @PathVariable String id) {
        return professorService.listarAlunosMatriculados(jwt.getSubject(), id);
    }
}
