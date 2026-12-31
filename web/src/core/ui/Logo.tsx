export function Logo() {
  return (
    <span className="inline-flex items-center gap-2 font-heading text-title font-semibold">
      <LogoSymbol />
      MenuLabs
    </span>
  )
}

export function LogoSymbol() {
  return (
    <svg viewBox="0 0 64 64" aria-hidden="true" className="size-[30px] flex-none" strokeWidth="4" strokeLinejoin="round">
      <path d="M8 10L32 26V46L20 38V56L8 51Z" className="fill-action-background stroke-action-background" />
      <path
        d="M56 10L32 26V46L44 38V56L56 51Z"
        className="fill-[#2ba05c] stroke-[#2ba05c] dark:fill-selected-text dark:stroke-selected-text"
      />
    </svg>
  )
}
