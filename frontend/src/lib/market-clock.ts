// take time in utc and then add 5 30 hours to adjust for ist and then calculate if market is open or not 
const IST_OFFSET_MS = (5 * 60 + 30) * 60 * 1000;

export interface MarketClock {
  /** Current IST time, "HH:MM:SS". */
  time: string;
  /** True during the NSE equity session. */
  open: boolean;
}

export function readMarketClock(): MarketClock {
  // Move "now" forward by 5:30, then read it as UTC: that is the time in India.
  const ist = new Date(Date.now() + IST_OFFSET_MS);

  const day = ist.getUTCDay(); // 0 = Sunday, 1 = Monday ... 6 = Saturday
  const hour = ist.getUTCHours(); // 0 to 23
  const minute = ist.getUTCMinutes(); // 0 to 59
  const second = ist.getUTCSeconds(); // 0 to 59

  const isWeekday = day >= 1 && day <= 5; // Monday to Friday
  const minutesSinceMidnight = hour * 60 + minute; // e.g. 14:05 -> 845
  const open =
    isWeekday &&
    minutesSinceMidnight >= 9 * 60 + 15 && // from 09:15
    minutesSinceMidnight < 15 * 60 + 30; // until 15:30

  const pad = (n: number) => String(n).padStart(2, "0"); // 9 -> "09"
  return { time: `${pad(hour)}:${pad(minute)}:${pad(second)}`, open };
}
