// 生成 Android mipmap 图标（48/72/96/144/192）
const fs = require('fs');
const path = require('path');
const zlib = require('zlib');

const CRCT = (() => {
  const t = new Int32Array(256);
  for (let n = 0; n < 256; n++) {
    let c = n;
    for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1;
    t[n] = c;
  }
  return t;
})();
function crc32(buf) {
  let c = 0xffffffff;
  for (let i = 0; i < buf.length; i++) c = CRCT[(c ^ buf[i]) & 0xff] ^ (c >>> 8);
  return (c ^ 0xffffffff) >>> 0;
}
function chunk(type, data) {
  const len = Buffer.alloc(4); len.writeUInt32BE(data.length, 0);
  const t = Buffer.from(type, 'ascii');
  const crc = Buffer.alloc(4); crc.writeUInt32BE(crc32(Buffer.concat([t, data])), 0);
  return Buffer.concat([len, t, data, crc]);
}
function encodePNG(w, h, rgba) {
  const ihdr = Buffer.alloc(13);
  ihdr.writeUInt32BE(w, 0); ihdr.writeUInt32BE(h, 4);
  ihdr[8] = 8; ihdr[9] = 6;
  const raw = Buffer.alloc((w * 4 + 1) * h);
  for (let y = 0; y < h; y++) {
    raw[y * (w * 4 + 1)] = 0;
    rgba.copy(raw, y * (w * 4 + 1) + 1, y * w * 4, (y + 1) * w * 4);
  }
  return Buffer.concat([
    Buffer.from([0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a]),
    chunk('IHDR', ihdr), chunk('IDAT', zlib.deflateSync(raw, { level: 9 })), chunk('IEND', Buffer.alloc(0))
  ]);
}
const hex = (h) => [parseInt(h.slice(1, 3), 16), parseInt(h.slice(3, 5), 16), parseInt(h.slice(5, 7), 16)];
function roundRect(px, py, x0, y0, x1, y1, r) {
  const cx = Math.max(x0 + r, Math.min(px, x1 - r));
  const cy = Math.max(y0 + r, Math.min(py, y1 - r));
  return (px - cx) ** 2 + (py - cy) ** 2 <= r * r;
}

function draw(size) {
  const SS = 3, S = size * SS, bg = hex('#2d6cf6'), white = [255, 255, 255], unit = S / 100;
  const radius = 22 * unit;
  const gx = 16 * unit, gy = 17 * unit, cellW = 18 * unit, cellH = 15 * unit;
  const gapx = 6 * unit, gapy = 6 * unit, cols = 3, rows = 3;
  const out = Buffer.alloc(size * size * 4);
  for (let y = 0; y < size; y++) {
    for (let x = 0; x < size; x++) {
      let r = 0, g = 0, b = 0, a = 0;
      for (let sy = 0; sy < SS; sy++) for (let sx = 0; sx < SS; sx++) {
        const px = x * SS + sx + 0.5, py = y * SS + sy + 0.5;
        let cr = 0, cg = 0, cb = 0, ca = 0;
        if (roundRect(px, py, 0, 0, S, S, radius)) {
          cr = bg[0]; cg = bg[1]; cb = bg[2]; ca = 255;
          for (let r2 = 0; r2 < rows; r2++) for (let c = 0; c < cols; c++) {
            const x0 = gx + c * (cellW + gapx), y0 = gy + r2 * (cellH + gapy);
            if (roundRect(px, py, x0, y0, x0 + cellW, y0 + cellH, 3.2 * unit)) {
              const dim = (r2 === rows - 1 && c === cols - 1) ? 0.55 : 1;
              cr = white[0] * dim + cr * (1 - dim);
              cg = white[1] * dim + cg * (1 - dim);
              cb = white[2] * dim + cb * (1 - dim);
            }
          }
        }
        r += cr; g += cg; b += cb; a += ca;
      }
      const n = SS * SS, i = (y * size + x) * 4;
      out[i] = Math.round(r / n); out[i + 1] = Math.round(g / n);
      out[i + 2] = Math.round(b / n); out[i + 3] = Math.round(a / n);
    }
  }
  return encodePNG(size, size, out);
}

const root = path.resolve(__dirname, '..', 'app', 'src', 'main', 'res');
const sizes = { 'mipmap-mdpi': 48, 'mipmap-hdpi': 72, 'mipmap-xhdpi': 96, 'mipmap-xxhdpi': 144, 'mipmap-xxxhdpi': 192 };
for (const [dir, size] of Object.entries(sizes)) {
  const p = path.join(root, dir);
  fs.mkdirSync(p, { recursive: true });
  fs.writeFileSync(path.join(p, 'ic_launcher.png'), draw(size));
  console.log(dir, size + 'px');
}
