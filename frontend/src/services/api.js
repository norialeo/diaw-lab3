// Cliente HTTP da API do Sistema de Matrículas.
const BASE_URL = (import.meta.env.VITE_API_URL ?? '/api').replace(/\/$/, '')
const CHAVE_SESSAO = 'sistema-matriculas.sessao'

export class ApiError extends Error {
  constructor(status, message, erros) {
    super(message)
    this.status = status
    this.erros = erros ?? {}
  }
}

let aoExpirarSessao = null

export function definirAoExpirarSessao(callback) {
  aoExpirarSessao = callback
}

export const sessao = {
  carregar() {
    try {
      const dados = JSON.parse(localStorage.getItem(CHAVE_SESSAO))
      if (!dados?.token || new Date(dados.expiraEm) <= new Date()) {
        localStorage.removeItem(CHAVE_SESSAO)
        return null
      }
      return dados
    } catch {
      return null
    }
  },
  salvar(dados) {
    localStorage.setItem(CHAVE_SESSAO, JSON.stringify(dados))
  },
  limpar() {
    localStorage.removeItem(CHAVE_SESSAO)
  },
}

function lerJson(texto) {
  try {
    return JSON.parse(texto)
  } catch {
    return null
  }
}

async function requisicao(caminho, { method = 'GET', body } = {}) {
  const token = sessao.carregar()?.token
  const headers = { Accept: 'application/json' }
  if (token) headers.Authorization = `Bearer ${token}`
  if (body !== undefined) headers['Content-Type'] = 'application/json'

  let resposta
  try {
    resposta = await fetch(BASE_URL + caminho, {
      method,
      headers,
      body: body !== undefined ? JSON.stringify(body) : undefined,
    })
  } catch {
    throw new ApiError(0, 'Não foi possível conectar ao servidor. Verifique se o back-end está em execução.')
  }

  if (resposta.status === 204) return null
  const texto = await resposta.text()
  const dados = texto ? lerJson(texto) : null

  if (!resposta.ok) {
    if (resposta.status === 401 && token) {
      aoExpirarSessao?.()
    }
    const padrao = {
      401: 'Sua sessão expirou. Entre novamente.',
      403: 'Você não tem permissão para esta ação.',
      404: 'Registro não encontrado.',
    }
    const mensagem = dados?.detail ?? padrao[resposta.status] ?? 'Ocorreu um erro inesperado. Tente novamente.'
    throw new ApiError(resposta.status, mensagem, dados?.erros)
  }
  return dados
}

export const api = {
  get: (caminho) => requisicao(caminho),
  post: (caminho, body) => requisicao(caminho, { method: 'POST', body }),
  put: (caminho, body) => requisicao(caminho, { method: 'PUT', body }),
  delete: (caminho) => requisicao(caminho, { method: 'DELETE' }),
}
