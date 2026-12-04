package br.pucminas.matriculas.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "disciplinas")
public class Disciplina {

    /** Mínimo de alunos para a disciplina ocorrer no semestre. */
    public static final int MIN_ALUNOS = 3;
    /** Máximo de alunos inscritos; ao atingir, as inscrições são encerradas. */
    public static final int MAX_ALUNOS = 60;

    @Id
    private String id;
    private String codigo;
    private String nome;
    private BigDecimal valor;
    private Professor professor;
    private StatusDisciplina status = StatusDisciplina.ABERTA;
    private List<Matricula> matriculas = new ArrayList<>();

    public boolean possuiVagas() {
        throw new UnsupportedOperationException("Não implementado");
    }

    public void adicionarMatricula(Matricula matricula) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public void removerMatricula(Matricula matricula) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public void encerrarMatriculas() {
        throw new UnsupportedOperationException("Não implementado");
    }

    public String getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public BigDecimal getValor() { return valor; }
    public Professor getProfessor() { return professor; }
    public StatusDisciplina getStatus() { return status; }
    public List<Matricula> getMatriculas() { return matriculas; }
}
