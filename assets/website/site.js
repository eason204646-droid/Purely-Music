/* Purely Music Official Website Interactive Controller
 * Handles: theme toggle, bilingual ZH/EN dictionary, CoverDepth live palette,
 * AutoMix 3-band PCM transition canvas visualizer, live Lyrics preview,
 * mobile navigation drawer, and GSAP ScrollTrigger choreography.
 * Zero window scroll event listeners; full prefers-reduced-motion compliance.
 */

(function () {
  "use strict";

  const reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)").matches;
  const html = document.documentElement;

  /* ------------------------------------------------------------------------
   * 1. Bilingual Content Dictionary (ZH / EN) - zero em-dashes anywhere
   * ------------------------------------------------------------------------ */
  const i18n = {
    zh: {
      pageTitle: "Purely Music - 开源 Android 本地音乐播放器",
      navCraft: "界面设计",
      navAutoMix: "智能混音",
      navFeatures: "核心特性",
      navArch: "技术架构",
      ctaDownload: "下载安装包",
      ctaSource: "查看源码",
      heroTitlePrefix: "纯粹本地聆听，",
      heroTitleAccent: "声画如一。",
      heroSubtext:
        "开源 Android 本地音乐播放器。内置端侧智能混音、封面景深排版与双语同步歌词，不依赖云端与账号。",
      craftEyebrow: "界面工艺",
      craftTitle: "封面定调每一页空间",
      craftLead:
        "打开专辑或播放页，封面色彩自然浸润背景。专辑艺术字与实时模糊材质各安其位，把视觉焦点交还给音乐。",
      craftP1Title: "专辑艺术字提取",
      craftP1Desc:
        "直接从唱片封面提取原有字样，或导入透明文字图层作为专辑页主标题。",
      craftP2Title: "景深双层封面",
      craftP2Desc:
        "基于封面自动提取主色调与柔和景深层，播放控件与曲目列表保持清晰对比。",
      craftP3Title: "硬件实时模糊",
      craftP3Desc:
        "Android 12 及以上启用硬件加速背景模糊，旧系统平滑回退为干净半透明漫反射层。",
      paletteLabelRed: "炽红丝幕",
      paletteLabelCoast: "海岸晨光",
      automixEyebrow: "本地智能混音",
      automixTitle: "曲目衔接，如黑胶现场般连贯",
      automixLead:
        "无需上传云端，完全在手机端解码首尾 PCM 片段。自动计算节拍、乐句锚点与十二平均律和声契合度，平滑完成下一首过渡。",
      modeBeat: "节拍混音",
      modeDrop: "重拍切入",
      modeSoft: "柔和融合",
      modeQuick: "跳过静音",
      animPause: "暂停演示",
      animPlay: "播放演示",
      amStat1Label: "频段处理",
      amStat2Label: "节拍策略",
      amStat3Label: "安全回退",
      featuresTitle: "为本地乐库而生的五项核心能力",
      featuresLead:
        "从无损解码到离线隐私存储，每一处设计都服务于稳定、克制的日常听歌体验。",
      bentoLosslessTitle: "多格式无损原生解码",
      bentoLosslessDesc:
        "基于 AndroidX Media3 与 FFmpeg 扩展解码管线，流畅播放 FLAC、WAV、MP3、M4A、AAC 与 OGG 本地音频。",
      pipe1Label: "解码核心",
      pipe2Label: "音频路径",
      pipe2Val: "端侧本地直读",
      pipe3Label: "文件安全",
      pipe3Val: "原文件零改动",
      bentoArtTitle: "唱片级专辑视图",
      bentoArtDesc:
        "封面铺满页首，强调色呼应原图氛围，长按专辑即可定制专属艺术字标题。",
      bentoSoundTitle: "均衡器与空间环绕",
      bentoSoundDesc:
        "内置多频段系统均衡器、沉浸 5.1 立体音与 3D 动态环绕声场，切歌时保持音效会话连续。",
      bentoPrivacyTitle: "私有存储与一键离线",
      bentoPrivacyDesc:
        "导入的曲目、封面与歌词安全保存在应用私有目录。开启离线模式即可一键暂停全部联网请求。",
      bentoSystemTitle: "系统级媒体控制",
      bentoSystemDesc:
        "标准 MediaSession 接入锁屏、通知栏、蓝牙耳机与车载音响，配合睡眠定时器定时停止播放。",
      sysTag1: "锁屏控制",
      sysTag2: "蓝牙与车载",
      sysTag3: "睡眠定时器",
      sysTag4: "私有资料库",
      lyricsTitle: "歌词与旋律同频呼吸",
      lyricsLead:
        "解析 UTF-8 与 GBK 编码的标准 LRC 歌词，轻点任意一句即可跳转进度。按习惯自由切换排版、双语翻译与微光聚焦。",
      toggleSingle: "单行聚焦模式",
      toggleTrans: "双语歌词翻译",
      toggleGlow: "当前句微光高亮",
      lyricHint: "点击任意歌词行体验实时聚焦切换",
      archTitle: "清晰透明的现代工程底座",
      archLead:
        "完全采用 Kotlin 与 Jetpack Compose 构建，以木兰宽松许可证 Mulan PSL v2 开源，欢迎审计与参与构建。",
      cluster1Title: "音频与混音管线",
      c1i1t: "Media3 ExoPlayer + FFmpeg",
      c1i1d: "支持多格式无损音频低延迟播放与后台常驻服务。",
      c1i2t: "端侧 PCM 实时分析",
      c1i2d: "仅分析曲目首尾窗口，绝不修改原始本地音频文件。",
      c1i3t: "三频段互补交叉混音",
      c1i3d: "180Hz 低频小节交换与中频碰撞避让，配合共享限幅保护。",
      cluster2Title: "界面与交互架构",
      c2i1t: "Jetpack Compose + Material 3",
      c2i1d: "声明式界面与响应式尺寸适配，兼顾手机与平板屏幕。",
      c2i2t: "Haze 实时景深材质",
      c2i2d: "封面色彩采样驱动主题层次，完整适配系统明暗外观。",
      c2i3t: "实时中英双语切换",
      c2i3d: "设置页即时切换界面语言，无需重启应用或中断播放。",
      cluster3Title: "数据与隐私边界",
      c3i1t: "Room 本地持久化",
      c3i1d: "歌曲、专辑、自建歌单与歌词翻译缓存全部留存设备端。",
      c3i2t: "可选联网补全",
      c3i2d: "支持自配密钥获取封面与歌词翻译；不配置亦可完整离线使用。",
      c3i3t: "Mulan PSL v2 开源协议",
      c3i3d: "要求 Android 8.0 (API 26) 及以上，支持 GitHub Releases 直接获取。",
      ctaTitle: "把音乐库真正握在自己手中",
      ctaDesc:
        "下载最新 Android 安装包即刻开始，或前往 GitHub 浏览完整源码、使用文档与构建指南。",
      footerGuide: "使用说明",
      footerFeatures: "功能特性",
      footerLyrics: "歌词翻译说明",
      footerFaq: "疑难解答",
      footerLicense: "Mulan PSL v2 开源协议",
      footerMeta: "Purely Music - Android 8.0+ 开源本地音乐播放器"
    },
    en: {
      pageTitle: "Purely Music - Open-Source Android Local Music Player",
      navCraft: "Interface",
      navAutoMix: "AutoMix",
      navFeatures: "Features",
      navArch: "Architecture",
      ctaDownload: "Download APK",
      ctaSource: "View Source",
      heroTitlePrefix: "Local music, ",
      heroTitleAccent: "played purely.",
      heroSubtext:
        "Open-source Android player with on-device AutoMix transitions, cover-depth album art, and synced bilingual lyrics. Zero accounts required.",
      craftEyebrow: "Interface Craft",
      craftTitle: "Every cover shapes the room",
      craftLead:
        "Album artwork sets the tone for each screen. Custom lettering and hardware blur frame your tracks without clutter.",
      craftP1Title: "Album Title Artwork",
      craftP1Desc:
        "Extract original lettering directly from any cover or import transparent typography as the album header.",
      craftP2Title: "Dual-Layer Cover Depth",
      craftP2Desc:
        "Samples dominant hues to tint dark surfaces while keeping playback controls sharp and legible.",
      craftP3Title: "Real-Time Glass Blur",
      craftP3Desc:
        "Hardware-accelerated Haze blur on Android 12+ with a clean diffuse fallback on earlier versions.",
      paletteLabelRed: "Crimson Silk",
      paletteLabelCoast: "Coastal Dawn",
      automixEyebrow: "On-Device AutoMix",
      automixTitle: "Transitions tuned by local DSP",
      automixLead:
        "Decodes short intro and outro PCM windows directly on your phone. Matches tempo, phrase anchors, and 12-tone chroma harmony before handing off.",
      modeBeat: "Beat Mix",
      modeDrop: "Drop Mix",
      modeSoft: "Soft Blend",
      modeQuick: "Quick Handoff",
      animPause: "Pause visual",
      animPlay: "Play visual",
      amStat1Label: "Frequency Split",
      amStat2Label: "Tempo Alignment",
      amStat3Label: "Fallback Guard",
      featuresTitle: "Five essentials for local libraries",
      featuresLead:
        "Built from the ground up for people who own their audio files and care about sound and stillness.",
      bentoLosslessTitle: "Lossless multi-format playback",
      bentoLosslessDesc:
        "Powered by AndroidX Media3 and Jellyfin FFmpeg decoders for gap-free FLAC, WAV, MP3, M4A, AAC, and OGG playback.",
      pipe1Label: "Decoder Stack",
      pipe2Label: "Playback Path",
      pipe2Val: "Direct Local Read",
      pipe3Label: "File Integrity",
      pipe3Val: "Non-Destructive",
      bentoArtTitle: "Editorial album screens",
      bentoArtDesc:
        "Full-bleed artwork headers tuned to each record, with long-press tools to customize title lettering.",
      bentoSoundTitle: "Equalizer and spatial modes",
      bentoSoundDesc:
        "Multi-band system equalizer, immersive 5.1 stereo, and orbital 3D surround preserved smoothly across track transitions.",
      bentoPrivacyTitle: "Private storage and Offline Mode",
      bentoPrivacyDesc:
        "Imported audio, covers, and lyrics stay safely inside app-private storage. Flip Offline Mode to pause all network calls.",
      bentoSystemTitle: "Native Android MediaSession",
      bentoSystemDesc:
        "Full lock-screen, notification, Bluetooth headset, and car head-unit controls paired with a built-in sleep timer.",
      sysTag1: "Lock Screen",
      sysTag2: "Bluetooth & Car",
      sysTag3: "Sleep Timer",
      sysTag4: "Private Vault",
      lyricsTitle: "Lyrics that move with the phrasing",
      lyricsLead:
        "Parses UTF-8 and GBK LRC files with tap-to-seek timing. Switch layouts, bilingual translations, and active-line glow in real time.",
      toggleSingle: "Single-line focus mode",
      toggleTrans: "Bilingual translation",
      toggleGlow: "Active lyric glow",
      lyricHint: "Click any lyric line to preview synced focus",
      archTitle: "Transparent modern Android stack",
      archLead:
        "Written in Kotlin and Jetpack Compose under the Mulan PSL v2 license. Inspect every audio pipeline or build from source.",
      cluster1Title: "Audio & Mixing Pipeline",
      c1i1t: "Media3 ExoPlayer + FFmpeg",
      c1i1d: "Low-latency local decoding across lossless and compressed formats.",
      c1i2t: "Local PCM Track Analysis",
      c1i2d: "Inspects only opening and closing windows; original files remain untouched.",
      c1i3t: "3-Band Complementary Mixer",
      c1i3d: "180Hz bar-level bass swap, correlated mid ducking, and shared limiting.",
      cluster2Title: "UI & Material Architecture",
      c2i1t: "Jetpack Compose + Material 3",
      c2i1d: "Declarative layouts with responsive dimensions across phones and tablets.",
      c2i2t: "Haze Blur & Adaptive Themes",
      c2i2d: "Cover-driven depth surfaces with native light and dark appearance.",
      c2i3t: "Instant Bilingual Interface",
      c2i3d: "Switch between Chinese and English immediately without restarting playback.",
      cluster3Title: "Storage & Privacy",
      c3i1t: "Room Local Persistence",
      c3i1d: "Tracks, albums, custom playlists, and lyric caches stay strictly on-device.",
      c3i2t: "Optional Metadata Fetch",
      c3i2d: "Configure your own API key for online artwork or run 100% offline forever.",
      c3i3t: "Mulan PSL v2 Open Source",
      c3i3d: "Supports Android 8.0 (API 26)+ with signed builds on GitHub Releases.",
      ctaTitle: "Own your library again",
      ctaDesc:
        "Grab the latest Android APK from GitHub Releases or explore the complete source code and documentation.",
      footerGuide: "User Guide",
      footerFeatures: "Feature Docs",
      footerLyrics: "Lyric Translation",
      footerFaq: "Troubleshooting",
      footerLicense: "Mulan PSL v2 License",
      footerMeta: "Purely Music - Open-source Android 8.0+ local music player"
    }
  };

  /* AutoMix mode metadata grounded in AutoMixPlanner.kt & DjPcmMixer.kt */
  const autoMixModes = {
    beat: {
      zh: {
        s1v: "180Hz 低频小节交换",
        s1d: "低频在乐句边界快速切换，中频按能量相关性动态避让，避免人声混浊。",
        s2v: "±10% 节拍锁定",
        s2d: "自动对齐 8 至 32 拍长度，兼顾半速与倍速曲目，新曲保持原生速率。",
        s3v: "共享限幅与无损回退",
        s3d: "重叠段实时防削波；同专辑连播或单曲循环自动保持原样播放。"
      },
      en: {
        s1v: "180Hz Bar-Level Bass Swap",
        s1d: "Low frequencies swap cleanly on bar boundaries while correlated mids duck vocal clash.",
        s2v: "±10% Tempo Lock",
        s2d: "Aligns 8 to 32 beats including half-time/double-time matches while keeping incoming native speed.",
        s3v: "Shared Limiter Guard",
        s3d: "Protects peaks during overlap; same-album sequences and repeat-one bypass mixing automatically."
      },
      overlap: 0.56,
      bassSharpness: 0.85,
      tempoDrift: 0.04,
      handoff: 0.52
    },
    drop: {
      zh: {
        s1v: "强拍切入与三频分离",
        s1d: "检测前曲早退点与后曲强入口，在鼓点爆发瞬间果断切换低频主导权。",
        s2v: "乐句锚点对齐",
        s2d: "基于能量包络定位重拍起点，紧凑完成高能段落衔接。",
        s3v: "和声冲突检测",
        s3d: "12 音色度余弦相似度低于阈值时自动降级，避免不协和叠音。"
      },
      en: {
        s1v: "Strong-Entry Cut & 3-Band Split",
        s1d: "Detects early exit and strong entry cues so bass leadership snaps right on the drop.",
        s2v: "Phrase Anchor Alignment",
        s2d: "Locks beat anchors across energetic transitions with crisp phrase symmetry.",
        s3v: "Chroma Clash Check",
        s3d: "Skips long blends if 12-tone harmonic similarity falls below threshold."
      },
      overlap: 0.42,
      bassSharpness: 0.96,
      tempoDrift: 0.02,
      handoff: 0.44
    },
    soft: {
      zh: {
        s1v: "4.5s - 8s 柔和交叉",
        s1d: "适合环境音乐、器乐或弱节拍曲目，平滑延展尾音与前奏空间感。",
        s2v: "原速自然过渡",
        s2d: "不强行拉伸曲速，完整保留轻柔段落的呼吸感与动态余量。",
        s3v: "响度平衡修剪",
        s3d: "依据 RMS 能量自动微调进出增益，避免曲间响度突兀跳变。"
      },
      en: {
        s1v: "4.5s - 8s Smooth Crossfade",
        s1d: "Tailored for ambient, acoustic, or quiet passages with gentle spectral overlap.",
        s2v: "Native-Tempo Glide",
        s2d: "Leaves playback speed untouched to preserve delicate phrasing and dynamics.",
        s3v: "RMS Loudness Trim",
        s3d: "Balances outgoing and incoming energy smoothly to prevent sudden volume jumps."
      },
      overlap: 0.72,
      bassSharpness: 0.32,
      tempoDrift: 0.0,
      handoff: 0.5
    },
    quick: {
      zh: {
        s1v: "2.4s 紧凑交接",
        s1d: "当曲目调性差异明显或结尾含长段静音时，跳过空白直接接续下一首。",
        s2v: "静音边界裁剪",
        s2d: "精确定位可听起止点，消除曲尾冗长留白与等待感。",
        s3v: "低能量点无痕切换",
        s3d: "扫描预卷缓冲寻找最安静的瞬态邻域完成解码器交接。"
      },
      en: {
        s1v: "2.4s Tight Handoff",
        s1d: "Trims trailing silence and steps cleanly into the next track when keys diverge.",
        s2v: "Silence Boundary Trim",
        s2d: "Detects first and last audible frames to eliminate dead air between songs.",
        s3v: "Quiet-Neighborhood Handover",
        s3d: "Finds the calmest transient window inside the preroll buffer for seamless decoder handover."
      },
      overlap: 0.24,
      bassSharpness: 0.75,
      tempoDrift: 0.0,
      handoff: 0.5
    }
  };

  let currentLang = localStorage.getItem("pm_lang") || (navigator.language.startsWith("zh") ? "zh" : "en");
  let currentMode = "beat";

  /* ------------------------------------------------------------------------
   * 2. Theme Initialization & Toggle
   * ------------------------------------------------------------------------ */
  function getInitialTheme() {
    const saved = localStorage.getItem("pm_theme");
    if (saved === "dark" || saved === "light") return saved;
    return window.matchMedia("(prefers-color-scheme: dark)").matches ? "dark" : "light";
  }

  function applyTheme(theme) {
    html.setAttribute("data-theme", theme);
    localStorage.setItem("pm_theme", theme);
    const btn = document.getElementById("theme-toggle");
    if (btn) {
      btn.setAttribute("aria-label", theme === "dark" ? "Switch to light mode" : "Switch to dark mode");
    }
  }

  applyTheme(getInitialTheme());

  const themeBtn = document.getElementById("theme-toggle");
  if (themeBtn) {
    themeBtn.addEventListener("click", () => {
      const next = html.getAttribute("data-theme") === "dark" ? "light" : "dark";
      applyTheme(next);
    });
  }

  /* ------------------------------------------------------------------------
   * 3. Language Switching
   * ------------------------------------------------------------------------ */
  function applyLanguage(lang) {
    currentLang = lang === "en" ? "en" : "zh";
    localStorage.setItem("pm_lang", currentLang);
    html.lang = currentLang === "zh" ? "zh-CN" : "en";
    const dict = i18n[currentLang];
    document.title = dict.pageTitle;

    document.querySelectorAll("[data-i18n]").forEach((el) => {
      const key = el.getAttribute("data-i18n");
      if (dict[key] !== undefined) {
        el.textContent = dict[key];
      }
    });

    const langLabel = document.getElementById("lang-label");
    if (langLabel) {
      langLabel.textContent = currentLang === "zh" ? "EN" : "中";
    }

    updateAutoMixCopy();
    updatePlayToggleLabel();
  }

  const langBtn = document.getElementById("lang-toggle");
  if (langBtn) {
    langBtn.addEventListener("click", () => {
      applyLanguage(currentLang === "zh" ? "en" : "zh");
    });
  }

  /* ------------------------------------------------------------------------
   * 4. Mobile Drawer Navigation
   * ------------------------------------------------------------------------ */
  const menuBtn = document.getElementById("menu-toggle");
  const drawer = document.getElementById("mobile-drawer");
  if (menuBtn && drawer) {
    function setDrawer(open) {
      drawer.classList.toggle("is-open", open);
      drawer.setAttribute("aria-hidden", String(!open));
      menuBtn.setAttribute("aria-expanded", String(open));
      document.body.style.overflow = open ? "hidden" : "";
    }

    menuBtn.addEventListener("click", () => {
      setDrawer(!drawer.classList.contains("is-open"));
    });

    drawer.querySelectorAll("a").forEach((link) => {
      link.addEventListener("click", () => setDrawer(false));
    });

    document.addEventListener("keydown", (e) => {
      if (e.key === "Escape" && drawer.classList.contains("is-open")) {
        setDrawer(false);
        menuBtn.focus();
      }
    });
  }

  /* ------------------------------------------------------------------------
   * 5. Interactive Cover-Depth Palette Switcher
   * ------------------------------------------------------------------------ */
  const craftStage = document.getElementById("craft-stage");
  const paletteChips = document.querySelectorAll(".palette-chip");
  const palettePresets = {
    red: "rgba(255, 55, 95, 0.24)",
    coast: "rgba(56, 152, 168, 0.22)"
  };

  paletteChips.forEach((chip) => {
    chip.addEventListener("click", () => {
      const preset = chip.getAttribute("data-palette");
      paletteChips.forEach((c) => {
        const active = c === chip;
        c.classList.toggle("is-active", active);
        c.setAttribute("aria-pressed", String(active));
      });
      if (craftStage && palettePresets[preset]) {
        craftStage.style.setProperty("--stage-tint", palettePresets[preset]);
      }
    });
  });

  /* ------------------------------------------------------------------------
   * 6. AutoMix 3-Band PCM Transition Canvas Visualizer
   * ------------------------------------------------------------------------ */
  const canvas = document.getElementById("automix-canvas");
  const ctx = canvas ? canvas.getContext("2d") : null;
  let automixPlaying = !reducedMotion;
  let phase = 0;
  let rafId = null;
  let canvasVisible = true;

  function updateAutoMixCopy() {
    const info = autoMixModes[currentMode][currentLang];
    const s1v = document.getElementById("am-s1-val");
    const s1d = document.getElementById("am-s1-desc");
    const s2v = document.getElementById("am-s2-val");
    const s2d = document.getElementById("am-s2-desc");
    const s3v = document.getElementById("am-s3-val");
    const s3d = document.getElementById("am-s3-desc");
    if (s1v) s1v.textContent = info.s1v;
    if (s1d) s1d.textContent = info.s1d;
    if (s2v) s2v.textContent = info.s2v;
    if (s2d) s2d.textContent = info.s2d;
    if (s3v) s3v.textContent = info.s3v;
    if (s3d) s3d.textContent = info.s3d;
  }

  function updatePlayToggleLabel() {
    const toggleBtn = document.getElementById("automix-play-toggle");
    if (!toggleBtn) return;
    const dict = i18n[currentLang];
    toggleBtn.textContent = automixPlaying ? dict.animPause : dict.animPlay;
    toggleBtn.setAttribute("aria-pressed", String(automixPlaying));
  }

  document.querySelectorAll(".mode-tab").forEach((tab) => {
    tab.addEventListener("click", () => {
      currentMode = tab.getAttribute("data-mode") || "beat";
      document.querySelectorAll(".mode-tab").forEach((t) => {
        const active = t === tab;
        t.classList.toggle("is-active", active);
        t.setAttribute("aria-selected", String(active));
      });
      updateAutoMixCopy();
      drawAutoMixFrame();
    });
  });

  const playToggle = document.getElementById("automix-play-toggle");
  if (playToggle) {
    playToggle.addEventListener("click", () => {
      automixPlaying = !automixPlaying;
      updatePlayToggleLabel();
      if (automixPlaying && !rafId) {
        rafId = requestAnimationFrame(tickAutoMix);
      }
    });
  }

  function resizeCanvas() {
    if (!canvas) return;
    const dpr = Math.min(window.devicePixelRatio || 1, 2);
    const rect = canvas.getBoundingClientRect();
    canvas.width = Math.max(1, Math.floor(rect.width * dpr));
    canvas.height = Math.max(1, Math.floor(rect.height * dpr));
    if (ctx) ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    drawAutoMixFrame();
  }

  function smoothstep(edge0, edge1, x) {
    const t = Math.max(0, Math.min(1, (x - edge0) / Math.max(0.0001, edge1 - edge0)));
    return t * t * (3 - 2 * t);
  }

  function drawAutoMixFrame() {
    if (!canvas || !ctx) return;
    const w = canvas.clientWidth;
    const h = canvas.clientHeight;
    if (w <= 0 || h <= 0) return;

    const styles = getComputedStyle(html);
    const accent = styles.getPropertyValue("--accent").trim() || "#ff375f";
    const textPrimary = styles.getPropertyValue("--text-primary").trim() || "#f3f4f6";
    const textMuted = styles.getPropertyValue("--text-muted").trim() || "#7c8594";
    const borderSubtle = styles.getPropertyValue("--border-subtle").trim() || "rgba(255,255,255,0.1)";

    const cfg = autoMixModes[currentMode];
    ctx.clearRect(0, 0, w, h);

    const padX = Math.max(20, w * 0.05);
    const usableW = w - padX * 2;
    const centerY = h * 0.52;

    // Beat grid hairlines (represents bar anchors)
    const bars = 16;
    ctx.strokeStyle = borderSubtle;
    ctx.lineWidth = 1;
    for (let i = 0; i <= bars; i++) {
      const x = padX + (usableW * i) / bars;
      ctx.beginPath();
      ctx.moveTo(x, 28);
      ctx.lineTo(x, h - 28);
      ctx.stroke();
    }

    // Overlap zone indicator
    const mixStart = 0.5 - cfg.overlap * 0.5;
    const mixEnd = 0.5 + cfg.overlap * 0.5;
    const handoffX = padX + usableW * (mixStart + cfg.overlap * cfg.handoff);

    ctx.fillStyle = html.getAttribute("data-theme") === "dark"
      ? "rgba(255, 55, 95, 0.06)"
      : "rgba(217, 30, 72, 0.06)";
    ctx.fillRect(padX + usableW * mixStart, 28, usableW * cfg.overlap, h - 56);

    // Draw Track A (Outgoing) waveform bars
    const samples = Math.min(110, Math.max(54, Math.floor(usableW / 8)));
    const barGap = usableW / samples;
    const barW = Math.max(2, barGap * 0.52);

    for (let i = 0; i < samples; i++) {
      const u = i / (samples - 1);
      const x = padX + u * usableW;

      // Outgoing envelope (fades cleanly across overlap)
      const outEnv = 1 - smoothstep(mixStart, mixEnd, u);
      // Incoming envelope
      const inEnv = smoothstep(mixStart, mixEnd, u);

      // Synthetic musical rhythmic energy modulated by phase
      const beatWaveA = 0.45 + 0.55 * Math.abs(Math.sin(u * 26 + phase * 1.4));
      const detailA = 0.65 + 0.35 * Math.sin(u * 61 - phase * 2.1);
      const ampA = (h * 0.25) * beatWaveA * detailA * outEnv;

      const beatWaveB = 0.45 + 0.55 * Math.abs(Math.sin(u * 26 + phase * (1.4 + cfg.tempoDrift)));
      const detailB = 0.65 + 0.35 * Math.cos(u * 53 + phase * 1.8);
      const ampB = (h * 0.25) * beatWaveB * detailB * inEnv;

      if (ampA > 1.2) {
        ctx.fillStyle = html.getAttribute("data-theme") === "dark"
          ? "rgba(243, 244, 246, 0.42)"
          : "rgba(17, 19, 24, 0.30)";
        ctx.fillRect(x - barW * 0.5, centerY - ampA - 12, barW, ampA);
      }

      if (ampB > 1.2) {
        ctx.fillStyle = accent;
        ctx.globalAlpha = 0.85;
        ctx.fillRect(x - barW * 0.5, centerY + 12, barW, ampB);
        ctx.globalAlpha = 1;
      }
    }

    // Draw 180Hz Bass Exchange Curve (true S-curve from DjPcmMixer.kt)
    ctx.beginPath();
    ctx.lineWidth = 2.2;
    ctx.strokeStyle = accent;
    for (let i = 0; i <= 120; i++) {
      const u = i / 120;
      const x = padX + u * usableW;
      const halfWidth = (1 - cfg.bassSharpness) * 0.22 + 0.035;
      const swapT = smoothstep(
        mixStart + cfg.overlap * cfg.handoff - halfWidth,
        mixStart + cfg.overlap * cfg.handoff + halfWidth,
        u
      );
      const y = centerY - 26 + swapT * 52;
      if (i === 0) ctx.moveTo(x, y);
      else ctx.lineTo(x, y);
    }
    ctx.stroke();

    // Handoff marker line
    ctx.strokeStyle = textPrimary;
    ctx.lineWidth = 1.5;
    ctx.setLineDash([4, 4]);
    ctx.beginPath();
    ctx.moveTo(handoffX, 24);
    ctx.lineTo(handoffX, h - 24);
    ctx.stroke();
    ctx.setLineDash([]);

    // Minimalist axis labels
    ctx.font = "600 11px ui-monospace, SFMono-Regular, Consolas, monospace";
    ctx.fillStyle = textMuted;
    ctx.textAlign = "left";
    ctx.fillText(currentLang === "zh" ? "当前曲目 OUT" : "TRACK A OUT", padX, 20);
    ctx.textAlign = "right";
    ctx.fillStyle = accent;
    ctx.fillText(currentLang === "zh" ? "下一曲目 IN" : "TRACK B IN", padX + usableW, h - 10);
    ctx.textAlign = "center";
    ctx.fillStyle = textPrimary;
    ctx.fillText("180Hz SWAP", handoffX, 20);
  }

  function tickAutoMix() {
    if (!automixPlaying || !canvasVisible) {
      rafId = null;
      return;
    }
    phase += 0.026;
    drawAutoMixFrame();
    rafId = requestAnimationFrame(tickAutoMix);
  }

  if (canvas) {
    resizeCanvas();
    window.addEventListener("resize", resizeCanvas);

    if ("IntersectionObserver" in window) {
      const observer = new IntersectionObserver(
        (entries) => {
          canvasVisible = entries[0].isIntersecting;
          if (canvasVisible && automixPlaying && !rafId) {
            rafId = requestAnimationFrame(tickAutoMix);
          }
        },
        { threshold: 0.05 }
      );
      observer.observe(canvas);
    }
  }

  /* ------------------------------------------------------------------------
   * 7. Live Interactive Lyrics Preview
   * ------------------------------------------------------------------------ */
  const lyricsCard = document.getElementById("lyrics-card");
  const lyricLines = document.querySelectorAll(".lyric-line");
  const toggleSingle = document.getElementById("toggle-single");
  const toggleTrans = document.getElementById("toggle-trans");
  const toggleGlow = document.getElementById("toggle-glow");

  lyricLines.forEach((line) => {
    line.addEventListener("click", () => {
      lyricLines.forEach((item) => {
        const active = item === line;
        item.classList.toggle("is-active", active);
        item.setAttribute("aria-current", active ? "true" : "false");
      });
    });
  });

  function bindSwitch(btn, className, invert) {
    if (!btn || !lyricsCard) return;
    btn.addEventListener("click", () => {
      const next = btn.getAttribute("aria-pressed") !== "true";
      btn.setAttribute("aria-pressed", String(next));
      lyricsCard.classList.toggle(className, invert ? !next : next);
    });
  }

  bindSwitch(toggleSingle, "is-single", false);
  bindSwitch(toggleTrans, "hide-trans", true);
  bindSwitch(toggleGlow, "has-glow", false);

  /* ------------------------------------------------------------------------
   * 8. Subtle Animated EQ Bars in Bento Cell (paused on reduced motion)
   * ------------------------------------------------------------------------ */
  const eqBars = document.querySelectorAll(".eq-bar");
  if (eqBars.length && !reducedMotion) {
    const heights = [
      [34, 72, 54, 88, 62, 46, 78],
      [58, 44, 82, 60, 86, 52, 40],
      [42, 86, 48, 74, 50, 76, 64]
    ];
    let step = 0;
    window.setInterval(() => {
      step = (step + 1) % heights.length;
      eqBars.forEach((bar, idx) => {
        bar.style.setProperty("--bar-h", heights[step][idx] + "%");
      });
    }, 1800);
  }

  /* ------------------------------------------------------------------------
   * 9. GSAP ScrollTrigger Choreography (Zero window scroll listeners)
   * ------------------------------------------------------------------------ */
  applyLanguage(currentLang);

  if (!reducedMotion && window.gsap && window.ScrollTrigger) {
    document.documentElement.classList.add("js-ready");
    const gsap = window.gsap;
    const ScrollTrigger = window.ScrollTrigger;
    gsap.registerPlugin(ScrollTrigger);

    // Hero entrance choreography
    const heroTl = gsap.timeline({ defaults: { ease: "power3.out" } });
    heroTl
      .from(".hero-copy > *", {
        y: 26,
        opacity: 0,
        duration: 0.75,
        stagger: 0.09
      })
      .from(
        ".hero-vinyl",
        {
          scale: 0.9,
          rotation: -14,
          opacity: 0,
          duration: 1.0
        },
        "-=0.55"
      )
      .from(
        ".hero-visual .device-frame",
        {
          y: 34,
          opacity: 0,
          duration: 0.85
        },
        "-=0.75"
      );

    // Gentle scroll-scrubbed vinyl rotation on hero
    gsap.to(".hero-vinyl", {
      rotation: 28,
      ease: "none",
      scrollTrigger: {
        trigger: ".hero",
        start: "top top",
        end: "bottom top",
        scrub: 1
      }
    });

    // Dual device subtle depth parallax in Craft section
    gsap.to(".dual-devices .device-frame.is-offset", {
      y: -12,
      ease: "none",
      scrollTrigger: {
        trigger: "#craft",
        start: "top bottom",
        end: "bottom top",
        scrub: 1
      }
    });

    // Section scroll reveals
    gsap.utils.toArray("[data-reveal]").forEach((el) => {
      gsap.to(el, {
        y: 0,
        opacity: 1,
        duration: 0.72,
        ease: "power3.out",
        scrollTrigger: {
          trigger: el,
          start: "top 86%",
          once: true
        }
      });
    });
  }
})();
