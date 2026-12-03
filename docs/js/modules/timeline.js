'use strict';
function initTimeline() {
  const items = [...document.querySelectorAll('.timeline > li')];
  const fill = document.querySelector('#timeline-fill');
  const label = document.querySelector('#timeline-status');
  const reduced = matchMedia('(prefers-reduced-motion: reduce)');
  let scheduled = false;
  const update = () => {
    scheduled = false;
    const count = items.filter(item => item.getBoundingClientRect().top < innerHeight * .72).length;
    fill.style.width = `${count / items.length * 100}%`;
    label.textContent = `閱讀進度 ${count} / ${items.length} 個階段`;
    items.forEach((item, index) => item.classList.toggle('is-read', index < count));
  };
  const schedule = () => {
    if (!scheduled) { scheduled = true; requestAnimationFrame(update); }
  };
  window.addEventListener('scroll', schedule, {passive: true});
  window.addEventListener('resize', schedule);
  if ('IntersectionObserver' in window) {
    const observer = new IntersectionObserver(entries => {
      entries.forEach(entry => {
        if (!entry.isIntersecting) return;
        if (!reduced.matches) entry.target.classList.add('timeline-enter');
        observer.unobserve(entry.target);
      });
    }, {threshold: .15});
    items.forEach(item => observer.observe(item));
  }
  update();
}
