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
    $('meta[name="theme-color"]').content = dark ? '#031333' : '#bbdfff';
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
  const nav = $$('nav a').map(link => ({ link, section: $(link.hash) }));
  let current;
  function markSection() {
    bar.classList.toggle('solid', scrollY > 36);
    const active = nav.filter(({ section }) => section.getBoundingClientRect().top < innerHeight * .35).pop() || nav[0];
    if (current !== active) {
      current?.link.removeAttribute('aria-current');
      active.link.setAttribute('aria-current', 'location');
      current = active;
    }
  }
  markSection();
  window.addEventListener('scroll', markSection, { passive: true });
  window.addEventListener('resize', markSection);

  // One transport for the mini player, lyrics and library. The mix is a separate preview.
  const tracks = [
    { title: '海风来信', file: 'breeze', cover: 'coast/day.webp', seconds: 37.29 },
    { title: '余晖', file: 'glow', cover: 'album-red.webp', seconds: 37.29 },
    { title: '月光漫游', file: 'moon', cover: 'coast/night.webp', seconds: 45.35 },
  ];
  const music = $('#music');
  const blend = $('#blend');
  const mini = $('.mini');
  const seek = $('.seek');
  const lines = $$('.lines button');
  const library = $$('.library button');
  const waves = $('.waves');
  let index = 0;
  let messageTimer;
  let request = 0;
  const clips = new Map();

  // Short clips stay seekable even when the static server ignores Range.
  // Blob URLs live only for this document. Local file previews use native URLs.
  function clipUrl(src) {
    if (!clips.has(src)) {
      const pending = fetch(src).then(response => {
        if (!response.ok) throw new Error(String(response.status));
        return response.blob();
      }).then(blob => URL.createObjectURL(blob)).catch(() => {
        clips.delete(src);
        return src;
      });
      clips.set(src, pending);
    }
    return clips.get(src);
  }

  async function play(audio) {
    const ticket = ++request;
    (audio === music ? blend : music).pause();
    try {
      if (/^https?:/.test(audio.src)) {
        const url = await clipUrl(audio.src);
        if (ticket !== request) return;
        const position = audio.currentTime;
        audio.src = url;
        audio.currentTime = position;
      }
      await audio.play();
    } catch (error) {
      if (error.name === 'AbortError' || ticket !== request) return;
      const message = $('#message');
      message.textContent = '暂时无法播放，请稍后再试。';
      message.hidden = false;
      clearTimeout(messageTimer);
      messageTimer = setTimeout(() => { message.hidden = true; }, 3500);
    }
  }

  function toggle(audio) {
    if (audio.paused) play(audio);
    else audio.pause();
  }

  function syncControls() {
    const playing = !music.paused;
    mini.classList.toggle('playing', playing);
    function label(button, active, title) {
      button.classList.toggle('playing', active);
      button.setAttribute('aria-label', (active ? '暂停' : '播放') + title);
    }
    label($('[data-audio="music"]'), playing, tracks[index].title);
    label($('[data-audio="lyrics"]'), playing && index === 0, tracks[0].title);
    label($('[data-audio="blend"]'), !blend.paused, '衔接示例');
    library.forEach((button, i) => label(button, i === index && playing, tracks[i].title));
  }

  function syncPosition() {
    const pct = 100 * music.currentTime / (music.duration || tracks[index].seconds);
    seek.value = String(pct);
    seek.setAttribute('aria-valuetext', Math.round(pct) + '%');
    seek.style.setProperty('--progress', pct + '%');
    const elapsed = index === 0 ? music.currentTime : 0;
    lines.forEach((line, i) => {
      const active = elapsed >= Number(line.dataset.second)
        && (!lines[i + 1] || elapsed < Number(lines[i + 1].dataset.second));
      line.classList.toggle('current', active);
    });
  }

  function selectTrack(i) {
    if (i === index) return;
    request++;
    index = (i + tracks.length) % tracks.length;
    const track = tracks[index];
    $('.track strong').textContent = track.title;
    $('.sleeve img').src = 'assets/website/' + track.cover;
    music.src = 'assets/website/coast/' + track.file + '.mp3';
    syncPosition();
    syncControls();
  }

  function step(direction) {
    const resume = !music.paused;
    selectTrack(index + direction);
    if (resume) play(music);
  }

  mini.hidden = false;
  for (const audio of [music, blend]) {
    audio.addEventListener('play', syncControls);
    audio.addEventListener('pause', syncControls);
  }
  music.addEventListener('timeupdate', syncPosition);
  seek.addEventListener('input', () => {
    // Until the first play there's no metadata request. Use the known clip length.
    music.currentTime = (music.duration || tracks[index].seconds) * Number(seek.value) / 100;
    syncPosition();
  });
  $('.previous').addEventListener('click', () => step(-1));
  $('.next').addEventListener('click', () => step(1));
  $('[data-audio="music"]').addEventListener('click', () => toggle(music));
  $('[data-audio="blend"]').addEventListener('click', () => toggle(blend));
  $('[data-audio="lyrics"]').addEventListener('click', () => {
    selectTrack(0);
    toggle(music);
  });
  library.forEach((button, i) => button.addEventListener('click', () => {
    selectTrack(i);
    toggle(music);
  }));
  lines.forEach(line => line.addEventListener('click', () => {
    selectTrack(0);
    music.currentTime = Number(line.dataset.second);
    play(music);
  }));
  syncControls();
  syncPosition();

  // A stylized two-track diagram. Only the playhead follows the audio timeline.
  $$('.waves div').forEach((row, n) => {
    for (let i = 0; i < 50; i++) {
      const bar = document.createElement('i');
      const peak = .55 + Math.sin(i * .33 + n) * .2 + Math.cos(i * 1.7) * .24;
      bar.style.height = (10 + peak * (85 - i)) + '%';
      row.append(bar);
    }
  });
  blend.addEventListener('timeupdate', () => {
    const pct = blend.duration ? 100 * blend.currentTime / blend.duration : 0;
    waves.style.setProperty('--progress', pct + '%');
  });

  const choices = $$('.choices button');
  function selectPanel(name) {
    if (name !== 'mix' && $('.stage').dataset.scene === 'mix') {
      request++;
      blend.pause();
    }
    $('.stage').dataset.scene = name;
    for (const button of choices) {
      const id = button.dataset.panel;
      button.setAttribute('aria-expanded', String(name === id));
      $('#' + id + '-text').hidden = name !== id;
      $('#' + id).hidden = name !== id;
    }
  }
  choices.forEach(button => button.addEventListener('click', () => selectPanel(button.dataset.panel)));
  selectPanel('mix');

  // Keep screenshot links usable without dialog support.
  const dialog = $('dialog');
  if (typeof dialog.showModal !== 'function') return;
  const screens = $$('.screens a');
  let slide = 0;
  function showScreenshot(i) {
    slide = (i + screens.length) % screens.length;
    const image = $('dialog img');
    image.src = screens[slide].href;
    image.alt = screens[slide].querySelector('img').alt;
  }
  screens.forEach((link, i) => link.addEventListener('click', event => {
    if (event.ctrlKey || event.metaKey || event.shiftKey || event.altKey) return;
    event.preventDefault();
    showScreenshot(i);
    dialog.showModal();
  }));
  $('.back').addEventListener('click', () => showScreenshot(slide - 1));
  $('.forward').addEventListener('click', () => showScreenshot(slide + 1));
  dialog.addEventListener('click', event => {
    if (event.target === dialog) dialog.close();
  });
  dialog.addEventListener('keydown', event => {
    if (event.key === 'ArrowLeft') showScreenshot(slide - 1);
    if (event.key === 'ArrowRight') showScreenshot(slide + 1);
  });
  let startX;
  dialog.addEventListener('touchstart', event => {
    startX = event.touches.length === 1 ? event.touches[0].clientX : null;
  }, { passive: true });
  dialog.addEventListener('touchend', event => {
    if (startX == null) return;
    const delta = event.changedTouches[0].clientX - startX;
    if (Math.abs(delta) > 50) showScreenshot(slide - Math.sign(delta));
    startX = null;
  }, { passive: true });
})();
