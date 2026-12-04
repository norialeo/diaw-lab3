import { useEffect, useState } from 'react'
import { SituacaoDisciplina, Vagas } from '../../components/Badges'
import { Alerta, Carregando, Vazio } from '../../components/Feedback'
import { api } from '../../services/api'
import { dataHora, TIPOS_MATRICULA } from '../../utils/format'

export default function MinhasDisciplinas() {
  const [disciplinas, setDisciplinas] = useState(null)
  const [abertaId, setAbertaId] = useState(null)
  const [alunos, setAlunos] = useState({})
  const [erro, setErro] = useState('')

  useEffect(() => {
    api.get('/professor/disciplinas').then(setDisciplinas).catch((e) => setErro(e.message))
  }, [])

  async function alternar(disciplina) {
    if (abertaId === disciplina.id) {
      setAbertaId(null)
      return
    }
    setAbertaId(disciplina.id)
    setErro('')
    try {
      const lista = await api.get(`/professor/disciplinas/${disciplina.id}/alunos`)
      setAlunos((atual) => ({ ...atual, [disciplina.id]: lista }))
    } catch (e) {
      setErro(e.message)
    }
  }

  const porSemestre = {}
  for (const d of disciplinas ?? []) {
    ;(porSemestre[d.semestre] ??= []).push(d)
  }

  return (
    <section>
      <div className="cabecalho-pagina">
        <h1>Minhas disciplinas</h1>
        <p>Consulte os alunos matriculados em cada disciplina que você leciona.</p>
      </div>
      <Alerta aoFechar={() => setErro('')}>{erro}</Alerta>
      {!disciplinas ? (!erro && <Carregando />) : disciplinas.length === 0 ? (
        <div className="cartao"><Vazio>Você não está vinculado a nenhuma disciplina.</Vazio></div>
      ) : (
        Object.entries(porSemestre).sort(([a], [b]) => b.localeCompare(a)).map(([semestre, lista]) => (
          <div className="cartao" key={semestre}>
            <h2>Semestre {semestre}</h2>
            <div className="lista-disciplinas">
              {lista.map((d) => (
                <div key={d.id} className={`disciplina-item${abertaId === d.id ? ' aberta' : ''}`}>
                  <button type="button" className="disciplina-cabecalho" onClick={() => alternar(d)} aria-expanded={abertaId === d.id}>
                    <span className="disciplina-titulo">
                      <strong>{d.codigo} – {d.nome}</strong>
                      <small>{d.cursoNome}</small>
                    </span>
                    <Vagas disciplina={d} />
                    <SituacaoDisciplina disciplina={d} />
                    <span className="seta" aria-hidden="true">{abertaId === d.id ? '▲' : '▼'}</span>
                  </button>
                  {abertaId === d.id && (
                    <div className="disciplina-alunos">
                      {!alunos[d.id] ? <Carregando /> : alunos[d.id].length === 0 ? <Vazio>Nenhum aluno matriculado.</Vazio> : (
                        <table className="tabela">
                          <thead>
                            <tr><th>Aluno</th><th>Matrícula</th><th>Curso</th><th>Tipo</th><th>Matriculado em</th></tr>
                          </thead>
                          <tbody>
                            {alunos[d.id].map((a) => (
                              <tr key={a.alunoId}>
                                <td><strong>{a.nome}</strong></td>
                                <td>{a.matricula}</td>
                                <td>{a.cursoNome}</td>
                                <td>{TIPOS_MATRICULA[a.tipo]}</td>
                                <td>{dataHora(a.dataMatricula)}</td>
                              </tr>
                            ))}
                          </tbody>
                        </table>
                      )}
                    </div>
                  )}
                </div>
              ))}
            </div>
          </div>
        ))
      )}
    </section>
  )
}
