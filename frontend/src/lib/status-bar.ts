/*
 * Bottom status bar: live IST clock and NSE market session status.
 * NSE equity session: Monday to Friday, 09:15 to 15:30 IST.
 * Exchange holidays are not taken into account yet.
 */

const istParts = new Intl.DateTimeFormat("en-GB", {
  timeZone: "Asia/Kolkata",
  weekday: "short",
  hour: "2-digit",
  minute: "2-digit",
  second: "2-digit",
  hour12: false,
});

function nowInIst(): { weekday: string; hour: number; minute: number; time: string } {
  const parts = Object.fromEntries(istParts.formatToParts(new Date()).map((p) => [p.type, p.value]));
  const hour = Number(parts.hour) % 24;
  return {
    weekday: parts.weekday,
    hour,
    minute: Number(parts.minute),
    time: `${String(hour).padStart(2, "0")}:${parts.minute}:${parts.second}`,
  };
}

export function mountStatusBar(clock: HTMLElement, status: HTMLElement, dot: HTMLElement): void {
  function update(): void {
    const ist = nowInIst();
    clock.textContent = ist.time;

    const minutes = ist.hour * 60 + ist.minute;
    const weekday = !["Sat", "Sun"].includes(ist.weekday);
    const open = weekday && minutes >= 9 * 60 + 15 && minutes < 15 * 60 + 30;

    status.textContent = open ? "Open" : "Closed";
    status.className = open ? "text-bull" : "text-ink-secondary";
    dot.className = `h-1.5 w-1.5 rounded-full ${open ? "bg-bull" : "bg-ink-muted"}`;
  }

  update();
  window.setInterval(update, 1000);
}
