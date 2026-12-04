import { Navigate } from 'react-router'
import { useAuth } from '../hooks/useAuth'
import { PAGINA_INICIAL } from '../utils/format'

/** Exige login e, se informado, um perfil específico. */
export function RotaProtegida({ perfil, children }) {
  const { usuario } = useAuth()
  if (!usuario) return <Navigate to="/login" replace />
  if (perfil && usuario.perfil !== perfil) return <Navigate to={PAGINA_INICIAL[usuario.perfil]} replace />
  return children
}

export function PaginaInicial() {
  const { usuario } = useAuth()
  return <Navigate to={usuario ? PAGINA_INICIAL[usuario.perfil] : '/login'} replace />
}
