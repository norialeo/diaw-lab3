package br.pucminas.matriculas.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

/**
 * Notificação enviada pelo sistema de matrículas ao sistema de cobranças
 * (cobrança ao matricular, estorno ao cancelar).
 */
@Document(collection = "notificacoes_cobranca")
public class NotificacaoCobranca {

    @Id
    private String id;
    @Indexed
    private String alunoId;
    private String matriculaId;
    private String disciplinaId;
    private String disciplinaNome;
    private String semestre;
    private BigDecimal valor;
    private TipoNotificacao tipo;
    private LocalDateTime dataHora;

    public NotificacaoCobranca() {
    }

    public NotificacaoCobranca(String alunoId, String matriculaId, String disciplinaId, String disciplinaNome,
            String semestre, BigDecimal valor, TipoNotificacao tipo, LocalDateTime dataHora) {
        this.alunoId = alunoId;
        this.matriculaId = matriculaId;
        this.disciplinaId = disciplinaId;
        this.disciplinaNome = disciplinaNome;
        this.semestre = semestre;
        this.valor = valor;
        this.tipo = tipo;
        this.dataHora = dataHora;
    }

    public String getId() {
        return id;
    }

    public String getAlunoId() {
        return alunoId;
    }

    public String getMatriculaId() {
        return matriculaId;
    }

    public String getDisciplinaId() {
        return disciplinaId;
    }

    public String getDisciplinaNome() {
        return disciplinaNome;
    }

    public String getSemestre() {
        return semestre;
    }

    public BigDecimal getValor() {
        return valor;
    }

    public TipoNotificacao getTipo() {
        return tipo;
    }

    public LocalDateTime getDataHora() {
        return dataHora;
    }
}
