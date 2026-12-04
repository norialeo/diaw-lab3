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

import br.pucminas.matriculas.dto.CurriculoDtos.CurriculoRequest;
import br.pucminas.matriculas.dto.CurriculoDtos.CurriculoResponse;
import br.pucminas.matriculas.dto.CurriculoDtos.EncerramentoResponse;
import br.pucminas.matriculas.service.CurriculoService;
import jakarta.validation.Valid;

/** Currículos semestrais: consulta para qualquer usuário autenticado; geração e encerramento pela secretaria. */
@RestController
@RequestMapping("/api/curriculos")
public class CurriculoController {

    private final CurriculoService curriculoService;

    public CurriculoController(CurriculoService curriculoService) {
        this.curriculoService = curriculoService;
    }

    @GetMapping
    public List<CurriculoResponse> listar() {
        return curriculoService.listar();
    }

    @GetMapping("/{id}")
    public CurriculoResponse buscar(@PathVariable String id) {
        return curriculoService.buscar(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CurriculoResponse gerar(@Valid @RequestBody CurriculoRequest requisicao) {
        return curriculoService.gerarCurriculo(requisicao);
    }

    @PutMapping("/{id}")
    public CurriculoResponse atualizar(@PathVariable String id, @Valid @RequestBody CurriculoRequest requisicao) {
        return curriculoService.atualizar(id, requisicao);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable String id) {
        curriculoService.excluir(id);
    }

    @PostMapping("/{id}/encerramento")
    public EncerramentoResponse encerrarPeriodoMatriculas(@PathVariable String id) {
        return curriculoService.encerrarPeriodoMatriculas(id);
    }
}
