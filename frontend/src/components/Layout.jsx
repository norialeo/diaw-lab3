import { NavLink, Outlet, useNavigate } from 'react-router'
import { useAuth } from '../hooks/useAuth'
import { PERFIS } from '../utils/format'

const MENUS = {
  SECRETARIA: [
    { para: '/secretaria/curriculos', texto: 'Currículos' },
    { para: '/secretaria/cursos', texto: 'Cursos' },
    { para: '/secretaria/professores', texto: 'Professores' },
    { para: '/secretaria/alunos', texto: 'Alunos' },
  ],
  ALUNO: [
    { para: '/aluno/matricula', texto: 'Matrícula' },
    { para: '/aluno/cobrancas', texto: 'Cobranças' },
  ],
  PROFESSOR: [{ para: '/professor/disciplinas', texto: 'Minhas disciplinas' }],
}

export default function Layout() {
  const { usuario, sair } = useAuth()
  const navegar = useNavigate()

  function encerrarSessao() {
    sair()
    navegar('/login', { replace: true })
  }

  return (
    <div className="app">
      <header className="topo">
        <div className="topo-conteudo">
          <div className="marca">
            <img src="/logo.svg" alt="" width="36" height="36" />
            <span>Sistema de Matrículas</span>
          </div>
          <nav className="menu" aria-label="Menu principal">
            {MENUS[usuario.perfil].map((item) => (
              <NavLink key={item.para} to={item.para} className={({ isActive }) => (isActive ? 'ativo' : undefined)}>
                {item.texto}
              </NavLink>
            ))}
          </nav>
          <div className="usuario">
            <div className="usuario-dados">
              <strong>{usuario.nome}</strong>
              <small>{PERFIS[usuario.perfil]}</small>
            </div>
            <button type="button" className="botao botao-claro" onClick={encerrarSessao}>
              Sair
            </button>
          </div>
        </div>
      </header>
      <main className="conteudo">
        <Outlet />
      </main>
    </div>
  )
}
