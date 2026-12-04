package br.pucminas.matriculas.controller;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;

import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Secretaria;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;
import br.pucminas.matriculas.repository.SecretariaRepository;

/**
 * Testa o login e a proteção das rotas da API (sem banco: os repositórios de usuários são simulados).
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AutenticacaoIntegracaoTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @MockitoBean
    private AlunoRepository alunoRepository;
    @MockitoBean
    private ProfessorRepository professorRepository;
    @MockitoBean
    private SecretariaRepository secretariaRepository;

    private String login(String login, String senha) throws Exception {
        String corpo = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"" + login + "\",\"senha\":\"" + senha + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(corpo, "$.token");
    }

    private Secretaria secretaria() {
        Secretaria secretaria = new Secretaria("Secretaria Acadêmica", "secretaria", passwordEncoder.encode("secretaria123"));
        secretaria.setId("secretaria-1");
        when(secretariaRepository.findByLogin("secretaria")).thenReturn(Optional.of(secretaria));
        when(secretariaRepository.findById("secretaria-1")).thenReturn(Optional.of(secretaria));
        return secretaria;
    }

    @Test
    void loginValidoGeraTokenQueDaAcessoAosDadosDoUsuario() throws Exception {
        secretaria();

        String token = login("  Secretaria ", "secretaria123");

        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.login").value("secretaria"))
                .andExpect(jsonPath("$.perfil").value("SECRETARIA"));
    }

    @Test
    void senhaInvalidaRetorna401ComMensagem() throws Exception {
        secretaria();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"secretaria\",\"senha\":\"errada\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.detail").value("Usuário ou senha inválidos."));
    }

    @Test
    void loginSemSenhaRetorna400() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"login\":\"secretaria\",\"senha\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros.senha").value("Informe a senha."));
    }

    @Test
    void rotasProtegidasExigemLogin() throws Exception {
        mockMvc.perform(get("/api/auth/me")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/cursos")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/aluno/matriculas")).andExpect(status().isUnauthorized());
    }

    @Test
    void tokenInvalidoEhRecusado() throws Exception {
        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer token-falso"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void cadaPerfilAcessaSomenteAsSuasRotas() throws Exception {
        Aluno aluno = new Aluno("Ana Clara Martins", "ana.martins", passwordEncoder.encode("aluno123"), "2027001", "curso-1");
        aluno.setId("aluno-1");
        when(alunoRepository.findByLogin("ana.martins")).thenReturn(Optional.of(aluno));

        String tokenAluno = login("ana.martins", "aluno123");

        mockMvc.perform(get("/api/alunos").header("Authorization", "Bearer " + tokenAluno))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/api/professor/disciplinas").header("Authorization", "Bearer " + tokenAluno))
                .andExpect(status().isForbidden());
    }
}
