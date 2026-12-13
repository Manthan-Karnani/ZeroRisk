/** Rupee amounts with Indian digit grouping, e.g. ₹1,00,000.00 */
export const inr = new Intl.NumberFormat("en-IN", { style: "currency", currency: "INR" });

/** Same, with a + or - in front, for profit and loss, e.g. +₹800.00 */
export const inrSigned = new Intl.NumberFormat("en-IN", { style: "currency", currency: "INR", signDisplay: "exceptZero" });
