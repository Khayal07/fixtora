import { Button } from './Button'
import { Modal } from './Modal'

interface Props {
  title: string
  text: string
  action: string
  onConfirm: () => void
  onClose: () => void
}

export function ConfirmDialog({ title, text, action, onConfirm, onClose }: Props) {
  return (
    <Modal title={title} onClose={onClose}>
      <div className="p-6">
        <h2 className="text-3xl font-extrabold">{title}</h2>
        <p className="mt-3 text-haze">{text}</p>
        <div className="mt-6 flex justify-end gap-3">
          <Button onClick={onClose}>Keep results</Button>
          <Button look="danger" onClick={onConfirm}>
            {action}
          </Button>
        </div>
      </div>
    </Modal>
  )
}
