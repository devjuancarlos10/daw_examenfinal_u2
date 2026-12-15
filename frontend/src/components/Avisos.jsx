export default function Avisos({ avisos, onCerrar }) {
  return (
    <div className="avisos" aria-live="polite">
      {avisos.map((a) => (
        <div key={a.id} className={`aviso aviso--${a.tipo}`}>
          <span>{a.texto}</span>
          <button onClick={() => onCerrar(a.id)} aria-label="Cerrar aviso">×</button>
        </div>
      ))}
    </div>
  )
}
