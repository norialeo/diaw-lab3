import { useState } from 'react'
import { Navigate, useNavigate } from 'react-router'
import { Alerta } from '../components/Feedback'
import { useAuth } from '../hooks/useAuth'
import { PAGINA_INICIAL } from '../utils/format'

export default function Login() {
  const { usuario, entrar } = useAuth()
  const navegar = useNavigate()
  const [login, setLogin] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState('')
  const [enviando, setEnviando] = useState(false)

  if (usuario) return <Navigate to={PAGINA_INICIAL[usuario.perfil]} replace />

  async function enviar(evento) {
    evento.preventDefault()
    setErro('')
    setEnviando(true)
    try {
      const autenticado = await entrar(login, senha)
      navegar(PAGINA_INICIAL[autenticado.perfil], { replace: true })
    } catch (e) {
      setErro(e.message)
    } finally {
      setEnviando(false)
    }
  }

  return (
    <div className="login-pagina">
      <form className="login-cartao" onSubmit={enviar} noValidate>
        <img src="/logo.svg" alt="Logo do Sistema de Matrículas" width="72" height="72" />
        <h1>Sistema de Matrículas</h1>
        <p className="login-subtitulo">Entre com seu usuário e senha</p>
        <Alerta>{erro}</Alerta>
        <label className="campo">
          <span>Usuário</span>
          <input value={login} onChange={(e) => setLogin(e.target.value)} autoComplete="username" autoFocus required />
        </label>
        <label className="campo">
          <span>Senha</span>
          <input type="password" value={senha} onChange={(e) => setSenha(e.target.value)} autoComplete="current-password" required />
        </label>
        <button type="submit" className="botao botao-primario botao-largo" disabled={enviando || !login || !senha}>
          {enviando ? 'Entrando...' : 'Entrar'}
        </button>
        <p className="login-rodape">Acesso para alunos, professores e secretaria.</p>
      </form>
    </div>
  )
}
