package br.pucminas.matriculas.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import br.pucminas.matriculas.model.Usuario;

/**
 * Emite o token JWT (HS256) entregue ao usuário depois que login e senha são validados.
 * O {@code sub} do token é o id do usuário e a claim {@code perfil} define as permissões.
 */
@Service
public class TokenService {

    public static final String EMISSOR = "sistema-matriculas";
    public static final String CLAIM_PERFIL = "perfil";

    private final JwtEncoder jwtEncoder;
    private final Clock clock;
    private final Duration validade;

    public TokenService(JwtEncoder jwtEncoder, Clock clock,
            @Value("${app.jwt.expiracao:8h}") Duration validade) {
        this.jwtEncoder = jwtEncoder;
        this.clock = clock;
        this.validade = validade;
    }

    public TokenGerado gerarToken(Usuario usuario) {
        Instant agora = clock.instant();
        Instant expiraEm = agora.plus(validade);
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer(EMISSOR)
                .issuedAt(agora)
                .expiresAt(expiraEm)
                .subject(usuario.getId())
                .claim(CLAIM_PERFIL, usuario.getPerfil().name())
                .claim("nome", usuario.getNome())
                .claim("login", usuario.getLogin())
                .build();
        JwsHeader cabecalho = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(cabecalho, claims)).getTokenValue();
        return new TokenGerado(token, expiraEm);
    }

    public record TokenGerado(String valor, Instant expiraEm) {
    }
}
