import { useCallback, useEffect, useState } from 'react'
import { Alerta, Carregando, Vazio } from '../../components/Feedback'
import { api } from '../../services/api'

const VAZIO = { nome: '', login: '', senha: '' }

export default function Professores() {
  const [professores, setProfessores] = useState(null)
  const [form, setForm] = useState(VAZIO)
  const [editandoId, setEditandoId] = useState(null)
  const [erro, setErro] = useState('')
  const [sucesso, setSucesso] = useState('')

  const carregar = useCallback(async () => {
    try {
      setProfessores(await api.get('/professores'))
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
      if (editandoId) await api.put(`/professores/${editandoId}`, form)
      else await api.post('/professores', form)
      setSucesso(editandoId ? 'Professor atualizado.' : 'Professor cadastrado.')
      cancelarEdicao()
      carregar()
    } catch (e) {
      setErro(e.message)
    }
  }

  async function excluir(professor) {
    if (!window.confirm(`Excluir o professor ${professor.nome}?`)) return
    setErro('')
    setSucesso('')
    try {
      await api.delete(`/professores/${professor.id}`)
      setSucesso('Professor excluído.')
      carregar()
    } catch (e) {
      setErro(e.message)
    }
  }

  return (
    <section>
      <div className="cabecalho-pagina">
        <h1>Professores</h1>
        <p>Professores acessam o sistema com login e senha para consultar os alunos de suas disciplinas.</p>
      </div>
      <Alerta aoFechar={() => setErro('')}>{erro}</Alerta>
      <Alerta tipo="sucesso" aoFechar={() => setSucesso('')}>{sucesso}</Alerta>

      <form className="cartao formulario" onSubmit={salvar}>
        <h2>{editandoId ? 'Editar professor' : 'Novo professor'}</h2>
        <div className="grade-campos">
          <label className="campo campo-largo">
            <span>Nome</span>
            <input value={form.nome} onChange={(e) => setForm({ ...form, nome: e.target.value })} required />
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
          <button type="submit" className="botao botao-primario">{editandoId ? 'Salvar alterações' : 'Cadastrar professor'}</button>
          {editandoId && <button type="button" className="botao" onClick={cancelarEdicao}>Cancelar</button>}
        </div>
      </form>

      <div className="cartao">
        {!professores ? <Carregando /> : professores.length === 0 ? <Vazio>Nenhum professor cadastrado.</Vazio> : (
          <table className="tabela">
            <thead>
              <tr><th>Nome</th><th>Login</th><th className="col-acoes">Ações</th></tr>
            </thead>
            <tbody>
              {professores.map((professor) => (
                <tr key={professor.id}>
                  <td><strong>{professor.nome}</strong></td>
                  <td>{professor.login}</td>
                  <td className="col-acoes">
                    <button type="button" className="botao botao-pequeno" onClick={() => { setEditandoId(professor.id); setForm({ nome: professor.nome, login: professor.login, senha: '' }) }}>Editar</button>
                    <button type="button" className="botao botao-pequeno botao-perigo" onClick={() => excluir(professor)}>Excluir</button>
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
