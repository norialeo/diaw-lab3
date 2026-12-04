package br.pucminas.matriculas.model;

import org.springframework.data.annotation.Id;

/**
 * Usuário do sistema. Todo usuário tem login e senha para validação do acesso.
 */
public abstract class Usuario {

    @Id
    private String id;
    private String nome;
    private String login;
    private String senha;

    public boolean validarSenha(String senha) {
        throw new UnsupportedOperationException("Não implementado");
    }

    public String getId() { return id; }
    public String getNome() { return nome; }
    public String getLogin() { return login; }
    public String getSenha() { return senha; }
}
