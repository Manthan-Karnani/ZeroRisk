/** A grey pulsing bar that stands in for text while data loads. Size it with className (e.g. "h-4 w-24"). */
export function Skeleton({ className = "" }: { className?: string }) {
  return <span aria-hidden="true" className={`block animate-pulse rounded-md bg-surface-active motion-reduce:animate-none ${className}`} />;
}
