/* 青禾课程表 · 单文件 HTML 打包脚本（零外部依赖）
 * 用法：node web/build.mjs
 * 把 src/ 下的 HTML、CSS、JS、woff2 字体子集与图标全部内联，
 * 生成 web/dist/qinghe-timetable-<version>.html。
 */
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)));
const src = path.join(root, 'src');
const dist = path.join(root, 'dist');
const version = '6.6.0';

const read = (p) => fs.readFileSync(path.join(src, p), 'utf8');
const b64 = (p) => fs.readFileSync(path.join(src, p)).toString('base64');

const fonts = [
  ['QhGeist', 400, 'fonts/geist_regular.woff2'],
  ['QhGeist', 500, 'fonts/geist_medium.woff2'],
  ['QhGeist', 600, 'fonts/geist_semibold.woff2'],
  ['QhNewsreader', 400, 'fonts/newsreader_regular.woff2'],
  ['QhNewsreader', 500, 'fonts/newsreader_medium.woff2']
];

const fontCss = fonts.map(([family, weight, file]) =>
  `@font-face{font-family:"${family}";font-style:normal;font-weight:${weight};font-display:swap;src:url(data:font/woff2;base64,${b64(file)}) format("woff2");}`
).join('\n');

const values = {
  '{{FONTS}}': fontCss,
  '{{CSS}}': read('app.css'),
  '{{JS_MONET}}': read('monet.js'),
  '{{JS_QR}}': read('qr.js'),
  '{{JS_POSTER}}': read('poster.js'),
  '{{JS_APP}}': read('app.js'),
  '{{ICON}}': 'data:image/png;base64,' + b64('icon.png')
};

let html = read('index.html');
for (const [key, value] of Object.entries(values)) {
  if (!html.includes(key)) throw new Error(`缺少占位符 ${key}`);
  html = html.replace(key, () => value);
}

// 校验：不留占位符、不引用任何外部资源
if (/\{\{[A-Z_]+\}\}/.test(html)) throw new Error('仍存在未替换的占位符');
const extRes = html.match(/(?:src|href)\s*=\s*["'](?!data:|#)[^"']+["']/g);
if (extRes) throw new Error('存在外部资源引用：' + extRes.join(', '));
if (/url\((?!data:|#)/.test(html)) throw new Error('CSS 中存在外部 url()');

fs.mkdirSync(dist, { recursive: true });
const out = path.join(dist, `qinghe-timetable-${version}.html`);
fs.writeFileSync(out, html, 'utf8');
console.log(`已打包 ${path.relative(root, out)} · ${(Buffer.byteLength(html) / 1024).toFixed(1)} KB · 无外部资源`);
