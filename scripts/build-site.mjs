// Copy only public assets. Run from any working directory with Node.js 18+.
import { copyFileSync, mkdirSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = fileURLToPath(new URL('../', import.meta.url));
const assets = [
  'app-icon.webp', 'album-red.webp', 'v31-album.webp', 'v31-player.webp',
  'album-coast.webp', 'fonts/outfit-variable.woff2',
  'fonts/Outfit-OFL.txt', 'fonts/NotoSansSC-OFL.txt',
  'coast/main.css', 'coast/main.js', 'coast/chinese.woff2',
  'coast/day.webp', 'coast/night.webp', 'coast/breeze.mp3',
  'coast/glow.mp3', 'coast/moon.mp3', 'coast/blend.mp3',
];
const files = ['index.html', ...assets.map(file => 'assets/website/' + file)];
for (const file of files) {
  const destination = join(root, 'build/site', file);
  mkdirSync(dirname(destination), { recursive: true });
  copyFileSync(join(root, file), destination);
}
console.log(`Purely Music • ${files.length} files copied to build/site`);
