package br.pucminas.matriculas.service;

import java.util.Optional;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.pucminas.matriculas.dto.LoginRequest;
import br.pucminas.matriculas.dto.LoginResponse;
import br.pucminas.matriculas.dto.UsuarioResponse;
import br.pucminas.matriculas.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculas.model.Perfil;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.security.TokenService;
import br.pucminas.matriculas.security.TokenService.TokenGerado;

/**
 * Login de alunos, professores e secretaria com validação de senha.
 */
@Service
public class AuthService {

    static final String CREDENCIAIS_INVALIDAS = "Usuário ou senha inválidos.";

    private final UsuarioService usuarioService;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;
    /** Hash usado quando o login não existe, para o tempo de resposta não revelar quais logins existem. */
    private final String hashFicticio;

    public AuthService(UsuarioService usuarioService, TokenService tokenService, PasswordEncoder passwordEncoder) {
        this.usuarioService = usuarioService;
        this.tokenService = tokenService;
        this.passwordEncoder = passwordEncoder;
        this.hashFicticio = passwordEncoder.encode("senha-ficticia-para-tempo-constante");
    }

    public LoginResponse login(LoginRequest requisicao) {
        Optional<Usuario> encontrado = usuarioService.buscarPorLogin(requisicao.login());
        if (encontrado.isEmpty()) {
            passwordEncoder.matches(requisicao.senha(), hashFicticio);
            throw new BadCredentialsException(CREDENCIAIS_INVALIDAS);
        }
        Usuario usuario = encontrado.get();
        if (!usuario.validarSenha(requisicao.senha(), passwordEncoder)) {
            throw new BadCredentialsException(CREDENCIAIS_INVALIDAS);
        }
        TokenGerado token = tokenService.gerarToken(usuario);
        return new LoginResponse(token.valor(), token.expiraEm(), UsuarioResponse.de(usuario));
    }

    public UsuarioResponse usuarioAutenticado(String id, Perfil perfil) {
        return usuarioService.buscarPorId(id, perfil)
                .map(UsuarioResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
    }
}
