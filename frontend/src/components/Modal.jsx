import { useEffect } from 'react'

export default function Modal({ titulo, onCerrar, children, ancho = 'normal' }) {
  useEffect(() => {
    const alPresionar = (e) => e.key === 'Escape' && onCerrar()
    document.addEventListener('keydown', alPresionar)
    document.body.style.overflow = 'hidden'
    return () => {
      document.removeEventListener('keydown', alPresionar)
      document.body.style.overflow = ''
    }
  }, [onCerrar])

  return (
    <div className="modal" onMouseDown={(e) => e.target === e.currentTarget && onCerrar()}>
      <div className={`modal__caja modal__caja--${ancho}`} role="dialog" aria-modal="true" aria-label={titulo}>
        <div className="modal__cabecera">
          <h2>{titulo}</h2>
          <button className="modal__cerrar" onClick={onCerrar} aria-label="Cerrar">×</button>
        </div>
        {children}
      </div>
    </div>
  )
}
