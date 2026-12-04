import { useCallback, useEffect, useState } from 'react'
import { Alerta, Carregando, Vazio } from '../../components/Feedback'
import { api } from '../../services/api'

const VAZIO = { nome: '', matricula: '', cursoId: '', login: '', senha: '' }

export default function Alunos() {
  const [alunos, setAlunos] = useState(null)
  const [cursos, setCursos] = useState([])
  const [form, setForm] = useState(VAZIO)
  const [editandoId, setEditandoId] = useState(null)
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')

  const carregar = useCallback(async () => {
    try {
      const [listaAlunos, listaCursos] = await Promise.all([api.get('/alunos'), api.get('/cursos')])
      setAlunos(listaAlunos)
      setCursos(listaCursos)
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
    try {
      if (editandoId) await api.put(`/alunos/${editandoId}`, form)
      else await api.post('/alunos', form)
      setSucesso(editandoId ? 'Aluno atualizado.' : 'Aluno cadastrado.')
      cancelarEdicao()
      carregar()
    } catch (e) {
      setErro(e.message)
    }
  }

  async function excluir(aluno) {
    if (!window.confirm(`Excluir o aluno ${aluno.nome}?`)) return
    setErro('')
    setSucesso('')
    try {
      await api.delete(`/alunos/${aluno.id}`)
      setSucesso('Aluno excluído.')
      carregar()
    } catch (e) {
      setErro(e.message)
    }
  }

  function editar(aluno) {
    setEditandoId(aluno.id)
    setForm({ nome: aluno.nome, matricula: aluno.matricula, cursoId: aluno.cursoId, login: aluno.login, senha: '' })
  }

  return (
    <section>
      <div className="cabecalho-pagina">
        <h1>Alunos</h1>
        <p>Alunos acessam o sistema com login e senha para se matricular nas disciplinas.</p>
      </div>
      <Alerta aoFechar={() => setErro('')}>{erro}</Alerta>
      <Alerta tipo="sucesso" aoFechar={() => setSucesso('')}>{sucesso}</Alerta>

      <form className="cartao formulario" onSubmit={salvar}>
        <h2>{editandoId ? 'Editar aluno' : 'Novo aluno'}</h2>
        <div className="grade-campos">
          <label className="campo campo-largo">
            <span>Nome</span>
            <input value={form.nome} onChange={(e) => setForm({ ...form, nome: e.target.value })} required />
          </label>
          <label className="campo">
            <span>Nº de matrícula</span>
            <input value={form.matricula} onChange={(e) => setForm({ ...form, matricula: e.target.value })} required />
          </label>
          <label className="campo">
            <span>Curso</span>
            <select value={form.cursoId} onChange={(e) => setForm({ ...form, cursoId: e.target.value })} required>
              <option value="">Selecione...</option>
              {cursos.map((curso) => <option key={curso.id} value={curso.id}>{curso.nome}</option>)}
            </select>
          </label>
          <label className="campo">
            <span>Login</span>
            <input value={form.login} onChange={(e) => setForm({ ...form, login: e.target.value })} autoComplete="off" required />
          </label>
          <label className="campo">
            <span>Senha</span>
            <input type="password" value={form.senha} onChange={(e) => setForm({ ...form, senha: e.target.value })}
              placeholder={editandoId ? 'Em branco mantém a atual' : 'Mínimo de 6 caracteres'} autoComplete="new-password" />
          </label>
        </div>
        <div className="acoes-formulario">
          <button type="submit" className="botao botao-primario">{editandoId ? 'Salvar alterações' : 'Cadastrar aluno'}</button>
          {editandoId && <button type="button" className="botao" onClick={cancelarEdicao}>Cancelar</button>}
        </div>
      </form>

      <div className="cartao">
        {!alunos ? <Carregando /> : alunos.length === 0 ? <Vazio>Nenhum aluno cadastrado.</Vazio> : (
          <table className="tabela">
            <thead>
              <tr><th>Matrícula</th><th>Nome</th><th>Curso</th><th>Login</th><th className="col-acoes">Ações</th></tr>
            </thead>
            <tbody>
              {alunos.map((aluno) => (
                <tr key={aluno.id}>
                  <td>{aluno.matricula}</td>
                  <td><strong>{aluno.nome}</strong></td>
                  <td>{aluno.cursoNome ?? '—'}</td>
                  <td>{aluno.login}</td>
                  <td className="col-acoes">
                    <button type="button" className="botao botao-pequeno" onClick={() => editar(aluno)}>Editar</button>
                    <button type="button" className="botao botao-pequeno botao-perigo" onClick={() => excluir(aluno)}>Excluir</button>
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
