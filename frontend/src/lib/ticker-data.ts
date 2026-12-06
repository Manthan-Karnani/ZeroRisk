export interface ListedCompany {
  /** NSE trading symbol */
  symbol: string;
  name: string;
}

/**
 * 30 of India's largest listed companies by market capitalisation (approximate order,
 * late 2026). Symbols are NSE tickers. Names only; no prices are shown.
 */
export const TOP_COMPANIES: readonly ListedCompany[] = [
  { symbol: "RELIANCE", name: "Reliance Industries" },
  { symbol: "HDFCBANK", name: "HDFC Bank" },
  { symbol: "BHARTIARTL", name: "Bharti Airtel" },
  { symbol: "TCS", name: "Tata Consultancy Services" },
  { symbol: "ICICIBANK", name: "ICICI Bank" },
  { symbol: "SBIN", name: "State Bank of India" },
  { symbol: "INFY", name: "Infosys" },
  { symbol: "BAJFINANCE", name: "Bajaj Finance" },
  { symbol: "HINDUNILVR", name: "Hindustan Unilever" },
  { symbol: "LICI", name: "Life Insurance Corporation of India" },
  { symbol: "LT", name: "Larsen & Toubro" },
  { symbol: "ITC", name: "ITC" },
  { symbol: "KOTAKBANK", name: "Kotak Mahindra Bank" },
  { symbol: "HCLTECH", name: "HCL Technologies" },
  { symbol: "SUNPHARMA", name: "Sun Pharmaceutical Industries" },
  { symbol: "MARUTI", name: "Maruti Suzuki India" },
  { symbol: "M&M", name: "Mahindra & Mahindra" },
  { symbol: "AXISBANK", name: "Axis Bank" },
  { symbol: "ULTRACEMCO", name: "UltraTech Cement" },
  { symbol: "NTPC", name: "NTPC" },
  { symbol: "BAJAJFINSV", name: "Bajaj Finserv" },
  { symbol: "TITAN", name: "Titan Company" },
  { symbol: "HAL", name: "Hindustan Aeronautics" },
  { symbol: "ADANIPORTS", name: "Adani Ports and SEZ" },
  { symbol: "BEL", name: "Bharat Electronics" },
  { symbol: "ONGC", name: "Oil and Natural Gas Corporation" },
  { symbol: "POWERGRID", name: "Power Grid Corporation of India" },
  { symbol: "ETERNAL", name: "Eternal" },
  { symbol: "WIPRO", name: "Wipro" },
  { symbol: "JSWSTEEL", name: "JSW Steel" },
];
