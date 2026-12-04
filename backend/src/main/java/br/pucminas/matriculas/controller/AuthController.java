package br.pucminas.matriculas.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.pucminas.matriculas.dto.LoginRequest;
import br.pucminas.matriculas.dto.LoginResponse;
import br.pucminas.matriculas.dto.UsuarioResponse;
import br.pucminas.matriculas.model.Perfil;
import br.pucminas.matriculas.security.TokenService;
import br.pucminas.matriculas.service.AuthService;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest requisicao) {
        return authService.login(requisicao);
    }

    @GetMapping("/me")
    public UsuarioResponse usuarioAutenticado(@AuthenticationPrincipal Jwt jwt) {
        Perfil perfil = Perfil.valueOf(jwt.getClaimAsString(TokenService.CLAIM_PERFIL));
        return authService.usuarioAutenticado(jwt.getSubject(), perfil);
    }
}
