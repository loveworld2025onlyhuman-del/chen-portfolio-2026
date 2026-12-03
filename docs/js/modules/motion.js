'use strict';
// Cubic Bezier easing: solve x(t) for elapsed time, then return y(t).
function cubicBezier(x1, y1, x2, y2) {
  const coordinate = (t, a, b) => 3 * (1-t) * (1-t) * t * a + 3 * (1-t) * t * t * b + t * t * t;
  return x => {
    let low = 0, high = 1, t = x;
    for (let step = 0; step < 18; step++) {
      t = (low + high) / 2;
      if (coordinate(t, x1, x2) < x) low = t; else high = t;
    }
    return x === 0 || x === 1 ? x : coordinate(t, y1, y2);
  };
}
function initMotionLab() {
  const object = document.querySelector('#motion-object');
  const track = document.querySelector('#motion-track');
  const play = document.querySelector('#play-motion');
  const reset = document.querySelector('#reset-motion');
  const easing = document.querySelector('#easing');
  const duration = document.querySelector('#duration');
  const status = document.querySelector('#motion-status');
  const percent = document.querySelector('#motion-percent');
  const fill = document.querySelector('#stage-progress-fill');
  const reduced = matchMedia('(prefers-reduced-motion: reduce)');
  const curves = {
    smooth: {fn: cubicBezier(.65, 0, .35, 1), label: 'cubic-bezier(.65, 0, .35, 1)'},
    linear: {fn: x => x, label: 'linear'},
    'ease-in': {fn: cubicBezier(.42, 0, 1, 1), label: 'cubic-bezier(.42, 0, 1, 1)'},
    'ease-out': {fn: cubicBezier(0, 0, .58, 1), label: 'cubic-bezier(0, 0, .58, 1)'},
  };
  let frame = 0, position = 0, running = false;
  const draw = value => {
    position = value;
    const distance = Math.max(0, track.clientWidth - object.offsetWidth);
    object.style.transform = `translateX(${distance * value}px)`;
    fill.style.width = `${value * 100}%`;
    percent.textContent = `${Math.round(value * 100)}%`;
  };
  const stop = () => { cancelAnimationFrame(frame); running = false; };
  const resetDemo = () => {
    stop(); draw(0); status.textContent = '準備播放';
    play.querySelector('span:last-child').textContent = '播放動畫';
  };
  const finish = () => {
    stop(); draw(1);
    status.textContent = reduced.matches ? '已完成（減少動態模式）' : '播放完成';
    play.querySelector('span:last-child').textContent = '重新播放';
  };
  play.addEventListener('click', () => {
    stop(); draw(0);
    if (reduced.matches) { finish(); return; }
    const curve = curves[easing.value].fn;
    const time = Number(duration.value);
    const start = performance.now();
    running = true;
    status.textContent = '動畫播放中';
    play.querySelector('span:last-child').textContent = '從頭播放';
    const tick = now => {
      const elapsed = Math.min((now - start) / time, 1);
      draw(curve(elapsed));
      if (elapsed < 1) frame = requestAnimationFrame(tick); else finish();
    };
    frame = requestAnimationFrame(tick);
  });
  reset.addEventListener('click', resetDemo);
  easing.addEventListener('change', () => {
    document.querySelector('#motion-curve-label').textContent = curves[easing.value].label;
    resetDemo();
  });
  duration.addEventListener('input', () => {
    document.querySelector('#duration-value').textContent = `${(Number(duration.value)/1000).toFixed(1)} 秒`;
    resetDemo();
  });
  const updateReducedNote = () => {
    document.querySelector('#motion-access-note').textContent = reduced.matches ? '已啟用減少動態偏好。按下播放會直接顯示完成結果。' : '動畫由你啟動，不會自動播放。偏好減少動態時，直接顯示結果。';
    if (running && reduced.matches) finish();
  };
  reduced.addEventListener('change', updateReducedNote);
  updateReducedNote();
  new ResizeObserver(() => draw(position)).observe(track);
  const progress = document.querySelector('#progress');
  progress.addEventListener('input', () => {
    document.querySelector('#progress-value').textContent = `${progress.value}%`;
    document.querySelector('#demo-progress-fill').style.width = `${progress.value}%`;
    document.querySelector('.demo-progress').setAttribute('aria-valuenow', progress.value);
  });
}
