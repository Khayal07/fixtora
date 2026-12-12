import { VIEWS, type ViewId } from '../hooks/useView'

const SPORTS = [
  { id: 'football', label: 'Football' },
  { id: 'basketball', label: 'Basketball' },
]

interface Props {
  view: ViewId
  ruleName: string
  onRule: (rule: string) => void
  onReset: () => void
}

export function Header({ view, ruleName, onRule, onReset }: Props) {
  return (
    <header className="border-b border-rail bg-night/70">
      <div className="mx-auto flex max-w-7xl flex-wrap items-center gap-x-2 gap-y-1 px-4 pt-3 sm:px-6 lg:gap-x-8 lg:py-0">
        <a href="#teams" className="flex items-center gap-2 font-display text-2xl font-black tracking-normal uppercase sm:gap-2.5 sm:text-3xl">
          <img src="/favicon.svg" alt="" className="size-7 sm:size-8" />
          Fixtora
        </a>

        <nav
          aria-label="Views"
          className="order-last flex w-full overflow-x-auto lg:order-none lg:w-auto lg:flex-1"
        >
          {VIEWS.map((item) => (
            <a
              key={item.id}
              href={`#${item.id}`}
              aria-current={view === item.id ? 'page' : undefined}
              className="border-y-3 border-transparent px-3 py-2.5 font-semibold whitespace-nowrap text-haze transition-colors hover:text-chalk aria-[current=page]:border-b-flood aria-[current=page]:text-chalk lg:py-4.5"
            >
              {item.label}
            </a>
          ))}
        </nav>

        <div className="ml-auto flex items-center gap-1 sm:gap-2">
          <div role="group" aria-label="Scoring rule" className="flex rounded-md border border-rail bg-stand p-0.5">
            {SPORTS.map((sport) => (
              <button
                key={sport.id}
                type="button"
                aria-pressed={ruleName === sport.label}
                onClick={() => onRule(sport.id)}
                className="rounded-[5px] px-2 py-2 text-sm font-semibold text-haze transition-colors hover:text-chalk aria-pressed:bg-chalk aria-pressed:text-night sm:px-3"
              >
                {sport.label}
              </button>
            ))}
          </div>
          <button
            type="button"
            onClick={onReset}
            className="rounded-md px-2 py-2 text-sm font-semibold text-haze hover:text-chalk"
          >
            Reset
          </button>
        </div>
      </div>
    </header>
  )
}
