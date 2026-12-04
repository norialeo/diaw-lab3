package br.pucminas.matriculas.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import br.pucminas.matriculas.dto.LoginRequest;
import br.pucminas.matriculas.dto.LoginResponse;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Perfil;
import br.pucminas.matriculas.security.TokenService;
import br.pucminas.matriculas.security.TokenService.TokenGerado;

class AuthServiceTest {

    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);
    private final UsuarioService usuarioService = mock(UsuarioService.class);
    private final TokenService tokenService = mock(TokenService.class);
    private final AuthService authService = new AuthService(usuarioService, tokenService, encoder);

    private Aluno aluno() {
        Aluno aluno = new Aluno("Ana Clara Martins", "ana.martins", encoder.encode("aluno123"), "2027001", "curso-1");
        aluno.setId("aluno-1");
        return aluno;
    }

    @Test
    void loginComSenhaCorretaRetornaTokenEUsuario() {
        Aluno aluno = aluno();
        when(usuarioService.buscarPorLogin("ana.martins")).thenReturn(Optional.of(aluno));
        when(tokenService.gerarToken(aluno)).thenReturn(new TokenGerado("token-jwt", Instant.parse("2027-01-01T00:00:00Z")));

        LoginResponse resposta = authService.login(new LoginRequest("ana.martins", "aluno123"));

        assertThat(resposta.token()).isEqualTo("token-jwt");
        assertThat(resposta.usuario().id()).isEqualTo("aluno-1");
        assertThat(resposta.usuario().perfil()).isEqualTo(Perfil.ALUNO);
    }

    @Test
    void loginComSenhaIncorretaEhRecusado() {
        when(usuarioService.buscarPorLogin("ana.martins")).thenReturn(Optional.of(aluno()));

        assertThatThrownBy(() -> authService.login(new LoginRequest("ana.martins", "senha-errada")))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage(AuthService.CREDENCIAIS_INVALIDAS);
        verify(tokenService, never()).gerarToken(any());
    }

    @Test
    void loginInexistenteRecebeAMesmaMensagemDeSenhaIncorreta() {
        when(usuarioService.buscarPorLogin("ninguem")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("ninguem", "qualquer")))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage(AuthService.CREDENCIAIS_INVALIDAS);
        verify(tokenService, never()).gerarToken(any());
    }
}
