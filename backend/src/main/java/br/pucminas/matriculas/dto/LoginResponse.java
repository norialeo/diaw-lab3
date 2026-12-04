package br.pucminas.matriculas.dto;

import java.time.Instant;

/**
 * Resposta do login: token JWT (enviado no cabeçalho {@code Authorization: Bearer})
 * e os dados do usuário autenticado.
 */
public record LoginResponse(String token, Instant expiraEm, UsuarioResponse usuario) {
}
