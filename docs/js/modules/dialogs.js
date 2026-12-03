'use strict';
const dialogTriggers = new WeakMap();
function openDialog(dialog, trigger) {
  dialogTriggers.set(dialog, trigger);
  dialog.showModal();
  document.body.classList.add('dialog-open');
}
function closeDialog(dialog) { dialog.close(); }
function initDialogs() {
  document.querySelectorAll('[data-close]').forEach(button => button.addEventListener('click', () => closeDialog(document.getElementById(button.dataset.close))));
  document.querySelectorAll('dialog').forEach(dialog => {
    dialog.addEventListener('click', event => {
      if (event.target !== dialog) return;
      const rect = dialog.getBoundingClientRect();
      if (event.clientX < rect.left || event.clientX > rect.right || event.clientY < rect.top || event.clientY > rect.bottom) closeDialog(dialog);
    });
    dialog.addEventListener('close', () => {
      document.body.classList.remove('dialog-open');
      dialogTriggers.get(dialog)?.focus({preventScroll:true});
    });
  });
  document.querySelector('#preview-resume').addEventListener('click', event => {
    const dialog = document.querySelector('#resume-dialog');
    openDialog(dialog, event.currentTarget);
  });
}
