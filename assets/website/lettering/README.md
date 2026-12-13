# 专辑艺术字素材

[专题页](../../../artwork.html)用 16 张流行唱片演示不同的笔画、排版和配色。包含专辑、EP 和单曲，顺序按字形与色彩安排。标题直接取自各张唱片的封面。页面底部的「提取方式与封面来源」可查看所有出处。

## 生成方式

1. 在 JVM 上运行项目 [AlbumArtwork.kt](../../../app/src/main/java/com/music/purelymusic/ui/utils/AlbumArtwork.kt) 中的 `extractAlbumTitle`，配合 [AlbumTitleBackground.kt](../../../app/src/main/java/com/music/purelymusic/ui/utils/AlbumTitleBackground.kt)、[AlbumTitleInk.kt](../../../app/src/main/java/com/music/purelymusic/ui/utils/AlbumTitleInk.kt) 和 [AlbumTitleMatte.kt](../../../app/src/main/java/com/music/purelymusic/ui/utils/AlbumTitleMatte.kt)。本次离线提取使用临时的 JVM 适配层，以 BufferedImage 和 ImageIO 读写像素，提供提取所需的 Bitmap、Color、Point 和 Rect 接口。
2. 从原始封面手动选区。下表的坐标以左上为原点，用千分比记录。横坐标乘原图宽度、纵坐标乘原图高度，除以 1000 后四舍五入到像素。选区为左、上、右、下，取色点为横、纵坐标。「自动」对应 `foreground = null`，强度直接传给 `strength`。
3. 将返回的 `artwork` 输出成带透明通道的 PNG，再无损转为 `records/<标识>-title.webp`。另将封面压缩成 `records/<标识>.webp`。提取用的是压缩前的图像，重新解码展示用的 WebP 可能产生细微差别。
4. 网页使用预先生成的透明字形。切换填充色时，CSS 通过透明通道显示选定颜色。首屏虚线框标明原图选区，实际框选操作在 Android 应用中完成。

## 选区与来源

| 标识 | 唱片及封面资料 | 原图像素 | 选区 | 强度 | 取色点 |
| --- | --- | --- | --- | --- | --- |
| `orange` | [ENHYPEN《ORANGE BLOOD》](https://commons.wikimedia.org/wiki/File:Enhypen_-_Orange_Blood.png) · [使用图源](https://beliftlab.com/artist/discography/ENHYPEN/7) | 570 × 570 | 95 106 901 485 | 0.82 | 277 239 |
| `jay` | [周杰伦《七里香》](https://music.apple.com/us/album/%E4%B8%83%E9%87%8C%E9%A6%99/1721450027) | 1200 × 1200 | 50 627 512 804 | 0.5 | 自动 |
| `lover` | [Taylor Swift《Lover》](https://www.universal-music.de/taylorswift/musik/lover-562536) · [使用图源](https://taylorswift.lnk.to/LoverTw) | 3900 × 3900 | 304 68 703 291 | 0.57 | 自动 |
| `deadline` | [BLACKPINK《DEADLINE》](https://commons.wikimedia.org/wiki/File:Deadline_(EP).png) | 960 × 960 | 48 777 944 950 | 0.62 | 自动 |
| `brat` | [Charli xcx《BRAT》](https://commons.wikimedia.org/wiki/File:Charli_XCX_-_Brat_(album_cover).png) | 960 × 960 | 236 306 764 700 | 0.99 | 自动 |
| `dynamite` | [BTS《Dynamite》](https://commons.wikimedia.org/wiki/File:BTS_-_Dynamite_(official_cover).png) · [使用图源](https://ibighit.com/legacy/bts/dynamite-en.html) | 540 × 538 | 106 387 890 504 | 0.51 | 自动 |
| `1989` | [Taylor Swift《1989》](https://colliderecords.com/products/swift-taylor-1989-vinyl) | 1115 × 1115 | 55 826 944 993 | 0.55 | 自动 |
| `piano` | [Billy Joel《Piano Man》](https://commons.wikimedia.org/wiki/File:Billy_Joel_-_Piano_Man.jpg) | 864 × 864 | 264 29 777 136 | 0.8 | 418 74 |
| `velvet` | [Lana Del Rey《Blue Velvet》](https://commons.wikimedia.org/wiki/File:Lana_Del_Rey_Blue_Velvet_Cover.jpeg) | 960 × 960 | 50 289 920 718 | 0.50 | 自动 |
| `reputation` | [Taylor Swift《reputation》](https://music.apple.com/us/album/reputation/1440933849) | 1200 × 1200 | 23 73 339 178 | 0.6 | 自动 |
| `ive` | [IVE《I’ve IVE》](https://commons.wikimedia.org/wiki/File:Ive_-_I%27ve_Ive.png) | 960 × 960 | 103 181 896 602 | 0.79 | 147 281 |
| `pure` | [Lorde《Pure Heroine》](https://commons.wikimedia.org/wiki/File:Lorde_Pure_Heroine_(hq).jpg) | 960 × 960 | 55 480 944 868 | 0.84 | 275 578 |
| `photo` | [Ed Sheeran《Photograph》](https://commons.wikimedia.org/wiki/File:Photograph_(Ed_Sheeran_song)_cover.png) | 640 × 640 | 19 23 980 956 | 0.85 | 218 105 |
| `beyonce` | [Beyoncé《BEYONCÉ》](https://commons.wikimedia.org/wiki/File:Beyonce_album.png) | 600 × 600 | 263 389 734 620 | 0.50 | 自动 |
| `red` | [Taylor Swift《Red》](https://music.apple.com/us/album/red/1440935340) | 1200 × 1200 | 57 619 331 830 | 0.24 | 自动 |
| `carpenters` | [Carpenters《Carpenters》](https://commons.wikimedia.org/wiki/File:Carpenters%27_1971_self-titled_album.jpg) | 640 × 640 | 188 215 795 487 | 0.94 | 283 352 |

《七里香》保留中文题字和下方的 Jay 署名。《1989》选用 2014 年版封面，保留拍立得底部的笔迹。《Red》只选取红色标题。《BRAT》封面本身有模糊效果。《Dynamite》仅提取中间一行以保留多色线条。

《Lover》使用[专辑发行页](https://taylorswift.lnk.to/LoverTw)的 [3900 × 3900 封面](https://linkstorage.linkfire.com/medialinks/images/612dea5f-3a2c-4745-aea1-8163bc19699f/artwork.jpg)进行离线提取，字形为 1452 × 731，保留原图的闪粉纹理。网页另存 1200 × 1200 的封面用于展示。Android 端默认按 1280 像素加载封面，提取细节会随输入尺寸变化。

《七里香》《Red》《reputation》的封面来自 Apple Music，《1989》使用 Collide Records 展示的英国版封面。其余 11 张的封面资料链接指向 Wikimedia Commons 的文件说明页，收录时这些页面的许可字段标为 Public domain。其中两张使用另列图源的较大图片。封面、字样和标识的权利归各自权利人所有，复用前请核对相应来源和使用条件。

## 更新图集

在 [artwork.html](../../../artwork.html) 中维护每个 `.edition` 的图片、标题、署名、`data-crop`、`data-note` 和两种背景色。深色字形加 `data-light`，可让预览使用浅色底。首项变动时同步首屏默认图像和样式。首页和专题文案中的数量、图集来源及本表需一起更新。文件标识使用小写英文字母或数字，构建脚本会复制对应的 WebP。详见[部署与字体维护](../README.md)。
