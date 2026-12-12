import { motion } from 'motion/react'

/** Four floodlights that switch on one after another while we wait for the server. */
export function WakingUp({ visible }: { visible: boolean }) {
  return (
    <main className="grid min-h-dvh place-items-center p-6">
      <div role="status" className="text-center">
        {visible && (
          <>
            <div className="mb-8 flex justify-center gap-3" aria-hidden="true">
              {[0, 1, 2, 3].map((lamp) => (
                <motion.span
                  key={lamp}
                  className="size-5 rounded-full bg-flood"
                  animate={{ opacity: [0.15, 1, 1, 0.15] }}
                  transition={{ duration: 2.4, repeat: Infinity, delay: lamp * 0.25 }}
                />
              ))}
            </div>
            <h1 className="text-4xl font-black sm:text-5xl">Waking up the server...</h1>
            <p className="mx-auto mt-4 max-w-sm text-haze">
              It sleeps when nobody is playing. This can take up to a minute, and the page opens by itself.
            </p>
          </>
        )}
      </div>
    </main>
  )
}
