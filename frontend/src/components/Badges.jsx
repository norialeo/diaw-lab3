const SITUACAO_DISCIPLINA = {
  ABERTA: { texto: 'Inscrições abertas', classe: 'info' },
  ATIVA: { texto: 'Ativa', classe: 'sucesso' },
  CANCELADA: { texto: 'Cancelada', classe: 'perigo' },
}

export function SituacaoDisciplina({ disciplina }) {
  if (disciplina.status === 'ABERTA' && disciplina.vagasDisponiveis === 0) {
    return <span className="badge badge-alerta">Lotada – inscrições encerradas</span>
  }
  const { texto, classe } = SITUACAO_DISCIPLINA[disciplina.status] ?? { texto: disciplina.status, classe: 'neutro' }
  return <span className={`badge badge-${classe}`}>{texto}</span>
}

export function SituacaoStatusDisciplina({ status }) {
  if (!status) return null
  const { texto, classe } = SITUACAO_DISCIPLINA[status] ?? { texto: status, classe: 'neutro' }
  return <span className={`badge badge-${classe}`}>{status === 'ABERTA' ? 'Aguardando encerramento' : texto}</span>
}

export function SituacaoMatricula({ status }) {
  return status === 'ATIVA'
    ? <span className="badge badge-sucesso">Ativa</span>
    : <span className="badge badge-neutro">Cancelada</span>
}

export function SituacaoCurriculo({ curriculo }) {
  let classe = 'neutro'
  if (curriculo.periodoAberto) classe = 'sucesso'
  else if (!curriculo.matriculasEncerradas && curriculo.situacao.startsWith('Prazo')) classe = 'alerta'
  else if (!curriculo.matriculasEncerradas) classe = 'info'
  return <span className={`badge badge-${classe}`}>{curriculo.situacao}</span>
}

export function Vagas({ disciplina }) {
  const percentual = Math.min(100, Math.round((disciplina.totalMatriculados / disciplina.maximoAlunos) * 100))
  const abaixoDoMinimo = disciplina.totalMatriculados < disciplina.minimoAlunos
  return (
    <div className="vagas" title={`Mínimo ${disciplina.minimoAlunos} e máximo ${disciplina.maximoAlunos} alunos`}>
      <span>
        {disciplina.totalMatriculados}/{disciplina.maximoAlunos}
      </span>
      <div className="vagas-barra">
        <div className={`vagas-preenchido${abaixoDoMinimo ? ' abaixo' : ''}`} style={{ width: `${percentual}%` }} />
      </div>
    </div>
  )
}
