package br.pucminas.matriculas.service;

import java.util.Locale;
import java.util.Optional;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Perfil;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;
import br.pucminas.matriculas.repository.SecretariaRepository;

/**
 * Operações comuns a todos os usuários (alunos, professores e secretaria),
 * que ficam em coleções separadas no MongoDB.
 */
@Service
public class UsuarioService {

    private final AlunoRepository alunoRepository;
    private final ProfessorRepository professorRepository;
    private final SecretariaRepository secretariaRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(AlunoRepository alunoRepository, ProfessorRepository professorRepository,
            SecretariaRepository secretariaRepository, PasswordEncoder passwordEncoder) {
        this.alunoRepository = alunoRepository;
        this.professorRepository = professorRepository;
        this.secretariaRepository = secretariaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Optional<Usuario> buscarPorLogin(String login) {
        String normalizado = normalizarLogin(login);
        if (normalizado == null || normalizado.isEmpty()) {
            return Optional.empty();
        }
        return secretariaRepository.findByLogin(normalizado).map(Usuario.class::cast)
                .or(() -> professorRepository.findByLogin(normalizado).map(Usuario.class::cast))
                .or(() -> alunoRepository.findByLogin(normalizado).map(Usuario.class::cast));
    }

    public Optional<Usuario> buscarPorId(String id, Perfil perfil) {
        return switch (perfil) {
            case ALUNO -> alunoRepository.findById(id).map(Usuario.class::cast);
            case PROFESSOR -> professorRepository.findById(id).map(Usuario.class::cast);
            case SECRETARIA -> secretariaRepository.findById(id).map(Usuario.class::cast);
        };
    }

    /**
     * O login é único entre todos os usuários do sistema, independentemente do perfil.
     */
    public void garantirLoginDisponivel(String login, String idAtual) {
        buscarPorLogin(login)
                .filter(usuario -> !usuario.getId().equals(idAtual))
                .ifPresent(usuario -> {
                    throw new RegraNegocioException("Já existe um usuário com o login \"" + normalizarLogin(login) + "\".");
                });
    }

    public String codificarSenha(String senha) {
        return passwordEncoder.encode(senha);
    }

    public static String normalizarLogin(String login) {
        return login == null ? null : login.trim().toLowerCase(Locale.ROOT);
    }
}
