import { useEffect, useState } from 'react'
import { Alerta, Carregando, Vazio } from '../../components/Feedback'
import { api } from '../../services/api'
import { dataHora, moeda } from '../../utils/format'

export default function Cobrancas() {
  const [notificacoes, setNotificacoes] = useState(null)
  const [erro, setErro] = useState('')

  useEffect(() => {
    api.get('/aluno/cobrancas').then(setNotificacoes).catch((e) => setErro(e.message))
  }, [])

  const totais = {}
  for (const n of notificacoes ?? []) {
    const sinal = n.tipo === 'COBRANCA' ? 1 : -1
    totais[n.semestre] = (totais[n.semestre] ?? 0) + sinal * Number(n.valor)
  }

  return (
    <section>
      <div className="cabecalho-pagina">
        <h1>Cobranças</h1>
        <p>Notificações enviadas ao sistema de cobranças a cada matrícula (cobrança) e cancelamento (estorno).</p>
      </div>
      <Alerta>{erro}</Alerta>
      {!notificacoes ? (!erro && <Carregando />) : (
        <>
          {Object.keys(totais).length > 0 && (
            <div className="resumo">
              {Object.entries(totais).sort(([a], [b]) => b.localeCompare(a)).map(([semestre, total]) => (
                <div className="resumo-item" key={semestre}>
                  <small>Total a pagar · {semestre}</small>
                  <strong className="resumo-numero">{moeda(total)}</strong>
                </div>
              ))}
            </div>
          )}
          <div className="cartao">
            {notificacoes.length === 0 ? <Vazio>Nenhuma notificação de cobrança.</Vazio> : (
              <table className="tabela">
                <thead>
                  <tr><th>Data</th><th>Semestre</th><th>Disciplina</th><th>Tipo</th><th className="col-valor">Valor</th></tr>
                </thead>
                <tbody>
                  {notificacoes.map((n) => (
                    <tr key={n.id}>
                      <td>{dataHora(n.dataHora)}</td>
                      <td>{n.semestre}</td>
                      <td>{n.disciplinaNome}</td>
                      <td>
                        {n.tipo === 'COBRANCA'
                          ? <span className="badge badge-info">Cobrança</span>
                          : <span className="badge badge-alerta">Estorno</span>}
                      </td>
                      <td className={`col-valor ${n.tipo === 'ESTORNO' ? 'valor-negativo' : ''}`}>
                        {n.tipo === 'ESTORNO' ? '− ' : ''}{moeda(n.valor)}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
        </>
      )}
    </section>
  )
}
