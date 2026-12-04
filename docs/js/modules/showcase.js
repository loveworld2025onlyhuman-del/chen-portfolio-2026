'use strict';
function initFeaturedCarousel() {
  const root = document.querySelector('#featured-carousel');
  const slides = [...root.querySelectorAll('.featured-slide')];
  const dots = [...root.querySelectorAll('[data-featured]')];
  const play = root.querySelector('#featured-play');
  const reduced = matchMedia('(prefers-reduced-motion: reduce)');
  let index = 0, timer = 0, enabled = !reduced.matches, hover = false, focused = false;
  const render = () => {
    slides.forEach((slide, i) => { slide.hidden = i !== index; });
    dots.forEach((dot, i) => dot.setAttribute('aria-pressed', String(i === index)));
    root.querySelector('#featured-count').textContent = `${index + 1} / ${slides.length}`;
  };
  const schedule = () => {
    clearTimeout(timer);
    play.textContent = enabled ? '暫停輪播' : '播放輪播';
    play.setAttribute('aria-pressed', String(enabled));
    if (enabled && !hover && !focused && !document.hidden) {
      timer = setTimeout(() => { index = (index + 1) % slides.length; render(); schedule(); }, 6000);
    }
  };
  const move = step => { index = (index + step + slides.length) % slides.length; render(); schedule(); };
  root.querySelector('#featured-prev').addEventListener('click', () => move(-1));
  root.querySelector('#featured-next').addEventListener('click', () => move(1));
  dots.forEach((dot, i) => dot.addEventListener('click', () => { index = i; render(); schedule(); }));
  play.addEventListener('click', () => { enabled = !enabled; schedule(); });
  root.addEventListener('mouseenter', () => { hover = true; schedule(); });
  root.addEventListener('mouseleave', () => { hover = false; schedule(); });
  root.addEventListener('focusin', () => { focused = true; schedule(); });
  root.addEventListener('focusout', event => { focused = root.contains(event.relatedTarget); schedule(); });
  document.addEventListener('visibilitychange', schedule);
  reduced.addEventListener('change', () => { if (reduced.matches) enabled = false; schedule(); });
  render(); schedule();
}

function initProgressFeedback() {
  const slider = document.querySelector('#progress');
  const ring = document.querySelector('#progress-ring-fill');
  const presets = [...document.querySelectorAll('[data-progress]')];
  const feedback = document.querySelector('#progress-feedback');
  const update = () => {
    const value = Number(slider.value);
    const stage = value === 100 ? 2 : value === 0 ? 0 : 1;
    ring.style.strokeDashoffset = String(100 - value);
    document.querySelector('#progress-value').textContent = `${value}%`;
    document.querySelector('.demo-progress').setAttribute('aria-valuenow', String(value));
    presets.forEach((button, i) => button.setAttribute('aria-pressed', String(i === stage)));
    feedback.textContent = stage === 0 ? '從 0% 開始，向右拖曳試試。' : stage === 2 ? '100%，示範進度已完成。也可以往回拖曳。' : `${value}%，圓環與數字正跟著你的操作前進。`;
  };
  slider.addEventListener('input', update);
  presets.forEach(button => button.addEventListener('click', () => { slider.value = button.dataset.progress; slider.dispatchEvent(new Event('input', {bubbles: true})); }));
  update();
}
