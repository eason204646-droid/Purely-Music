(() => {
  'use strict';

  const $ = selector => document.querySelector(selector);
  const $$ = selector => [...document.querySelectorAll(selector)];
  const records = $$('.edition');
  const stage = $('#showcase');
  const rail = $('.rail');
  const crop = $('.crop');
  const picker = $('.color-trigger');
  const palette = $('#colors');
  const root = document.documentElement;
  const reduced = matchMedia('(prefers-reduced-motion: reduce)');
  let selected = -1;
  let mode = 'art';

  function showPalette(open) {
    palette.hidden = !open;
    picker.setAttribute('aria-expanded', String(open));
  }

  function setMode(value) {
    mode = value;
    showPalette(false);
    const art = mode === 'art';
    $$('.ink').forEach(el => { el.hidden = !art; });
    $$('.plain').forEach(el => { el.hidden = art; });
    $$('[data-mode]').forEach(el => el.setAttribute('aria-pressed', String(el.dataset.mode === mode)));
    $('.compare').textContent = art ? '对比普通标题' : '查看艺术字';
    picker.disabled = !art;
  }

  function fill(color) {
    if (color) root.style.setProperty('--fill', color);
    else root.style.removeProperty('--fill');
    root.toggleAttribute('data-fill', Boolean(color));
    // Supply contrast for dark inks without changing the extracted pixels.
    let dark = records[selected].hasAttribute('data-light');
    if (color) {
      const [r, g, b] = color.slice(1).match(/../g).map(hex => parseInt(hex, 16));
      dark = (.2126 * r + .7152 * g + .0722 * b) < 125;
      $('.custom input').value = color;
    }
    root.toggleAttribute('data-dark-ink', dark);
    $$('[data-color]').forEach(el => el.setAttribute('aria-pressed', String(el.dataset.color === color)));
  }

  function revealThumb(thumb) {
    const x = thumb.offsetLeft + thumb.offsetWidth / 2 - rail.clientWidth / 2;
    rail.scrollTo({ left: x, behavior: reduced.matches ? 'instant' : 'smooth' });
  }

  // The gallery holds the source image, title matte, and crop in thousandths of the cover.
  const thumbs = records.map((record, index) => {
    const thumb = document.createElement('button');
    const name = record.querySelector('h3').textContent;
    const artist = record.querySelector('.credit span').textContent;
    const cover = record.querySelector('.credit img').cloneNode();
    cover.loading = 'eager';
    cover.alt = '';
    thumb.type = 'button';
    thumb.setAttribute('aria-label', artist + ' · ' + name);
    thumb.title = artist + ' · ' + name;
    thumb.append(cover);
    thumb.addEventListener('click', () => select(index));
    rail.append(thumb);
    const print = record.querySelector('.print');
    print.href = '?album=' + record.id + '#showcase';
    print.addEventListener('click', event => {
      if (event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
      event.preventDefault();
      select(index);
      stage.scrollIntoView();
      thumb.focus({ preventScroll: true });
    });
    return thumb;
  });

  function select(index, updateLink = true) {
    selected = (index + records.length) % records.length;
    const record = records[selected];
    const cover = record.querySelector('.credit img');
    const title = record.querySelector('.print img');
    const name = record.querySelector('h3').textContent;
    const artist = record.querySelector('.credit span').textContent;
    const info = record.querySelector('.credit p').textContent;

    if (updateLink && location.protocol !== 'file:') {
      const url = new URL(location.href);
      url.searchParams.set('album', record.id);
      url.hash = '';
      history.replaceState(history.state, '', url);
    }
    for (const key of ['--glow', '--tint']) root.style.setProperty(key, record.style.getPropertyValue(key));
    root.style.setProperty('--art-image', 'url("' + title.src + '")');
    root.style.setProperty('--sleeve-image', 'url("' + cover.src + '")');
    stage.dataset.album = record.id;
    root.toggleAttribute('data-light-cover', record.hasAttribute('data-light'));
    const [left, top, right, bottom] = record.dataset.crop.split(' ').map(Number);
    crop.style.inset = [top, 1000 - right, 1000 - bottom, left].map(n => (n / 10) + '%').join(' ');
    $('#original').src = cover.src;
    $('#original').alt = cover.alt;
    $('.album-photo img').src = cover.src;
    $$('.ink img').forEach(el => { el.src = title.src; el.alt = title.alt; });
    $$('.plain').forEach(el => { el.textContent = name; });
    $('.source strong').textContent = name;
    $('.source figcaption span').textContent = info;
    $('.performer').textContent = artist;
    $('.metadata').textContent = info.slice(artist.length + 3);
    $('.detail').textContent = record.dataset.note;
    thumbs.forEach((thumb, i) => {
      thumb.setAttribute('aria-pressed', String(i === selected));
      thumb.tabIndex = i === selected ? 0 : -1;
    });
    revealThumb(thumbs[selected]);
    fill(null);
    setMode('art');
    if (!reduced.matches) {
      $('.sleeve-art').animate([{ opacity: .6, transform: 'translateX(-8px)' }, {}], { duration: 310 });
      $('.display').animate([{ opacity: .35, transform: 'translateY(9px)' }, {}], { duration: 380 });
    }
  }

  $('.prev').addEventListener('click', () => select(selected - 1));
  $('.next').addEventListener('click', () => select(selected + 1));
  rail.addEventListener('keydown', event => {
    if (event.ctrlKey || event.metaKey || event.altKey) return;
    const target = { ArrowLeft: selected - 1, ArrowRight: selected + 1, Home: 0, End: records.length - 1 };
    if (!Object.hasOwn(target, event.key)) return;
    event.preventDefault();
    select(target[event.key]);
    thumbs[selected].focus({ preventScroll: true });
  });
  window.addEventListener('resize', () => revealThumb(thumbs[selected]));

  $$('[data-mode]').forEach(button => button.addEventListener('click', () => setMode(button.dataset.mode)));
  $('.compare').addEventListener('click', () => setMode(mode === 'art' ? 'plain' : 'art'));
  picker.addEventListener('click', () => showPalette(palette.hidden));
  $('.reset-color').addEventListener('click', () => fill(null));
  $$('[data-color]').forEach(button => button.addEventListener('click', () => fill(button.dataset.color)));
  $('.custom input').addEventListener('input', event => fill(event.target.value));
  document.addEventListener('click', event => {
    if (!event.target.closest('.color-tools')) showPalette(false);
  });
  document.addEventListener('keydown', event => {
    if (event.key === 'Escape' && !palette.hidden) {
      showPalette(false);
      picker.focus();
    }
  });
  $$('[data-view]').forEach(button => button.addEventListener('click', () => {
    $('.grid').classList.toggle('covers', button.dataset.view === 'covers');
    $$('[data-view]').forEach(el => el.setAttribute('aria-pressed', String(el === button)));
  }));

  $$('.result-controls, .chooser, .view-buttons, .compare').forEach(el => { el.hidden = false; });
  function readLink() {
    const album = new URL(location.href).searchParams.get('album');
    const index = Math.max(0, records.findIndex(record => record.id === album));
    if (index !== selected) select(index, false);
  }
  window.addEventListener('popstate', readLink);
  readLink();
})();
