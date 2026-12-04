import { useCallback, useEffect, useState } from 'react'
import { Alerta, Carregando, Vazio } from '../../components/Feedback'
import { api } from '../../services/api'

const VAZIO = { nome: '', creditos: '' }

export default function Cursos() {
  const [cursos, setCursos] = useState(null)
  const [form, setForm] = useState(VAZIO)
  const [editandoId, setEditandoId] = useState(null)
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')

  const carregar = useCallback(async () => {
    try {
      setCursos(await api.get('/cursos'))
    } catch (e) {
      setErro(e.message)
    }
  }, [])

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
    const corpo = { nome: form.nome, creditos: form.creditos === '' ? null : Number(form.creditos) }
    try {
      if (editandoId) await api.put(`/cursos/${editandoId}`, corpo)
      else await api.post('/cursos', corpo)
      setSucesso(editandoId ? 'Curso atualizado.' : 'Curso cadastrado.')
      cancelarEdicao()
      carregar()
    } catch (e) {
      setErro(e.message)
    }
  }

  async function excluir(curso) {
    if (!window.confirm(`Excluir o curso "${curso.nome}"?`)) return
    setErro('')
    setSucesso('')
    try {
      await api.delete(`/cursos/${curso.id}`)
      setSucesso('Curso excluído.')
      carregar()
    } catch (e) {
      setErro(e.message)
    }
  }

  return (
    <section>
      <div className="cabecalho-pagina">
        <h1>Cursos</h1>
        <p>Cada curso tem um nome, um número de créditos e é constituído por diversas disciplinas.</p>
      </div>
      <Alerta aoFechar={() => setErro('')}>{erro}</Alerta>
      <Alerta tipo="sucesso" aoFechar={() => setSucesso('')}>{sucesso}</Alerta>

      <form className="cartao formulario" onSubmit={salvar}>
        <h2>{editandoId ? 'Editar curso' : 'Novo curso'}</h2>
        <div className="grade-campos">
          <label className="campo campo-largo">
            <span>Nome</span>
            <input value={form.nome} onChange={(e) => setForm({ ...form, nome: e.target.value })} required />
          </label>
          <label className="campo">
            <span>Créditos</span>
            <input type="number" min="1" value={form.creditos} onChange={(e) => setForm({ ...form, creditos: e.target.value })} required />
          </label>
        </div>
        <div className="acoes-formulario">
          <button type="submit" className="botao botao-primario">{editandoId ? 'Salvar alterações' : 'Cadastrar curso'}</button>
          {editandoId && <button type="button" className="botao" onClick={cancelarEdicao}>Cancelar</button>}
        </div>
      </form>

      <div className="cartao">
        {!cursos ? <Carregando /> : cursos.length === 0 ? <Vazio>Nenhum curso cadastrado.</Vazio> : (
          <table className="tabela">
            <thead>
              <tr><th>Nome</th><th>Créditos</th><th>Disciplinas</th><th className="col-acoes">Ações</th></tr>
            </thead>
            <tbody>
              {cursos.map((curso) => (
                <tr key={curso.id}>
                  <td><strong>{curso.nome}</strong></td>
                  <td>{curso.creditos}</td>
                  <td>
                    {curso.disciplinas.length === 0 ? <span className="texto-suave">Nenhuma</span> : (
                      <ul className="lista-compacta">{curso.disciplinas.map((d) => <li key={d}>{d}</li>)}</ul>
                    )}
                  </td>
                  <td className="col-acoes">
                    <button type="button" className="botao botao-pequeno" onClick={() => { setEditandoId(curso.id); setForm({ nome: curso.nome, creditos: String(curso.creditos) }) }}>Editar</button>
                    <button type="button" className="botao botao-pequeno botao-perigo" onClick={() => excluir(curso)}>Excluir</button>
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
