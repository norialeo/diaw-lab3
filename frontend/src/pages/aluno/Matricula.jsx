import { useCallback, useEffect, useMemo, useState } from 'react'
import { SituacaoCurriculo, SituacaoDisciplina, SituacaoMatricula, SituacaoStatusDisciplina, Vagas } from '../../components/Badges'
import { Alerta, Carregando, Vazio } from '../../components/Feedback'
import { api } from '../../services/api'
import { data, dataHora, LIMITES_MATRICULA, moeda, TIPOS_MATRICULA } from '../../utils/format'

export default function Matricula() {
  const [curriculos, setCurriculos] = useState(null)
  const [curriculoId, setCurriculoId] = useState('')
  const [disciplinas, setDisciplinas] = useState(null)
  const [matriculas, setMatriculas] = useState([])
  const [processando, setProcessando] = useState(null)
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')

  useEffect(() => {
    api.get('/curriculos')
      .then((lista) => {
        setCurriculos(lista)
        const aberto = lista.find((c) => c.periodoAberto) ?? lista[0]
        if (aberto) setCurriculoId(aberto.id)
      })
      .catch((e) => setErro(e.message))
  }, [])

  const carregarSemestre = useCallback(async (id) => {
    if (!id) return
    try {
      const [listaDisciplinas, listaMatriculas] = await Promise.all([
        api.get(`/disciplinas?curriculoId=${encodeURIComponent(id)}`),
        api.get(`/aluno/matriculas?curriculoId=${encodeURIComponent(id)}`),
      ])
      setDisciplinas(listaDisciplinas)
      setMatriculas(listaMatriculas)
    } catch (e) {
      setErro(e.message)
    }
  }, [])

  useEffect(() => {
    carregarSemestre(curriculoId)
  }, [curriculoId, carregarSemestre])

  const curriculo = curriculos?.find((c) => c.id === curriculoId)
  const ativas = useMemo(() => matriculas.filter((m) => m.status === 'ATIVA'), [matriculas])
  const contagem = {
    OBRIGATORIA: ativas.filter((m) => m.tipo === 'OBRIGATORIA').length,
    OPTATIVA: ativas.filter((m) => m.tipo === 'OPTATIVA').length,
  }
  const matriculaPorDisciplina = Object.fromEntries(ativas.map((m) => [m.disciplinaId, m]))

  async function matricular(disciplina, tipo) {
    setErro('')
    setSucesso('')
    setProcessando(disciplina.id)
    try {
      await api.post('/aluno/matriculas', { disciplinaId: disciplina.id, tipo })
      setSucesso(`Matrícula em ${disciplina.nome} realizada. O sistema de cobranças foi notificado.`)
      await carregarSemestre(curriculoId)
    } catch (e) {
      setErro(e.message)
    } finally {
      setProcessando(null)
    }
  }

  async function cancelar(matricula) {
    if (!window.confirm(`Cancelar a matrícula em ${matricula.disciplinaNome}?`)) return
    setErro('')
    setSucesso('')
    setProcessando(matricula.id)
    try {
      await api.post(`/aluno/matriculas/${matricula.id}/cancelamento`)
      setSucesso(`Matrícula em ${matricula.disciplinaNome} cancelada. O sistema de cobranças foi notificado.`)
      await carregarSemestre(curriculoId)
    } catch (e) {
      setErro(e.message)
    } finally {
      setProcessando(null)
    }
  }

  if (!curriculos) return <section><Alerta>{erro}</Alerta>{!erro && <Carregando />}</section>

  return (
    <section>
      <div className="cabecalho-pagina cabecalho-com-acao">
        <div>
          <h1>Matrícula</h1>
          <p>Escolha até 4 disciplinas como 1ª opção (obrigatórias) e até 2 alternativas (optativas).</p>
        </div>
        {curriculos.length > 0 && (
          <label className="campo campo-inline">
            <span>Semestre</span>
            <select value={curriculoId} onChange={(e) => setCurriculoId(e.target.value)}>
              {curriculos.map((c) => <option key={c.id} value={c.id}>{c.semestre}</option>)}
            </select>
          </label>
        )}
      </div>
      <Alerta aoFechar={() => setErro('')}>{erro}</Alerta>
      <Alerta tipo="sucesso" aoFechar={() => setSucesso('')}>{sucesso}</Alerta>

      {!curriculo ? <div className="cartao"><Vazio>Nenhum currículo disponível.</Vazio></div> : (
        <>
          <div className="resumo">
            <div className="resumo-item">
              <small>Período de matrículas</small>
              <strong>{data(curriculo.dataInicioMatricula)} a {data(curriculo.dataFimMatricula)}</strong>
              <SituacaoCurriculo curriculo={curriculo} />
            </div>
            {['OBRIGATORIA', 'OPTATIVA'].map((tipo) => (
              <div className="resumo-item" key={tipo}>
                <small>{TIPOS_MATRICULA[tipo]}</small>
                <strong className="resumo-numero">{contagem[tipo]} / {LIMITES_MATRICULA[tipo]}</strong>
                <span className="texto-suave">{LIMITES_MATRICULA[tipo] - contagem[tipo]} restante(s)</span>
              </div>
            ))}
          </div>

          <div className="cartao">
            <h2>Disciplinas ofertadas em {curriculo.semestre}</h2>
            {!disciplinas ? <Carregando /> : disciplinas.length === 0 ? <Vazio>Nenhuma disciplina ofertada.</Vazio> : (
              <table className="tabela">
                <thead>
                  <tr><th>Código</th><th>Disciplina</th><th>Curso</th><th>Professor</th><th>Valor</th><th>Inscritos</th><th>Situação</th><th className="col-acoes">Matricular como</th></tr>
                </thead>
                <tbody>
                  {disciplinas.map((d) => {
                    const minha = matriculaPorDisciplina[d.id]
                    const podeMatricular = curriculo.periodoAberto && d.inscricoesAbertas && !minha
                    return (
                      <tr key={d.id} className={minha ? 'linha-destaque' : undefined}>
                        <td>{d.codigo}</td>
                        <td><strong>{d.nome}</strong></td>
                        <td>{d.cursoNome}</td>
                        <td>{d.professorNome}</td>
                        <td>{moeda(d.valor)}</td>
                        <td><Vagas disciplina={d} /></td>
                        <td><SituacaoDisciplina disciplina={d} /></td>
                        <td className="col-acoes">
                          {minha ? (
                            <span className="badge badge-primario">Matriculado · {minha.tipo === 'OBRIGATORIA' ? 'obrigatória' : 'optativa'}</span>
                          ) : podeMatricular ? (
                            <>
                              <button type="button" className="botao botao-pequeno botao-primario" disabled={processando === d.id || contagem.OBRIGATORIA >= 4} onClick={() => matricular(d, 'OBRIGATORIA')}>Obrigatória</button>
                              <button type="button" className="botao botao-pequeno" disabled={processando === d.id || contagem.OPTATIVA >= 2} onClick={() => matricular(d, 'OPTATIVA')}>Optativa</button>
                            </>
                          ) : (
                            <span className="texto-suave">Indisponível</span>
                          )}
                        </td>
                      </tr>
                    )
                  })}
                </tbody>
              </table>
            )}
          </div>

          <div className="cartao">
            <h2>Minhas matrículas em {curriculo.semestre}</h2>
            {matriculas.length === 0 ? <Vazio>Você ainda não se matriculou neste semestre.</Vazio> : (
              <table className="tabela">
                <thead>
                  <tr><th>Disciplina</th><th>Professor</th><th>Tipo</th><th>Valor</th><th>Matrícula</th><th>Disciplina no semestre</th><th>Data</th><th className="col-acoes">Ações</th></tr>
                </thead>
                <tbody>
                  {matriculas.map((m) => (
                    <tr key={m.id}>
                      <td><strong>{m.disciplinaCodigo} – {m.disciplinaNome}</strong></td>
                      <td>{m.professorNome}</td>
                      <td>{TIPOS_MATRICULA[m.tipo]}</td>
                      <td>{moeda(m.valor)}</td>
                      <td><SituacaoMatricula status={m.status} /></td>
                      <td><SituacaoStatusDisciplina status={m.statusDisciplina} /></td>
                      <td>{dataHora(m.status === 'ATIVA' ? m.dataMatricula : m.dataCancelamento)}</td>
                      <td className="col-acoes">
                        {m.status === 'ATIVA' && curriculo.periodoAberto && (
                          <button type="button" className="botao botao-pequeno botao-perigo" disabled={processando === m.id} onClick={() => cancelar(m)}>Cancelar</button>
                        )}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        </>
      )}
    </section>
  )
}
