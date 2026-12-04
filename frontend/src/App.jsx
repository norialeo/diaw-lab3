import { Navigate, Route, Routes } from 'react-router'
import Layout from './components/Layout'
import { PaginaInicial, RotaProtegida } from './components/RotaProtegida'
import Login from './pages/Login'
import Cursos from './pages/secretaria/Cursos'
import Professores from './pages/secretaria/Professores'
import Alunos from './pages/secretaria/Alunos'
import Curriculos from './pages/secretaria/Curriculos'
import DisciplinasCurriculo from './pages/secretaria/DisciplinasCurriculo'
import Matricula from './pages/aluno/Matricula'
import Cobrancas from './pages/aluno/Cobrancas'
import MinhasDisciplinas from './pages/professor/MinhasDisciplinas'

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route
        element={
          <RotaProtegida>
            <Layout />
          </RotaProtegida>
        }
      >
        <Route index element={<PaginaInicial />} />
        <Route path="secretaria/curriculos" element={<RotaProtegida perfil="SECRETARIA"><Curriculos /></RotaProtegida>} />
        <Route path="secretaria/curriculos/:id" element={<RotaProtegida perfil="SECRETARIA"><DisciplinasCurriculo /></RotaProtegida>} />
        <Route path="secretaria/cursos" element={<RotaProtegida perfil="SECRETARIA"><Cursos /></RotaProtegida>} />
        <Route path="secretaria/professores" element={<RotaProtegida perfil="SECRETARIA"><Professores /></RotaProtegida>} />
        <Route path="secretaria/alunos" element={<RotaProtegida perfil="SECRETARIA"><Alunos /></RotaProtegida>} />
        <Route path="aluno/matricula" element={<RotaProtegida perfil="ALUNO"><Matricula /></RotaProtegida>} />
        <Route path="aluno/cobrancas" element={<RotaProtegida perfil="ALUNO"><Cobrancas /></RotaProtegida>} />
        <Route path="professor/disciplinas" element={<RotaProtegida perfil="PROFESSOR"><MinhasDisciplinas /></RotaProtegida>} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  )
}
