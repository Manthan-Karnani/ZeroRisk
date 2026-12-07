export type Theme = "light" | "dark";

const STORAGE_KEY = "zr-theme";

export function getTheme(): Theme {
  return document.documentElement.dataset.theme === "dark" ? "dark" : "light";
}

export function setTheme(theme: Theme): void {
  document.documentElement.dataset.theme = theme;
  localStorage.setItem(STORAGE_KEY, theme);
}

export function toggleTheme(): Theme {
  const next: Theme = getTheme() === "dark" ? "light" : "dark";
  setTheme(next);
  return next;
}

/** Wires a light / dark switch button and keeps its label in step. */
export function mountThemeToggle(button: HTMLButtonElement): void {
  const syncLabel = (): void => {
    button.setAttribute("aria-label", getTheme() === "dark" ? "Switch to light mode" : "Switch to dark mode");
  };
  button.addEventListener("click", () => {
    toggleTheme();
    syncLabel();
  });
  syncLabel();
}
