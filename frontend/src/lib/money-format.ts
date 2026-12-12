/** Rupee amounts with Indian digit grouping, e.g. ₹1,00,000.00 */
export const inr = new Intl.NumberFormat("en-IN", { style: "currency", currency: "INR" });
