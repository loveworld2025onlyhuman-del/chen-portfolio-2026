'use strict';
function initTheme() {
  const button = document.querySelector('#theme-toggle');
  const apply = dark => {
    document.body.dataset.theme = dark ? 'dark' : 'light';
    button.setAttribute('aria-pressed', String(dark));
    document.querySelector('#theme-label').textContent = dark ? '切換淺色' : '切換深色';
  };
  let saved = null;
  try { saved = localStorage.getItem('chen-portfolio-ordered-theme'); } catch { /* Storage may be disabled. */ }
  apply(saved !== 'light');
  button.addEventListener('click', () => {
    const dark = document.body.dataset.theme !== 'dark';
    apply(dark);
    try { localStorage.setItem('chen-portfolio-ordered-theme', dark ? 'dark' : 'light'); } catch { /* The current session still works. */ }
  });
}
