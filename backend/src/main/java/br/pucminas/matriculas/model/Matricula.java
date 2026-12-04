package br.pucminas.matriculas.model;

import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Inscrição de um aluno em uma disciplina do semestre. Ao ser cancelada o registro é mantido
 * (histórico); uma nova matrícula na mesma disciplina reativa o registro.
 */
@Document(collection = "matriculas")
@CompoundIndex(name = "aluno_disciplina", def = "{'alunoId': 1, 'disciplinaId': 1}", unique = true)
public class Matricula {

    @Id
    private String id;
    @Indexed
    private String alunoId;
    @Indexed
    private String disciplinaId;
    @Indexed
    private String curriculoId;
    private TipoMatricula tipo;
    private StatusMatricula status;
    private LocalDateTime dataMatricula;
    private LocalDateTime dataCancelamento;

    public Matricula() {
    }

    public Matricula(String alunoId, String disciplinaId, String curriculoId, TipoMatricula tipo,
            LocalDateTime dataMatricula) {
        this.alunoId = alunoId;
        this.disciplinaId = disciplinaId;
        this.curriculoId = curriculoId;
        this.tipo = tipo;
        this.status = StatusMatricula.ATIVA;
        this.dataMatricula = dataMatricula;
    }

    public boolean isAtiva() {
        return status == StatusMatricula.ATIVA;
    }

    public void cancelar(LocalDateTime agora) {
        this.status = StatusMatricula.CANCELADA;
        this.dataCancelamento = agora;
    }

    public void reativar(TipoMatricula tipo, LocalDateTime agora) {
        this.tipo = tipo;
        this.status = StatusMatricula.ATIVA;
        this.dataMatricula = agora;
        this.dataCancelamento = null;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getAlunoId() {
        return alunoId;
    }

    public void setAlunoId(String alunoId) {
        this.alunoId = alunoId;
    }

    public String getDisciplinaId() {
        return disciplinaId;
    }

    public void setDisciplinaId(String disciplinaId) {
        this.disciplinaId = disciplinaId;
    }

    public String getCurriculoId() {
        return curriculoId;
    }

    public void setCurriculoId(String curriculoId) {
        this.curriculoId = curriculoId;
    }

    public TipoMatricula getTipo() {
        return tipo;
    }

    public void setTipo(TipoMatricula tipo) {
        this.tipo = tipo;
    }

    public StatusMatricula getStatus() {
        return status;
    }

    public void setStatus(StatusMatricula status) {
        this.status = status;
    }

    public LocalDateTime getDataMatricula() {
        return dataMatricula;
    }

    public void setDataMatricula(LocalDateTime dataMatricula) {
        this.dataMatricula = dataMatricula;
    }

    public LocalDateTime getDataCancelamento() {
        return dataCancelamento;
    }

    public void setDataCancelamento(LocalDateTime dataCancelamento) {
        this.dataCancelamento = dataCancelamento;
    }
}
