package br.pucminas.matriculas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.dto.UsuarioDtos.ProfessorRequest;
import br.pucminas.matriculas.dto.UsuarioDtos.ProfessorResponse;
import br.pucminas.matriculas.service.ProfessorService;
import jakarta.validation.Valid;

/** Cadastro de professores (secretaria). */
@RestController
@RequestMapping("/api/professores")
public class ProfessorController {

    private final ProfessorService professorService;

    public ProfessorController(ProfessorService professorService) {
        this.professorService = professorService;
    }

    @GetMapping
    public List<ProfessorResponse> listar() {
        return professorService.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProfessorResponse criar(@Valid @RequestBody ProfessorRequest requisicao) {
        return professorService.criar(requisicao);
    }

    @PutMapping("/{id}")
    public ProfessorResponse atualizar(@PathVariable String id, @Valid @RequestBody ProfessorRequest requisicao) {
        return professorService.atualizar(id, requisicao);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String id) {
        professorService.excluir(id);
    }
}
