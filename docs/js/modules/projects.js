'use strict';
function initProjects() {
  const filters = [...document.querySelectorAll('[data-filter]')];
  const cards = [...document.querySelectorAll('#works .work-card')];
  filters.forEach(button => button.addEventListener('click', () => {
    const category = button.dataset.filter;
    filters.forEach(filter => {
      const selected = filter === button;
      filter.classList.toggle('active', selected);
      filter.setAttribute('aria-pressed', String(selected));
    });
    cards.forEach(card => { card.hidden = category !== 'all' && card.dataset.category !== category; });
    const count = cards.filter(card => !card.hidden).length;
    document.querySelector('#filter-status').textContent = `顯示 ${count} 件${category === 'all' ? '全部作品' : category === 'interaction' ? '互動設計作品' : category === 'java' ? 'Java 程式作品' : category === 'python' ? 'Python 專案作品' : '介面設計作品'}`;
  }));
  const dialog = document.querySelector('#project-dialog');
  document.querySelectorAll('[data-project]').forEach(button => button.addEventListener('click', () => {
    const project = PROJECTS[button.dataset.project];
    document.querySelector('#project-content').innerHTML = `
      <h2 id="dialog-title" class="dialog-title">${project.title}</h2>
      <p class="dialog-summary">${project.summary}</p>
      <div class="dialog-sample">${project.sample}</div>
      <div class="case-sections"><section><h3>要解決的問題</h3><p>${project.problem}</p></section><section><h3>我的角色</h3><p>${project.role}</p></section><section><h3>設計決策</h3><ul>${project.decisions.map(item => `<li>${item}</li>`).join('')}</ul></section><section><h3>實作與限制</h3><p>${project.limits.replaceAll('<', '&lt;').replaceAll('>', '&gt;')}</p></section></div>
      <div class="case-footer"><a class="button" href="${project.target}" ${project.newTab ? 'target="_blank" rel="noopener"' : ''} id="case-demo">${project.action}</a><p>${project.kind || '多媒體網頁設計 · 課程專案模組'}</p></div>`;
    openDialog(dialog, button);
    document.querySelector('#case-demo').addEventListener('click', () => closeDialog(dialog));
  }));
}
