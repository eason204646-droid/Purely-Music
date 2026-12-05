(() => {
  const release = document.getElementById('v31');
  const comparison = release.querySelector('.release-stage');
  const comparisonSlider = comparison.querySelector('.release-slider');
  function updateComparison() {
    const artworkShare = comparisonSlider.valueAsNumber / 100;
    comparison.style.setProperty('--split-fraction', 1 - artworkShare);
    comparison.dataset.compare = artworkShare === 0 ? 'plain' : artworkShare === 1 ? 'artwork' : 'split';
  }
  updateComparison();
  comparisonSlider.addEventListener('input', updateComparison);
  release.querySelectorAll('.release-plain, .release-divider, .release-slider, .release-compare-legend')
    .forEach((element) => { element.hidden = false; });
  release.querySelector('.release-caption-static').hidden = true;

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
        lightboxImage.alt = link.previousElementSibling.alt;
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
