export function Alerta({ tipo = 'erro', children, aoFechar }) {
  if (!children) return null
  return (
    <div className={`alerta alerta-${tipo}`} role={tipo === 'erro' ? 'alert' : 'status'}>
      <span>{children}</span>
      {aoFechar && (
        <button type="button" className="alerta-fechar" onClick={aoFechar} aria-label="Fechar aviso">
          ×
        </button>
      )}
    </div>
  )
}

export function Carregando({ texto = 'Carregando...' }) {
  return <p className="carregando">{texto}</p>
}

export function Vazio({ children }) {
  return <p className="vazio">{children}</p>
}
