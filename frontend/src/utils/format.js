const moedaBR = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })

export function moeda(valor) {
  return valor == null ? '—' : moedaBR.format(Number(valor))
}

/** "2026-12-03" -> "03/12/2026" (sem conversão de fuso). */
export function data(iso) {
  if (!iso) return '—'
  const [ano, mes, dia] = iso.slice(0, 10).split('-')
  return `${dia}/${mes}/${ano}`
}

/** "2026-12-03T14:05:00" -> "03/12/2026 14:05". */
export function dataHora(iso) {
  if (!iso) return '—'
  return `${data(iso)} ${iso.slice(11, 16)}`
}

export function hojeIso() {
  const agora = new Date()
  const local = new Date(agora.getTime() - agora.getTimezoneOffset() * 60000)
  return local.toISOString().slice(0, 10)
}

export const PERFIS = {
  SECRETARIA: 'Secretaria',
  PROFESSOR: 'Professor',
  ALUNO: 'Aluno',
}

export const TIPOS_MATRICULA = {
  OBRIGATORIA: 'Obrigatória (1ª opção)',
  OPTATIVA: 'Optativa (alternativa)',
}

export const LIMITES_MATRICULA = { OBRIGATORIA: 4, OPTATIVA: 2 }

export const PAGINA_INICIAL = {
  SECRETARIA: '/secretaria/curriculos',
  ALUNO: '/aluno/matricula',
  PROFESSOR: '/professor/disciplinas',
}
