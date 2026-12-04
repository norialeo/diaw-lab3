package br.pucminas.matriculas.model;

import java.math.BigDecimal;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Disciplina ofertada no currículo de um semestre.
 * <p>
 * Aceita no máximo {@value #MAX_ALUNOS} alunos (ao atingir esse número as inscrições são encerradas)
 * e só fica ativa se, ao final do período de matrículas, tiver pelo menos {@value #MIN_ALUNOS} alunos.
 */
@Document(collection = "disciplinas")
@CompoundIndex(name = "curriculo_codigo", def = "{'curriculoId': 1, 'codigo': 1}", unique = true)
public class Disciplina {

    public static final int MIN_ALUNOS = 3;
    public static final int MAX_ALUNOS = 60;

    @Id
    private String id;
    private String codigo;
    private String nome;
    /** Valor cobrado do aluno matriculado na disciplina. */
    private BigDecimal valor;
    @Indexed
    private String cursoId;
    @Indexed
    private String professorId;
    @Indexed
    private String curriculoId;
    private StatusDisciplina status = StatusDisciplina.ABERTA;
    /** Número de matrículas ativas; atualizado de forma atômica no banco. */
    private int totalMatriculados;

    public Disciplina() {
    }

    public Disciplina(String codigo, String nome, BigDecimal valor, String cursoId, String professorId,
            String curriculoId) {
        this.codigo = codigo;
        this.nome = nome;
        this.valor = valor;
        this.cursoId = cursoId;
        this.professorId = professorId;
        this.curriculoId = curriculoId;
    }

    public boolean possuiVagas() {
        return totalMatriculados < MAX_ALUNOS;
    }

    public int getVagasDisponiveis() {
        return Math.max(0, MAX_ALUNOS - totalMatriculados);
    }

    /** Inscrições abertas: período não encerrado e ainda há vagas. */
    public boolean aceitaMatriculas() {
        return status == StatusDisciplina.ABERTA && possuiVagas();
    }

    /**
     * Aplica a regra do fim do período de matrículas: com pelo menos {@value #MIN_ALUNOS} alunos
     * a disciplina fica ativa (vai ocorrer); caso contrário, é cancelada.
     */
    public void encerrarPeriodoMatriculas(int totalFinal) {
        this.totalMatriculados = totalFinal;
        this.status = totalFinal >= MIN_ALUNOS ? StatusDisciplina.ATIVA : StatusDisciplina.CANCELADA;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public void setValor(BigDecimal valor) {
        this.valor = valor;
    }

    public String getCursoId() {
        return cursoId;
    }

    public void setCursoId(String cursoId) {
        this.cursoId = cursoId;
    }

    public String getProfessorId() {
        return professorId;
    }

    public void setProfessorId(String professorId) {
        this.professorId = professorId;
    }

    public String getCurriculoId() {
        return curriculoId;
    }

    public void setCurriculoId(String curriculoId) {
        this.curriculoId = curriculoId;
    }

    public StatusDisciplina getStatus() {
        return status;
    }

    public void setStatus(StatusDisciplina status) {
        this.status = status;
    }

    public int getTotalMatriculados() {
        return totalMatriculados;
    }

    public void setTotalMatriculados(int totalMatriculados) {
        this.totalMatriculados = totalMatriculados;
    }
}
