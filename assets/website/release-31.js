(() => {
  const release = document.getElementById('v31');
  const comparison = release.querySelector('.release-comparison');
  const stage = comparison.querySelector('.release-stage');
  const comparisonSlider = stage.querySelector('.release-slider');
  const artworkButtons = [...comparison.querySelectorAll('[data-artwork]')];
  function updateComparison() {
    const artworkShare = comparisonSlider.valueAsNumber / 100;
    comparison.style.setProperty('--artwork-share', artworkShare);
    stage.style.setProperty('--split-fraction', 1 - artworkShare);
    stage.dataset.compare = artworkShare === 0 ? 'plain' : artworkShare === 1 ? 'artwork' : 'split';
    artworkButtons.forEach((button) => {
      button.setAttribute('aria-pressed', String(button.dataset.artwork === comparisonSlider.value));
    });
  }
  updateComparison();
  comparisonSlider.addEventListener('pointerdown', () => comparison.classList.remove('is-settling'));
  comparisonSlider.addEventListener('input', () => {
    comparison.classList.remove('is-settling');
    updateComparison();
  });
  artworkButtons.forEach((button) => {
    button.addEventListener('click', () => {
      comparison.classList.add('is-settling');
      comparisonSlider.value = button.dataset.artwork;
      updateComparison();
    });
  });
  comparison.querySelectorAll('.release-plain, .release-divider, .release-slider, .release-compare-controls')
    .forEach((element) => { element.hidden = false; });
  comparison.querySelector('.release-caption-static').hidden = true;

  const gallery = release.querySelector('.release-gallery');
  const galleryTrack = gallery.querySelector('.release-gallery-track');
  const slides = [...galleryTrack.querySelectorAll('[data-slide]')];
  const previewList = release.querySelector('.release-view-list');
  const previewButtons = [...previewList.querySelectorAll('[data-preview]')];
  const compactGallery = matchMedia('(max-width: 767px)');
  const reducedMotion = matchMedia('(prefers-reduced-motion: reduce)');
  let compactLayout = compactGallery.matches;

  function selectPreview(preview) {
    gallery.dataset.active = preview;
    previewButtons.forEach((button) => {
      button.setAttribute('aria-pressed', String(button.dataset.preview === preview));
    });
  }

  function scrollToPreview(preview, behavior) {
    const slide = slides.find((item) => item.dataset.slide === preview);
    galleryTrack.scrollTo({ left: slide.offsetLeft, behavior });
  }

  selectPreview(gallery.dataset.active);
  previewList.classList.add('is-ready');
  previewButtons.forEach((button) => {
    button.hidden = false;
    button.addEventListener('click', () => {
      const preview = button.dataset.preview;
      if (compactGallery.matches) {
        scrollToPreview(preview, reducedMotion.matches ? 'auto' : 'smooth');
      } else {
        selectPreview(preview);
      }
    });
  });
  galleryTrack.addEventListener('scroll', () => {
    // A resize can queue a scroll event for the previous layout before the media query handler runs.
    if (!compactLayout || !compactGallery.matches) return;
    const index = Math.round(galleryTrack.scrollLeft / galleryTrack.clientWidth);
    const preview = slides[index]?.dataset.slide;
    if (preview && preview !== gallery.dataset.active) selectPreview(preview);
  }, { passive: true });
  compactGallery.addEventListener('change', ({ matches }) => {
    compactLayout = matches;
    if (matches) scrollToPreview(gallery.dataset.active, 'auto');
  });

  const lightbox = release.querySelector('.release-lightbox');
  if (typeof lightbox.showModal === 'function') {
    const lightboxTitle = lightbox.querySelector('h3');
    const lightboxImage = lightbox.querySelector('img');
    release.querySelectorAll('.release-preview-link').forEach((link) => {
      link.setAttribute('aria-haspopup', 'dialog');
      link.addEventListener('click', (event) => {
        if (event.defaultPrevented || event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) return;
        event.preventDefault();
        lightboxTitle.textContent = link.getAttribute('aria-label');
        lightboxImage.alt = link.querySelector('img').alt;
        lightboxImage.src = link.href;
        lightbox.showModal();
      });
    });
    lightbox.addEventListener('click', (event) => {
      if (event.target !== lightbox) return;
      const { left, right, top, bottom } = lightbox.getBoundingClientRect();
      if (event.clientX < left || event.clientX > right || event.clientY < top || event.clientY > bottom) lightbox.close();
    });
  }
})();
