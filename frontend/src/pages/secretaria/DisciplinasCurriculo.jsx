import { useCallback, useEffect, useState } from 'react'
import { Link, useParams } from 'react-router'
import { SituacaoCurriculo, SituacaoDisciplina, Vagas } from '../../components/Badges'
import { Alerta, Carregando, Vazio } from '../../components/Feedback'
import { api } from '../../services/api'
import { data, moeda } from '../../utils/format'

const VAZIO = { codigo: '', nome: '', cursoId: '', professorId: '', valor: '' }

export default function DisciplinasCurriculo() {
  const { id } = useParams()
  const [curriculo, setCurriculo] = useState(null)
  const [disciplinas, setDisciplinas] = useState(null)
  const [cursos, setCursos] = useState([])
  const [professores, setProfessores] = useState([])
  const [form, setForm] = useState(VAZIO)
  const [editandoId, setEditandoId] = useState(null)
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')

  const carregar = useCallback(async () => {
    try {
      const [c, d, listaCursos, listaProfessores] = await Promise.all([
        api.get(`/curriculos/${id}`),
        api.get(`/disciplinas?curriculoId=${encodeURIComponent(id)}`),
        api.get('/cursos'),
        api.get('/professores'),
      ])
      setCurriculo(c)
      setDisciplinas(d)
      setCursos(listaCursos)
      setProfessores(listaProfessores)
    } catch (e) {
      setErro(e.message)
    }
  }, [id])

  useEffect(() => {
    carregar()
  }, [carregar])

  function cancelarEdicao() {
    setForm(VAZIO)
    setEditandoId(null)
  }

  async function salvar(evento) {
    evento.preventDefault()
    setErro('')
    setSucesso('')
    const corpo = { ...form, valor: form.valor === '' ? null : Number(form.valor), curriculoId: id }
    try {
      if (editandoId) await api.put(`/disciplinas/${editandoId}`, corpo)
      else await api.post('/disciplinas', corpo)
      setSucesso(editandoId ? 'Disciplina atualizada.' : 'Disciplina adicionada ao currículo.')
      cancelarEdicao()
      carregar()
    } catch (e) {
      setErro(e.message)
    }
  }

  async function excluir(disciplina) {
    if (!window.confirm(`Excluir a disciplina ${disciplina.codigo} – ${disciplina.nome}?`)) return
    setErro('')
    setSucesso('')
    try {
      await api.delete(`/disciplinas/${disciplina.id}`)
      setSucesso('Disciplina excluída.')
      carregar()
    } catch (e) {
      setErro(e.message)
    }
  }

  function editar(d) {
    setEditandoId(d.id)
    setForm({ codigo: d.codigo, nome: d.nome, cursoId: d.cursoId, professorId: d.professorId, valor: String(d.valor) })
  }

  if (!curriculo) {
    return (
      <section>
        <Alerta>{erro}</Alerta>
        {!erro && <Carregando />}
      </section>
    )
  }

  const editavel = !curriculo.matriculasEncerradas

  return (
    <section>
      <Link to="/secretaria/curriculos" className="voltar">← Currículos</Link>
      <div className="cabecalho-pagina">
        <h1>Currículo {curriculo.semestre}</h1>
        <p>
          Matrículas de {data(curriculo.dataInicioMatricula)} a {data(curriculo.dataFimMatricula)} · <SituacaoCurriculo curriculo={curriculo} />
        </p>
      </div>
      <Alerta aoFechar={() => setErro('')}>{erro}</Alerta>
      <Alerta tipo="sucesso" aoFechar={() => setSucesso('')}>{sucesso}</Alerta>

      {editavel ? (
        <form className="cartao formulario" onSubmit={salvar}>
          <h2>{editandoId ? 'Editar disciplina' : 'Adicionar disciplina ao currículo'}</h2>
          <div className="grade-campos">
            <label className="campo">
              <span>Código</span>
              <input value={form.codigo} onChange={(e) => setForm({ ...form, codigo: e.target.value })} placeholder="ES101" required />
            </label>
            <label className="campo campo-largo">
              <span>Nome</span>
              <input value={form.nome} onChange={(e) => setForm({ ...form, nome: e.target.value })} required />
            </label>
            <label className="campo">
              <span>Curso</span>
              <select value={form.cursoId} onChange={(e) => setForm({ ...form, cursoId: e.target.value })} required>
                <option value="">Selecione...</option>
                {cursos.map((c) => <option key={c.id} value={c.id}>{c.nome}</option>)}
              </select>
            </label>
            <label className="campo">
              <span>Professor</span>
              <select value={form.professorId} onChange={(e) => setForm({ ...form, professorId: e.target.value })} required>
                <option value="">Selecione...</option>
                {professores.map((p) => <option key={p.id} value={p.id}>{p.nome}</option>)}
              </select>
            </label>
            <label className="campo">
              <span>Valor (R$)</span>
              <input type="number" min="0" step="0.01" value={form.valor} onChange={(e) => setForm({ ...form, valor: e.target.value })} required />
            </label>
          </div>
          <p className="dica">Cada disciplina aceita no máximo 60 alunos e só ocorre se tiver pelo menos 3 ao final do período.</p>
          <div className="acoes-formulario">
            <button type="submit" className="botao botao-primario">{editandoId ? 'Salvar alterações' : 'Adicionar disciplina'}</button>
            {editandoId && <button type="button" className="botao" onClick={cancelarEdicao}>Cancelar</button>}
          </div>
        </form>
      ) : (
        <Alerta tipo="info">As matrículas deste semestre foram encerradas. As disciplinas não podem mais ser alteradas.</Alerta>
      )}

      <div className="cartao">
        {!disciplinas ? <Carregando /> : disciplinas.length === 0 ? <Vazio>Nenhuma disciplina neste currículo.</Vazio> : (
          <table className="tabela">
            <thead>
              <tr><th>Código</th><th>Disciplina</th><th>Curso</th><th>Professor</th><th>Valor</th><th>Inscritos</th><th>Situação</th>{editavel && <th className="col-acoes">Ações</th>}</tr>
            </thead>
            <tbody>
              {disciplinas.map((d) => (
                <tr key={d.id}>
                  <td>{d.codigo}</td>
                  <td><strong>{d.nome}</strong></td>
                  <td>{d.cursoNome}</td>
                  <td>{d.professorNome}</td>
                  <td>{moeda(d.valor)}</td>
                  <td><Vagas disciplina={d} /></td>
                  <td><SituacaoDisciplina disciplina={d} /></td>
                  {editavel && (
                    <td className="col-acoes">
                      <button type="button" className="botao botao-pequeno" onClick={() => editar(d)}>Editar</button>
                      <button type="button" className="botao botao-pequeno botao-perigo" onClick={() => excluir(d)}>Excluir</button>
                    </td>
                  )}
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </section>
  )
}
