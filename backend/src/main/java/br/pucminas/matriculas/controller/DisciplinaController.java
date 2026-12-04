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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.dto.DisciplinaDtos.DisciplinaRequest;
import br.pucminas.matriculas.dto.DisciplinaDtos.DisciplinaResponse;
import br.pucminas.matriculas.service.DisciplinaService;
import jakarta.validation.Valid;

/** Disciplinas do currículo: consulta para qualquer usuário autenticado; alterações pela secretaria. */
@RestController
@RequestMapping("/api/disciplinas")
public class DisciplinaController {

    private final DisciplinaService disciplinaService;

    public DisciplinaController(DisciplinaService disciplinaService) {
        this.disciplinaService = disciplinaService;
    }

    @GetMapping
    public List<DisciplinaResponse> listarPorCurriculo(@RequestParam String curriculoId) {
        return disciplinaService.listarPorCurriculo(curriculoId);
    }

    @GetMapping("/{id}")
    public DisciplinaResponse buscar(@PathVariable String id) {
        return disciplinaService.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DisciplinaResponse criar(@Valid @RequestBody DisciplinaRequest requisicao) {
        return disciplinaService.criar(requisicao);
    }

    @PutMapping("/{id}")
    public DisciplinaResponse atualizar(@PathVariable String id, @Valid @RequestBody DisciplinaRequest requisicao) {
        return disciplinaService.atualizar(id, requisicao);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String id) {
        disciplinaService.excluir(id);
    }
}
