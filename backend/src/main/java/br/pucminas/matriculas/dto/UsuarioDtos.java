package br.pucminas.matriculas.dto;

import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.model.Professor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * DTOs de professores e alunos. A senha é obrigatória no cadastro e opcional na edição
 * (em branco mantém a atual); essa regra é validada no serviço.
 */
public final class UsuarioDtos {

    private static final String LOGIN_REGEX = "^\\s*[A-Za-z0-9._-]{3,40}\\s*$";
    private static final String LOGIN_MSG = "O login deve ter de 3 a 40 caracteres (letras, números, ponto, hífen ou sublinhado).";

    private UsuarioDtos() {
    }

    public record ProfessorRequest(
            @NotBlank(message = "Informe o nome.") @Size(max = 120, message = "O nome deve ter até 120 caracteres.") String nome,
            @NotBlank(message = "Informe o login.") @Pattern(regexp = LOGIN_REGEX, message = LOGIN_MSG) String login,
            String senha) {
    }

    public record ProfessorResponse(String id, String nome, String login) {

        public static ProfessorResponse de(Professor professor) {
            return new ProfessorResponse(professor.getId(), professor.getNome(), professor.getLogin());
        }
    }

    public record AlunoRequest(
            @NotBlank(message = "Informe o nome.") @Size(max = 120, message = "O nome deve ter até 120 caracteres.") String nome,
            @NotBlank(message = "Informe o login.") @Pattern(regexp = LOGIN_REGEX, message = LOGIN_MSG) String login,
            String senha,
            @NotBlank(message = "Informe o número de matrícula.") @Size(max = 20, message = "O número de matrícula deve ter até 20 caracteres.") String matricula,
            @NotBlank(message = "Informe o curso.") String cursoId) {
    }

    public record AlunoResponse(String id, String nome, String login, String matricula, String cursoId,
            String cursoNome) {

        public static AlunoResponse de(Aluno aluno, String cursoNome) {
            return new AlunoResponse(aluno.getId(), aluno.getNome(), aluno.getLogin(), aluno.getMatricula(),
                    aluno.getCursoId(), cursoNome);
        }
    }
}
