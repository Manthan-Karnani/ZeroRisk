/*
 * Bottom of the sign-in page: how to use ZeroRisk, in three steps.
 * Plain boxes, no animations, in the same terminal style as the rest of the page.
 */

const STEPS = [
  {
    title: "Create an account",
    text: "Pick a username and password. You start with ZR 1,00,000 of dummy cash.",
  },
  {
    title: "Find a stock and trade",
    text: "Search an NSE symbol like RELIANCE or TCS on the Market page, then buy or sell.",
  },
  {
    title: "Track your portfolio",
    text: "See every holding, its current value and your net profit or loss in one place.",
  },
] as const;

const SECTION_LABEL_CLASS = "mb-4 font-mono text-[11px] tracking-widest text-ink-muted uppercase";
const BOX_CLASS = "rounded-xl border border-line bg-surface/90 p-5 transition-colors hover:border-line-strong";

export function SignInGuide() {
  return (
    <section className="relative z-10 border-t border-line px-4 py-14 sm:px-8 lg:px-10 xl:px-20" aria-labelledby="guide-heading">
      <div className="max-w-[1600px]">
        <h2 id="guide-heading" className="mb-10 text-2xl font-semibold tracking-tight text-ink">
          How ZeroRisk works
        </h2>

        {/* Steps */}
        <p className={SECTION_LABEL_CLASS}>Getting started</p>
        <ol className="grid gap-4 md:grid-cols-3">
          {STEPS.map((step, index) => (
            <li key={step.title} className={BOX_CLASS}>
              <span className="font-mono text-xs text-brand">{String(index + 1).padStart(2, "0")}</span>
              <h3 className="mt-3 text-sm font-semibold text-ink">{step.title}</h3>
              <p className="mt-1.5 text-sm leading-relaxed text-ink-secondary">{step.text}</p>
            </li>
          ))}
        </ol>
      </div>
    </section>
  );
}
