package br.pucminas.matriculas.config;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import br.pucminas.matriculas.dto.CurriculoDtos.CurriculoRequest;
import br.pucminas.matriculas.dto.CursoDtos.CursoRequest;
import br.pucminas.matriculas.dto.DisciplinaDtos.DisciplinaRequest;
import br.pucminas.matriculas.dto.UsuarioDtos.AlunoRequest;
import br.pucminas.matriculas.dto.UsuarioDtos.ProfessorRequest;
import br.pucminas.matriculas.model.Secretaria;
import br.pucminas.matriculas.model.TipoMatricula;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.SecretariaRepository;
import br.pucminas.matriculas.service.AlunoService;
import br.pucminas.matriculas.service.CurriculoService;
import br.pucminas.matriculas.service.CursoService;
import br.pucminas.matriculas.service.DisciplinaService;
import br.pucminas.matriculas.service.MatriculaService;
import br.pucminas.matriculas.service.ProfessorService;
import br.pucminas.matriculas.service.UsuarioService;

/**
 * Carga inicial do banco:
 * <ul>
 * <li>cria o primeiro usuário da secretaria quando não existe nenhum;</li>
 * <li>se {@code app.seed.demo=true} e não houver cursos, cria dados de demonstração (cursos, professores,
 * alunos, currículo do próximo semestre com o período de matrículas aberto e algumas matrículas).</li>
 * </ul>
 * Os dados de demonstração passam pelos serviços, então seguem as mesmas regras de negócio da API.
 */
