# Purely Music 官网

官网首页为 [index.html](../../index.html)，专辑艺术字专题为 [artwork.html](../../artwork.html)。页面使用原生 HTML、CSS 和 JavaScript，插画、字体、音频、封面、艺术字和应用截图都随站点分发。建议使用本地 HTTP 服务完整预览填充色和音频效果。

## Cloudflare Pages

已关联本仓库的 Pages 项目可继续使用根目录入口。推荐配置单独的发布目录，避免同时发布 Android 工程文件。

| 设置项 | 填写内容 |
| --- | --- |
| 生产分支 | `main` |
| 框架预设 | 无（None） |
| 根目录 | 留空，使用仓库根目录 |
| 构建命令 | `node scripts/build-site.mjs` |
| 构建输出目录 | `build/site` |

保存后，推送包含官网文件的提交即可触发已开启的 Git 自动部署。若设有构建监视路径，请覆盖 `index.html`、`artwork.html`、`assets/website/**` 和 `scripts/build-site.mjs`。专题在 Pages 的路径是 `/artwork`。可参考 [Cloudflare Pages 静态 HTML 指南](https://developers.cloudflare.com/pages/framework-guides/deploy-anything/)。

[构建脚本](../../scripts/build-site.mjs) 只依赖 Node.js 内置模块。它按文件清单复制官网资源，输出目录由构建生成，无需提交。官网不需要 Android SDK、Gradle、npm 依赖、签名或 API 密钥。

本地可从仓库根目录执行以下命令，然后访问 [本地预览](http://127.0.0.1:8000/)。

```sh
node scripts/build-site.mjs
python -m http.server 8000 --bind 127.0.0.1 --directory build/site
```

## 内容维护

- 首页和专题的下载按钮都指向 [v3.1 的 APK](https://github.com/eason204646-droid/Purely-Music/releases/download/v3.1/purelymusic.apk)。更新版本时需同时检查首页徽标、说明、下载链接与截图。GitHub Releases 仍是安装包来源。
- [专题的素材与提取参数](lettering/README.md)列出了 16 组封面和透明字形的来源。链接可加上唱片标识，例如 `/artwork?album=jay` 或 `/artwork?album=1989`。
- 功能说明对应 Android 项目中的 `AutoMixPlanner.kt`、`AppFileStore.kt`、`LrcParser.kt`、`NetworkAccess.kt` 以及 `ReleaseNotes.kt`。实际混音取决于两首歌曲和设备能力。
- `coast/breeze.mp3`、`coast/glow.mp3`、`coast/moon.mp3` 分别为官网原创器乐片段《海风来信》《余晖》《月光漫游》。`coast/blend.mp3` 是前两段在 84 BPM 下预混的衔接示例。歌词为演示文案。音频仅在用户操作后加载，网页没有调用 Android 的混音或歌词服务。
- `coast/chinese.woff2` 取自 [Noto Sans SC](https://github.com/google/fonts/tree/main/ofl/notosanssc) 可变字体，授权见 [OFL](fonts/NotoSansSC-OFL.txt)。新增文字后，将 `index.html`、`artwork.html`、`coast/main.js`、`coast/nav.js` 和 `lettering/gallery.js` 的 UTF-8 内容合并为 `text.txt`，再用 fontTools 生成子集。

```sh
python -m fontTools.subset "NotoSansSC[wght].ttf" --text-file=text.txt --flavor=woff2 --no-hinting --output-file=assets/website/coast/chinese.woff2
```

## 本版插画

两幅插画均由 Codex 内置 ImageGen 生成，转存为 WebP。夜景使用日景作为参考图。以下为原始提示词。

### 日景 · [coast/day.webp](coast/day.webp)

Use case: illustration-story. Asset: full-bleed ultra-wide hero background painting for a premium independent music player. Landscape 16:9 at 2560x1440. No text or graphic design anywhere.
A breathtaking original anime feature film still, a hand painted coastal Japanese summer landscape with a gorgeous detailed cel animation character on the RIGHT. A young adult woman in her twenties sitting in tall breezy meadow grass on a high seaside hill, seen from behind in three-quarter profile facing LEFT out across a huge shimmering blue sea, face barely visible, tipped slightly upwards, peacefully lost in music. Her tousled chin length deep midnight blue-black bob blows to the right in fine hand-inked strands, she wears iconic bright vermilion red over-ear padded wired headphones over her hair, slim red cable falling down over her airy oversized ivory short-sleeved shirt, dark navy denim trousers. She has one knee up, arms resting naturally, mostly hidden. Strong distinctive silhouette, beautiful backlit cloth folds and rim light. Relatable, quiet, nostalgic, free.
Composition is ESSENTIAL: big atmospheric wide establishing shot with her head centered at x=75%, y=38%, top of hair at y=25%, her seated upper body a prominent main subject, extending to the grass at y=84%. The entire left 52 percent must be calm very light airy powder blue sky with soft warm ivory cloud haze fading to near-white at the low horizon (ocean horizon at y=65%), reserved as negative space for dark website type added later. Keep top 12 percent fairly clear light sky. On the right and center behind the girl, towering brilliant sculptural white cumulus summer clouds against rich clear cyan blue sky, luminous light from the left. A few tiny white seagulls with blue tips sweep across the middle distance near the center. Fine atmospheric distant blue headlands, a tiny sailboat, sun glitter on the sea. Rich dark green and gold painterly windswept grasses with a handful of tiny bright orange red poppies and white wildflowers frame the bottom edge, slope upward on the right around the character. Wind, light, vastness, depth. Exquisite art direction, authentic traditional Japanese hand painted background art in gouache and watercolor, confident expressive shapes, precise thin ink contours on character, cinematic color grading, delicate paper grain and gorgeous blue shadows. Joyful, saturated but refined blues. Edge-to-edge single illustration. NO letters, no writing, no logos, no watermarks, no UI, no borders, no collage, no close-up, no other people, no buildings, no photographic realism, no 3D.

### 夜景 · [coast/night.webp](coast/night.webp)

Use case: lighting-weather. The reference is the exact daylight artwork to transform into its late night alternate theme. Change ONLY the lighting and time of day to an exquisite clear deep blue starry summer night. Keep exact composition, framing, all silhouettes, girl, grass, wired red headphones, ivory shirt, proportions, linework, aspect ratio 16:9. Preserve the original hand-painted anime cel style, fine ink lines, beautifully expressive gouache textures. Very deep inky prussian blue night sky on the left half and top so white text can be overlaid later, with a slender scattering of pinprick stars, deep cobalt and indigo sculptural silver rim-lit clouds on the right. A tiny elegant bright crescent moon high in the sky just left of center x=52%, y=24%, cool moonlit glitter on the distant sea, occasional warm amber pinpricks of town lights along the distant coastline, very subtle fireflies in the dark meadow. Slightly brighter blue horizon, never sunset, keep all the left half dark. Retain rich red of the headphones and dark blue shadows in shirt. A peaceful expansive poetic mood. No type, no writing, no UI, no logos, no frames, no borders. Single edge-to-edge widescreen landscape artwork.

## 项目既有素材与授权

以下同时列出上一版的留存素材。黑胶插画、旧中文字体、Tabler 图标和 GSAP 未打入本版发布目录。

- `vinyl-sculpture.webp`: conceptual transparent artwork generated using Codex's
  built-in ImageGen and exported as WebP with alpha. It is not an app screenshot.
  Original: Codex generated-images directory, task
  `01a0f6ed-8ee6-7373-b934-f60cd115a7aa`, image
  `exec-08993ba5-7c61-4560-ab01-a5dc813771fb.png`.
- `album-red.webp`: from `app/src/main/res/drawable-nodpi/onboarding_album_art.png`.
- `album-coast.webp`: from `app/src/main/res/drawable/default_cover.jpg`.
- `v31-player.webp` and `v31-album.webp`: screenshots of Purely Music 3.1
  on an Android emulator using the bundled red cover and the Afterglow demo
  album. The screenshots omit the Android status and navigation bars.
- `app-icon.webp`: from `app/src/main/ic_launcher-playstore.png`.
- `icons/*.svg`: [Tabler Icons](https://github.com/tabler/tabler-icons) outline
  icons, with stroke width adjusted to 1.5. MIT license: `icons/LICENSE`.
- `fonts/outfit-variable.woff2`: [Outfit](https://github.com/google/fonts/tree/main/ofl/outfit)
  variable font, converted to WOFF2 using fontTools and Brotli.
- `fonts/noto-sans-sc-subset.woff2`: [Noto Sans SC](https://github.com/google/fonts/tree/main/ofl/notosanssc)
  variable font, subset using fontTools to the characters in the HTML, CSS and
  JavaScript, plus printable ASCII. Include new characters when editing copy.
  Both font families use the SIL Open Font License; copies are in `fonts/`.
- `vendor/gsap.min.js` and `vendor/ScrollTrigger.min.js`: GSAP 3.15.0, copied
  from the official npm `gsap` distribution with copyright headers retained.
  License/source links are in `vendor/NOTICE.txt`.

### 上一版黑胶插画提示词

Use case: stylized-concept. Asset type: transparent hero artwork for Purely Music, a Chinese open source Android local music player landing page with high-end editorial typography. Primary request: a single sculptural black vinyl record floating at an elegant oblique three-quarter angle, dramatically wrapped behind and around by one broad fluid vermilion red translucent silk ribbon suggesting sound and the application's existing red album artwork. Style: exquisite physical 3D still life, photographed material quality, sophisticated and minimal, not a logo or icon, tangible grooves with anisotropic reflections. Composition: one large vinyl disc, seen nearly face-on but subtly tilted, centrally placed, occupies 75 percent of the 1536x1536 square frame. A small solid vermilion paper label in the center with no text. One red silk ribbon arcs upward to top-right and flows softly downward left behind the disc, elegant rather than messy, enough ribbon to make an expressive silhouette. The disc remains clearly readable as a music record. Palette: near-black graphite vinyl, soft silver highlights, vermilion #dc4b40 silk, no other colors. Lighting: soft studio lighting from upper left, beautifully refined dark grooves, the red material glows softly from transmitted light, no neon. Background: genuinely transparent alpha channel, isolated object; no rectangular canvas, no scene background, no floor plane, no cast shadow outside the objects. Constraints: no text, no logos, no typography, no phones, no headphones, no extra discs, no UI, no gradient backdrop, no checkerboard baked into the image, no watermark. This is an artwork to sit beside huge typography, so keep the center quiet and silhouette strong. Deliver a premium square transparent-background raster image.
