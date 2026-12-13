(() => {
  'use strict';

  const $ = selector => document.querySelector(selector);
  const $$ = selector => [...document.querySelectorAll(selector)];
  const root = document.documentElement;
  const theme = $('.theme');
  const menu = $('.menu');
  const bar = $('.topbar');

  function setTheme(dark) {
    root.dataset.theme = dark ? 'dark' : 'light';
    if ($('#home')) $('meta[name="theme-color"]').content = dark ? '#031333' : '#bbdfff';
    theme.setAttribute('aria-label', dark ? '切换到白天' : '切换到夜晚');
    theme.title = theme.getAttribute('aria-label');
  }
  setTheme(root.dataset.theme === 'dark');
  theme.hidden = false;
  theme.addEventListener('click', () => {
    setTheme(root.dataset.theme !== 'dark');
    try { localStorage.setItem('purely-home-theme', root.dataset.theme); } catch {}
  });

  function showMenu(open) {
    bar.classList.toggle('open', open);
    menu.setAttribute('aria-expanded', String(open));
    menu.setAttribute('aria-label', open ? '收起导航' : '展开导航');
  }
  menu.hidden = false;
  menu.addEventListener('click', () => showMenu(!bar.classList.contains('open')));
  document.addEventListener('click', event => {
    if (!menu.contains(event.target)) showMenu(false);
  });
  document.addEventListener('keydown', event => {
    if (event.key === 'Escape' && bar.classList.contains('open')) {
      showMenu(false);
      menu.focus();
    }
  });
  bar.addEventListener('focusout', event => {
    if (!bar.contains(event.relatedTarget)) showMenu(false);
  });
  const nav = $$('nav a[href^="#"]').map(link => ({ link, section: $(link.hash) }));
  let current;
  function markSection() {
    bar.classList.toggle('solid', scrollY > 36);
    const active = nav.filter(({ section }) => section.getBoundingClientRect().top < innerHeight * .35).pop() || nav[0];
    if (active && current !== active) {
      current?.link.removeAttribute('aria-current');
      active.link.setAttribute('aria-current', 'location');
      current = active;
    }
  }
  markSection();
  window.addEventListener('scroll', markSection, { passive: true });
  window.addEventListener('resize', markSection);
})();
