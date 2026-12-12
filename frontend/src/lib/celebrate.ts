import confetti from 'canvas-confetti'
import { crestStyle } from './crest'

/** Two bursts from the lower corners, in the colours of the app and of the champion. */
export function celebrate(team: string) {
  const shared = {
    particleCount: 90,
    spread: 70,
    startVelocity: 58,
    colors: ['#ffc83d', '#ffffff', toHex(crestStyle(team).edge)],
    disableForReducedMotion: true,
  }
  confetti({ ...shared, angle: 60, origin: { x: 0, y: 0.75 } })
  confetti({ ...shared, angle: 120, origin: { x: 1, y: 0.75 } })
}

/** The confetti library only understands hex colours, so a 1 pixel canvas converts it. */
function toHex(color: string) {
  const canvas = document.createElement('canvas')
  canvas.width = 1
  canvas.height = 1
  const context = canvas.getContext('2d')
  if (!context) return '#ffffff'
  context.fillStyle = color
  context.fillRect(0, 0, 1, 1)
  const [red, green, blue] = context.getImageData(0, 0, 1, 1).data
  return `#${[red, green, blue].map((part) => part.toString(16).padStart(2, '0')).join('')}`
}
