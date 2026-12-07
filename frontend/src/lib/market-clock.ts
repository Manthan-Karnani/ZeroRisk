/*
 * IST clock and NSE market session status, shown in the bottom status bar.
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

export interface MarketClock {
  /** Current IST time, "HH:MM:SS". */
  time: string;
  /** True during the NSE equity session. */
  open: boolean;
}

export function readMarketClock(): MarketClock {
  const ist = nowInIst();
  const minutes = ist.hour * 60 + ist.minute;
  const weekday = !["Sat", "Sun"].includes(ist.weekday);
  const open = weekday && minutes >= 9 * 60 + 15 && minutes < 15 * 60 + 30;
  return { time: ist.time, open };
}
