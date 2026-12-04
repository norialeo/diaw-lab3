package br.pucminas.matriculas.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import br.pucminas.matriculas.model.Secretaria;
import br.pucminas.matriculas.repository.SecretariaRepository;
import br.pucminas.matriculas.service.UsuarioService;

/**
 * Cria o primeiro usuário da secretaria quando o banco está vazio,
 * para que seja possível entrar no sistema e cadastrar os demais usuários.
 */
@Component
@ConditionalOnProperty(prefix = "app.seed", name = "enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final SecretariaRepository secretariaRepository;
    private final UsuarioService usuarioService;
    private final String loginSecretaria;
    private final String senhaSecretaria;

    public DataSeeder(SecretariaRepository secretariaRepository, UsuarioService usuarioService,
            @Value("${app.seed.secretaria.login:secretaria}") String loginSecretaria,
            @Value("${app.seed.secretaria.senha:secretaria123}") String senhaSecretaria) {
        this.secretariaRepository = secretariaRepository;
        this.usuarioService = usuarioService;
        this.loginSecretaria = loginSecretaria;
        this.senhaSecretaria = senhaSecretaria;
    }

    @Override
    public void run(ApplicationArguments args) {
        criarSecretariaInicial();
    }

    private void criarSecretariaInicial() {
        if (secretariaRepository.count() > 0) {
            return;
        }
        String login = UsuarioService.normalizarLogin(loginSecretaria);
        secretariaRepository.save(new Secretaria("Secretaria Acadêmica", login, usuarioService.codificarSenha(senhaSecretaria)));
        log.info("Usuário inicial da secretaria criado (login: {}).", login);
    }
}
