import { animate, useReducedMotion } from 'motion/react'
import { useEffect, useRef, useState } from 'react'

interface Props {
  value: number
  format?: (value: number) => string
}

/** A number that counts from its old value to the new one. */
export function CountUp({ value, format = String }: Props) {
  const [shown, setShown] = useState(value)
  const shownRef = useRef(value)
  const reduceMotion = useReducedMotion()

  useEffect(() => {
    if (reduceMotion) {
      shownRef.current = value
      setShown(value)
      return
    }
    const controls = animate(shownRef.current, value, {
      duration: 0.7,
      ease: 'easeOut',
      onUpdate: (current) => {
        shownRef.current = Math.round(current)
        setShown(shownRef.current)
      },
    })
    return () => controls.stop()
  }, [value, reduceMotion])

  return <>{format(shown)}</>
}
