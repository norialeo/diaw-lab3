package br.pucminas.matriculas.repository;

import static org.springframework.data.mongodb.core.query.Criteria.where;
import static org.springframework.data.mongodb.core.query.Query.query;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Update;

import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.model.StatusDisciplina;

class DisciplinaRepositoryCustomImpl implements DisciplinaRepositoryCustom {

    private final MongoTemplate mongoTemplate;

    DisciplinaRepositoryCustomImpl(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public boolean reservarVaga(String disciplinaId) {
        var condicao = query(where("_id").is(disciplinaId)
                .and("status").is(StatusDisciplina.ABERTA)
                .and("totalMatriculados").lt(Disciplina.MAX_ALUNOS));
        return mongoTemplate.updateFirst(condicao, new Update().inc("totalMatriculados", 1), Disciplina.class)
                .getModifiedCount() == 1;
    }

    @Override
    public void liberarVaga(String disciplinaId) {
        var condicao = query(where("_id").is(disciplinaId).and("totalMatriculados").gt(0));
        mongoTemplate.updateFirst(condicao, new Update().inc("totalMatriculados", -1), Disciplina.class);
    }
}