@Component
@ConditionalOnProperty(prefix = "app.seed", name = "enabled", havingValue = "true", matchIfMissing = true)
public class DataSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);
    private static final String SENHA_PROFESSOR = "prof123";
    private static final String SENHA_ALUNO = "aluno123";

    private final SecretariaRepository secretariaRepository;
    private final CursoRepository cursoRepository;
    private final UsuarioService usuarioService;
    private final CursoService cursoService;
    private final ProfessorService professorService;
    private final AlunoService alunoService;
    private final CurriculoService curriculoService;
    private final DisciplinaService disciplinaService;
    private final MatriculaService matriculaService;
    private final Clock clock;
    private final String loginSecretaria;
    private final String senhaSecretaria;
    private final boolean dadosDemonstracao;

    public DataSeeder(SecretariaRepository secretariaRepository, CursoRepository cursoRepository,
            UsuarioService usuarioService, CursoService cursoService, ProfessorService professorService,
            AlunoService alunoService, CurriculoService curriculoService, DisciplinaService disciplinaService,
            MatriculaService matriculaService, Clock clock,
            @Value("${app.seed.secretaria.login:secretaria}") String loginSecretaria,
            @Value("${app.seed.secretaria.senha:secretaria123}") String senhaSecretaria,
            @Value("${app.seed.demo:true}") boolean dadosDemonstracao) {
        this.secretariaRepository = secretariaRepository;
        this.cursoRepository = cursoRepository;
        this.usuarioService = usuarioService;
        this.cursoService = cursoService;
        this.professorService = professorService;
        this.alunoService = alunoService;
        this.curriculoService = curriculoService;
        this.disciplinaService = disciplinaService;
        this.matriculaService = matriculaService;
        this.clock = clock;
        this.loginSecretaria = loginSecretaria;
        this.senhaSecretaria = senhaSecretaria;
        this.dadosDemonstracao = dadosDemonstracao;
    }

    @Override
    public void run(ApplicationArguments args) {
        criarSecretariaInicial();
        if (dadosDemonstracao && cursoRepository.count() == 0) {
            criarDadosDemonstracao();
        }
    }

    private void criarSecretariaInicial() {
        if (secretariaRepository.count() > 0) {
            return;
        }
        String login = UsuarioService.normalizarLogin(loginSecretaria);
        secretariaRepository.save(new Secretaria("Secretaria Acadêmica", login, usuarioService.codificarSenha(senhaSecretaria)));
        log.info("Usuário inicial da secretaria criado (login: {}).", login);
    }

    private void criarDadosDemonstracao() {
        String es = cursoService.criar(new CursoRequest("Engenharia de Software", 200)).id();
        String cc = cursoService.criar(new CursoRequest("Ciência da Computação", 200)).id();
        String si = cursoService.criar(new CursoRequest("Sistemas de Informação", 180)).id();

        String ana = professorService.criar(new ProfessorRequest("Ana Souza", "ana.souza", SENHA_PROFESSOR)).id();
        String carlos = professorService.criar(new ProfessorRequest("Carlos Lima", "carlos.lima", SENHA_PROFESSOR)).id();
        String mariana = professorService.criar(new ProfessorRequest("Mariana Rocha", "mariana.rocha", SENHA_PROFESSOR)).id();

        List<String> alunos = List.of(
                aluno("Ana Clara Martins", "ana.martins", "2027001", es),
                aluno("Bruno Henrique Alves", "bruno.alves", "2027002", es),
                aluno("Camila Ferreira", "camila.ferreira", "2027003", es),
                aluno("Diego Santos", "diego.santos", "2027004", cc),
                aluno("Eduarda Ribeiro", "eduarda.ribeiro", "2027005", es),
                aluno("Felipe Carvalho", "felipe.carvalho", "2027006", si),
                aluno("Gabriela Nunes", "gabriela.nunes", "2027007", cc),
                aluno("Henrique Moreira", "henrique.moreira", "2027008", si));

        LocalDate hoje = LocalDate.now(clock);
        String curriculo = curriculoService.gerarCurriculo(
                new CurriculoRequest(proximoSemestre(hoje), hoje.minusDays(2), hoje.plusDays(60), null)).id();

        String algoritmos = disciplina("ES101", "Algoritmos e Estruturas de Dados", "450.00", es, ana, curriculo);
        String web = disciplina("ES102", "Desenvolvimento e Integração de Aplicações Web", "480.00", es, carlos, curriculo);
        String modelagem = disciplina("ES103", "Modelagem de Software", "420.00", es, mariana, curriculo);
        String bancoDados = disciplina("ES104", "Banco de Dados", "450.00", es, ana, curriculo);
        disciplina("ES105", "Engenharia de Requisitos", "400.00", es, mariana, curriculo);
        disciplina("ES106", "Programação Orientada a Objetos", "470.00", es, carlos, curriculo);
        String arquitetura = disciplina("CC201", "Arquitetura de Computadores", "430.00", cc, ana, curriculo);
        disciplina("SI301", "Gestão de Projetos de TI", "390.00", si, mariana, curriculo);

        matricular(alunos.get(0), algoritmos, TipoMatricula.OBRIGATORIA);
        matricular(alunos.get(0), web, TipoMatricula.OBRIGATORIA);
        matricular(alunos.get(0), arquitetura, TipoMatricula.OPTATIVA);
        matricular(alunos.get(1), algoritmos, TipoMatricula.OBRIGATORIA);
        matricular(alunos.get(1), web, TipoMatricula.OBRIGATORIA);
        matricular(alunos.get(1), bancoDados, TipoMatricula.OPTATIVA);
        matricular(alunos.get(2), algoritmos, TipoMatricula.OBRIGATORIA);
        matricular(alunos.get(2), modelagem, TipoMatricula.OBRIGATORIA);
        matricular(alunos.get(3), algoritmos, TipoMatricula.OBRIGATORIA);
        matricular(alunos.get(4), web, TipoMatricula.OBRIGATORIA);
        matricular(alunos.get(5), modelagem, TipoMatricula.OBRIGATORIA);

        log.info("Dados de demonstração criados (semestre {}).", proximoSemestre(hoje));
    }

    /** Semestre seguinte à data informada: no 1º semestre do ano, AAAA/2; no 2º, (AAAA+1)/1. */
    static String proximoSemestre(LocalDate hoje) {
        return hoje.getMonthValue() <= 6 ? hoje.getYear() + "/2" : (hoje.getYear() + 1) + "/1";
    }

    private String aluno(String nome, String login, String matricula, String cursoId) {
        return alunoService.criar(new AlunoRequest(nome, login, SENHA_ALUNO, matricula, cursoId)).id();
    }

    private String disciplina(String codigo, String nome, String valor, String cursoId, String professorId,
            String curriculoId) {
        return disciplinaService.criar(
                new DisciplinaRequest(codigo, nome, new BigDecimal(valor), cursoId, professorId, curriculoId)).id();
    }

    private void matricular(String alunoId, String disciplinaId, TipoMatricula tipo) {
        matriculaService.matricular(alunoId, disciplinaId, tipo);
    }
}
