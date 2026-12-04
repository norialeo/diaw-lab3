package br.pucminas.matriculas.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Usuário do sistema (aluno, professor ou secretaria). Todo usuário tem login e senha,
 * usados para validar o acesso. A senha é guardada apenas como hash BCrypt.
 */
public abstract class Usuario {

    @Id
    private String id;
    private String nome;
    @Indexed(unique = true)
    private String login;
    private String senha;

    protected Usuario() {
    }

    protected Usuario(String nome, String login, String senha) {
        this.nome = nome;
        this.login = login;
        this.senha = senha;
    }

    public abstract Perfil getPerfil();

    /**
     * Confere a senha informada no login com o hash armazenado.
     */
    public boolean validarSenha(String senhaInformada, PasswordEncoder encoder) {
        return senha != null && senhaInformada != null && encoder.matches(senhaInformada, senha);
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getLogin() {
        return login;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public String getSenha() {
        return senha;
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }
}
