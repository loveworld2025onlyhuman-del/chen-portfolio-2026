'use strict';
function initCodePreview() {
  const code = document.querySelector('#motion-code');
  const curves = {
    smooth: 'cubicBezier(.65, 0, .35, 1)',
    linear: '(t) => t',
    'ease-in': 'cubicBezier(.42, 0, 1, 1)',
    'ease-out': 'cubicBezier(0, 0, .58, 1)',
  };
  const update = () => {
    const easing = document.querySelector('#easing').value;
    const time = document.querySelector('#duration').value;
    code.textContent = `// 與目前參數同步的核心動畫流程
const duration = ${time}; // 毫秒
const ease = ${curves[easing]};
const start = performance.now();

function tick(now) {
  const elapsed = Math.min((now - start) / duration, 1);
  draw(ease(elapsed)); // transform、進度與數字
  if (elapsed < 1) requestAnimationFrame(tick);
}

// 減少動態模式直接呈現結果
if (matchMedia('(prefers-reduced-motion: reduce)').matches) {
  draw(1);
} else {
  requestAnimationFrame(tick);
}`;
  };
  document.querySelector('#easing').addEventListener('change', update);
  document.querySelector('#duration').addEventListener('input', update);
  update();
}
