export type CrestPattern = 'plain' | 'halves' | 'sash' | 'hoops'

const PATTERNS: CrestPattern[] = ['plain', 'halves', 'sash', 'hoops']

/** Shirt colours as [hue, chroma]. A fixed list keeps them easy to tell apart. */
const COLORS = [
  [190, 0.1], // teal
  [350, 0.18], // magenta
  [300, 0.19], // violet
  [120, 0.12], // olive
  [22, 0.19], // red
  [225, 0.12], // sky
  [50, 0.14], // burnt orange
  [152, 0.13], // green
  [262, 0.2], // blue
  [265, 0.03], // steel
]

// Any number works here. With this one, the four demo teams get four different crests.
const SEED = 187

/** The same name always gives the same number. */
function hash(text: string) {
  let value = SEED
  for (const char of text.toLowerCase()) {
    value = Math.imul(value ^ char.codePointAt(0)!, 0x01000193) >>> 0
  }
  // Mix the bits, otherwise similar names would get similar crests.
  value = Math.imul(value ^ (value >>> 15), 0x2c1b3c6d) >>> 0
  return (value ^ (value >>> 13)) >>> 0
}

export function initials(name: string) {
  const words = name.split(/\s+/).filter(Boolean)
  const letters =
    words.length > 1
      ? [Array.from(words[0])[0], Array.from(words[1])[0]]
      : Array.from(words[0] ?? '').slice(0, 2)
  return letters.join('').toUpperCase()
}

export function crestStyle(name: string) {
  const value = hash(name)
  const [hue, chroma] = COLORS[value % COLORS.length]
  return {
    pattern: PATTERNS[(value >>> 9) % PATTERNS.length],
    main: `oklch(0.54 ${chroma} ${hue})`,
    second: `oklch(0.34 ${chroma * 0.7} ${hue})`,
    edge: `oklch(0.8 ${chroma * 0.7} ${hue})`,
  }
}
