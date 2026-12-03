'use strict';
function initContact() {
  const description = document.querySelector('#contact-description');
  description.replaceChildren();
  const label = document.createElement('span');
  label.textContent = '常用信箱';
  const email = document.createElement('a');
  email.href = `mailto:${PROFILE.email}`;
  email.textContent = PROFILE.email;
  email.className = 'email-link';
  description.append(label, document.createElement('br'), email);
  const action = document.querySelector('#contact-action');
  action.href = `mailto:${PROFILE.email}?subject=${encodeURIComponent('從作品集開啟的交流｜陳晢豪')}`;
  action.removeAttribute('download');
  action.textContent = '寄信給我';
  const footnote = document.querySelector('#contact-footnote');
  footnote.replaceChildren(document.createTextNode('學校信箱：'));
  const school = document.createElement('a');
  school.href = `mailto:${PROFILE.schoolEmail}`;
  school.textContent = PROFILE.schoolEmail;
  school.className = 'email-link';
  footnote.append(school);
  const copy = document.createElement('button');
  copy.className = 'copy-email';
  copy.textContent = '複製常用信箱';
  const copyStatus = document.createElement('span');
  copyStatus.className = 'sr-only';
  copyStatus.setAttribute('role', 'status');
  copy.addEventListener('click', async () => {
    try {
      await navigator.clipboard.writeText(PROFILE.email);
      copy.textContent = '已複製信箱';
      copyStatus.textContent = '常用電子郵件已複製';
      setTimeout(() => { copy.textContent = '複製常用信箱'; }, 2500);
    } catch {
      copy.textContent = '請選取上方信箱複製';
      copyStatus.textContent = '瀏覽器未允許複製，請手動選取上方電子郵件。';
    }
  });
  action.after(document.createElement('br'), copy, copyStatus);
}
