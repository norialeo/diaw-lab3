import { useCallback, useEffect, useMemo, useState } from 'react'
import { api, definirAoExpirarSessao, sessao } from '../services/api'
import { AuthContext } from './auth-context'

export function AuthProvider({ children }) {
  const [usuario, setUsuario] = useState(() => sessao.carregar()?.usuario ?? null)

  const sair = useCallback(() => {
    sessao.limpar()
    setUsuario(null)
  }, [])

  useEffect(() => {
    definirAoExpirarSessao(sair)
  }, [sair])

  const entrar = useCallback(async (login, senha) => {
    const resposta = await api.post('/auth/login', { login, senha })
    sessao.salvar({ token: resposta.token, expiraEm: resposta.expiraEm, usuario: resposta.usuario })
    setUsuario(resposta.usuario)
    return resposta.usuario
  }, [])

  const valor = useMemo(() => ({ usuario, entrar, sair }), [usuario, entrar, sair])

  return <AuthContext.Provider value={valor}>{children}</AuthContext.Provider>
}
