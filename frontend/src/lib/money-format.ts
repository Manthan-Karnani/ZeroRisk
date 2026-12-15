// All money in ZeroRisk is dummy cash, shown with "ZR" in front, e.g. ZR 1,00,000.00

// Turns a number into text with Indian digit grouping and 2 decimals, e.g. 100000 -> "1,00,000.00"
const plainNumber = new Intl.NumberFormat("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 });

// Same, but adds + or - in front (nothing for zero), e.g. 800 -> "+800.00"
const signedNumber = new Intl.NumberFormat("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2, signDisplay: "exceptZero" });

/** A money amount, e.g. zr(100000) -> "ZR 1,00,000.00" */
export function zr(amount: number): string {
  return "ZR " + plainNumber.format(amount);
}

/** A profit or loss, e.g. zrSigned(800) -> "ZR +800.00", zrSigned(-50) -> "ZR -50.00" */
export function zrSigned(amount: number): string {
  return "ZR " + signedNumber.format(amount);
}
