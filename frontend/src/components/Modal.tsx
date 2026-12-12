import { type ReactNode, useLayoutEffect, useRef } from 'react'

interface Props {
  title: string
  onClose: () => void
  children: ReactNode
}

/** Uses the browser's own dialog: it keeps the focus inside and closes with Escape. */
export function Modal({ title, onClose, children }: Props) {
  const ref = useRef<HTMLDialogElement>(null)

  // A layout effect closes the dialog before React removes it.
  // Only then the browser gives the focus back to the button that opened it.
  useLayoutEffect(() => {
    const dialog = ref.current
    dialog?.showModal()
    return () => dialog?.close()
  }, [])

  return (
    <dialog
      ref={ref}
      aria-label={title}
      onCancel={(event) => {
        event.preventDefault()
        onClose()
      }}
      onMouseDown={(event) => {
        if (event.target === ref.current) onClose()
      }}
      className="m-auto w-[min(34rem,calc(100vw-1.5rem))] rounded-xl border border-rail bg-stand p-0 text-chalk shadow-2xl shadow-black"
    >
      {children}
    </dialog>
  )
}
