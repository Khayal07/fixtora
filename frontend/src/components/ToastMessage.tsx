import { AnimatePresence, motion } from 'motion/react'
import type { Toast } from '../types'

/** One error message. The text usually comes from a Java exception. */
export function ToastMessage({ toast }: { toast: Toast | null }) {
  return (
    <div role="alert" className="pointer-events-none fixed inset-x-4 top-4 z-50 grid justify-items-center">
      <AnimatePresence>
        {toast && (
          <motion.p
            key={toast.id}
            initial={{ opacity: 0, y: -16 }}
            animate={{ opacity: 1, y: 0 }}
            exit={{ opacity: 0 }}
            transition={{ duration: 0.2 }}
            className="col-start-1 row-start-1 max-w-md rounded-md border border-loss bg-[#2a1020] px-4 py-3 font-medium shadow-2xl shadow-black/60"
          >
            {toast.message}
          </motion.p>
        )}
      </AnimatePresence>
    </div>
  )
}
