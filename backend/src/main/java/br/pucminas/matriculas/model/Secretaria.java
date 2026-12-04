package br.pucminas.matriculas.model;

import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "secretarias")
public class Secretaria extends Usuario {

    public Curriculo gerarCurriculo(String semestre, PeriodoMatricula periodo) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public void encerrarPeriodoMatriculas(Curriculo curriculo) {
        throw new UnsupportedOperationException("Não implementado");
    }
}
