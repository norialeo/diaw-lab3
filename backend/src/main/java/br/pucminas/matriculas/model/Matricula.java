package br.pucminas.matriculas.model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "matriculas")
public class Matricula {

    @Id
    private String id;
    private Aluno aluno;
    private Disciplina disciplina;
    private TipoMatricula tipo;
    private StatusMatricula status = StatusMatricula.ATIVA;
    private LocalDateTime dataMatricula;

    public void cancelar() {
        throw new UnsupportedOperationException("Não implementado");
    }

    public String getId() { return id; }
    public Aluno getAluno() { return aluno; }
    public Disciplina getDisciplina() { return disciplina; }
    public TipoMatricula getTipo() { return tipo; }
    public StatusMatricula getStatus() { return status; }
    public LocalDateTime getDataMatricula() { return dataMatricula; }
}
