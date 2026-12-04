import { useCallback, useEffect, useState } from 'react'
import { Link } from 'react-router'
import { SituacaoCurriculo } from '../../components/Badges'
import { Alerta, Carregando, Vazio } from '../../components/Feedback'
import { api } from '../../services/api'
import { data } from '../../utils/format'

const VAZIO = { semestre: '', dataInicioMatricula: '', dataFimMatricula: '', copiarDisciplinasDe: '' }

export default function Curriculos() {
  const [curriculos, setCurriculos] = useState(null)
  const [form, setForm] = useState(VAZIO)
  const [editandoId, setEditandoId] = useState(null)
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')

  const carregar = useCallback(async () => {
    try {
      setCurriculos(await api.get('/curriculos'))
    } catch (e) {
      setErro(e.message)
    }
  }, [])

  useEffect(() => {
    carregar()
  }, [carregar])

  function limparMensagens() {
    setErro('')
    setSucesso('')
  }

  function cancelarEdicao() {
    setForm(VAZIO)
    setEditandoId(null)
  }

  async function salvar(evento) {
    evento.preventDefault()
    limparMensagens()
    const corpo = { ...form, copiarDisciplinasDe: form.copiarDisciplinasDe || null }
    try {
      if (editandoId) {
        await api.put(`/curriculos/${editandoId}`, corpo)
        setSucesso('Currículo atualizado.')
      } else {
        await api.post('/curriculos', corpo)
        setSucesso(`Currículo do semestre ${form.semestre} gerado.`)
      }
      cancelarEdicao()
      carregar()
    } catch (e) {
      setErro(e.message)
    }
  }

  async function encerrar(curriculo) {
    const confirmado = window.confirm(
      `Encerrar o período de matrículas do semestre ${curriculo.semestre}?\n\n` +
        'Disciplinas com pelo menos 3 alunos ficarão ativas; as demais serão canceladas. Essa ação não pode ser desfeita.',
    )
    if (!confirmado) return
    limparMensagens()
    try {
      const r = await api.post(`/curriculos/${curriculo.id}/encerramento`)
      setSucesso(
        `Matrículas de ${r.semestre} encerradas: ${r.disciplinasAtivas} disciplina(s) ativa(s), ` +
          `${r.disciplinasCanceladas} cancelada(s) e ${r.matriculasCanceladas} matrícula(s) cancelada(s).`,
      )
      carregar()
    } catch (e) {
      setErro(e.message)
    }
  }

  async function excluir(curriculo) {
    if (!window.confirm(`Excluir o currículo ${curriculo.semestre}?`)) return
    limparMensagens()
    try {
      await api.delete(`/curriculos/${curriculo.id}`)
      setSucesso('Currículo excluído.')
      carregar()
    } catch (e) {
      setErro(e.message)
    }
  }

  function editar(curriculo) {
    setEditandoId(curriculo.id)
    setForm({
      semestre: curriculo.semestre,
      dataInicioMatricula: curriculo.dataInicioMatricula,
      dataFimMatricula: curriculo.dataFimMatricula,
      copiarDisciplinasDe: '',
    })
  }

  return (
    <section>
      <div className="cabecalho-pagina">
        <h1>Currículos semestrais</h1>
        <p>Gere o currículo de cada semestre, defina o período de matrículas e encerre-o ao final.</p>
      </div>
      <Alerta aoFechar={() => setErro('')}>{erro}</Alerta>
      <Alerta tipo="sucesso" aoFechar={() => setSucesso('')}>{sucesso}</Alerta>

      <form className="cartao formulario" onSubmit={salvar}>
        <h2>{editandoId ? 'Editar currículo' : 'Gerar currículo do semestre'}</h2>
        <div className="grade-campos">
          <label className="campo">
            <span>Semestre</span>
            <input value={form.semestre} onChange={(e) => setForm({ ...form, semestre: e.target.value })} placeholder="2027/1" required />
          </label>
          <label className="campo">
            <span>Início das matrículas</span>
            <input type="date" value={form.dataInicioMatricula} onChange={(e) => setForm({ ...form, dataInicioMatricula: e.target.value })} required />
          </label>
          <label className="campo">
            <span>Fim das matrículas</span>
            <input type="date" value={form.dataFimMatricula} onChange={(e) => setForm({ ...form, dataFimMatricula: e.target.value })} required />
          </label>
          {!editandoId && (
            <label className="campo">
              <span>Copiar disciplinas de</span>
              <select value={form.copiarDisciplinasDe} onChange={(e) => setForm({ ...form, copiarDisciplinasDe: e.target.value })}>
                <option value="">Não copiar</option>
                {(curriculos ?? []).map((c) => <option key={c.id} value={c.id}>{c.semestre}</option>)}
              </select>
            </label>
          )}
        </div>
        <div className="acoes-formulario">
          <button type="submit" className="botao botao-primario">{editandoId ? 'Salvar alterações' : 'Gerar currículo'}</button>
          {editandoId && <button type="button" className="botao" onClick={cancelarEdicao}>Cancelar</button>}
        </div>
      </form>

      <div className="cartao">
        {!curriculos ? <Carregando /> : curriculos.length === 0 ? <Vazio>Nenhum currículo gerado.</Vazio> : (
          <table className="tabela">
            <thead>
              <tr><th>Semestre</th><th>Período de matrículas</th><th>Situação</th><th>Disciplinas</th><th className="col-acoes">Ações</th></tr>
            </thead>
            <tbody>
              {curriculos.map((c) => (
                <tr key={c.id}>
                  <td><strong>{c.semestre}</strong></td>
                  <td>{data(c.dataInicioMatricula)} a {data(c.dataFimMatricula)}</td>
                  <td><SituacaoCurriculo curriculo={c} /></td>
                  <td>{c.totalDisciplinas}</td>
                  <td className="col-acoes">
                    <Link className="botao botao-pequeno botao-primario" to={`/secretaria/curriculos/${c.id}`}>Disciplinas</Link>
                    {!c.matriculasEncerradas && (
                      <>
                        <button type="button" className="botao botao-pequeno" onClick={() => editar(c)}>Editar</button>
                        <button type="button" className="botao botao-pequeno botao-alerta" onClick={() => encerrar(c)}>Encerrar matrículas</button>
                      </>
                    )}
                    {c.totalDisciplinas === 0 && (
                      <button type="button" className="botao botao-pequeno botao-perigo" onClick={() => excluir(c)}>Excluir</button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </section>
  )
}
