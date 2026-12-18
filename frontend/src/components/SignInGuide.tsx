import { useEffect, useRef, useState } from "react";

/*
 * Bottom of the sign-in page: how to use ZeroRisk, in three steps.
 * The boxes rise in slowly, one after another, the first time they are scrolled into view.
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

const BOX_INTERVAL_MS = 600; // wait between one box starting to appear and the next

// Kept outside the component so the boxes animate once per page load: a reload plays it again,
// coming back to this page inside the app does not.
let alreadyPlayed = false;

export function SignInGuide() {
  const steps = useRef<HTMLOListElement>(null);
  const [animate] = useState(!alreadyPlayed);
  const [inView, setInView] = useState(false);

  useEffect(() => {
    if (!animate || !steps.current) return;
    const observer = new IntersectionObserver(
      ([entry]) => {
        if (!entry.isIntersecting) return;
        alreadyPlayed = true;
        setInView(true);
        observer.disconnect();
      },
      { threshold: 0.25 },
    );
    observer.observe(steps.current);
    return () => observer.disconnect();
  }, [animate]);

  // Hidden until scrolled to, then animated. People who prefer reduced motion just see the boxes.
  const revealClass = !animate ? "" : inView ? "animate-box-rise motion-reduce:animate-none" : "opacity-0 motion-reduce:opacity-100";

  return (
    <section className="relative z-10 border-t border-line px-4 py-14 sm:px-8 lg:px-10 xl:px-20" aria-labelledby="guide-heading">
      <div className="max-w-[1600px]">
        <h2 id="guide-heading" className="mb-10 text-2xl font-semibold tracking-tight text-ink">
          How ZeroRisk works
        </h2>

        {/* Steps */}
        <p className={SECTION_LABEL_CLASS}>Getting started</p>
        <ol ref={steps} className="grid gap-4 md:grid-cols-3">
          {STEPS.map((step, index) => (
            <li key={step.title} className={`${BOX_CLASS} ${revealClass}`} style={{ animationDelay: `${index * BOX_INTERVAL_MS}ms` }}>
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
