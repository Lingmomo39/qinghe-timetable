/* 二维码编码器（byte 模式，纠错 M，version 1–7，纯 JS 无依赖） */
(function (global) {
  'use strict';

  // [版本] = {版本, 数据码字数, 纠错码字数, 块数}
  var SPEC = {
    1: { data: 16, ec: 10, blocks: 1 },
    2: { data: 28, ec: 16, blocks: 1 },
    3: { data: 44, ec: 26, blocks: 1 },
    4: { data: 64, ec: 18, blocks: 2 },
    5: { data: 86, ec: 24, blocks: 2 },
    6: { data: 108, ec: 16, blocks: 4 },
    7: { data: 124, ec: 18, blocks: 4 }
  };
  var ALIGN = { 1: [], 2: [6, 18], 3: [6, 22], 4: [6, 26], 5: [6, 30], 6: [6, 34], 7: [6, 22, 38] };

  var EXP = new Uint8Array(512), LOG = new Uint8Array(256);
  (function () {
    var x = 1;
    for (var i = 0; i < 255; i++) { EXP[i] = x; LOG[x] = i; x <<= 1; if (x & 0x100) x ^= 0x11d; }
    for (var j = 255; j < 512; j++) EXP[j] = EXP[j - 255];
  })();
  function gmul(a, b) { return (!a || !b) ? 0 : EXP[LOG[a] + LOG[b]]; }

  function polyMul(a, b) {
    var out = new Array(a.length + b.length - 1).fill(0);
    for (var i = 0; i < a.length; i++) for (var j = 0; j < b.length; j++) out[i + j] ^= gmul(a[i], b[j]);
    return out;
  }
  function rsGen(n) {
    var g = [1];
    for (var i = 0; i < n; i++) g = polyMul(g, [1, EXP[i]]);
    return g;
  }
  function rsEncode(data, ecLen) {
    var gen = rsGen(ecLen);
    var res = data.concat(new Array(ecLen).fill(0));
    for (var i = 0; i < data.length; i++) {
      var c = res[i];
      if (!c) continue;
      for (var j = 0; j < gen.length; j++) res[i + j] ^= gmul(gen[j], c);
    }
    return res.slice(data.length);
  }

  function utf8Bytes(str) {
    var out = [];
    for (var i = 0; i < str.length; i++) {
      var c = str.charCodeAt(i);
      if (c < 0x80) out.push(c);
      else if (c < 0x800) { out.push(0xc0 | (c >> 6), 0x80 | (c & 63)); }
      else if (c >= 0xd800 && c <= 0xdbff) {
        var c2 = str.charCodeAt(++i);
        var cp = 0x10000 + ((c - 0xd800) << 10) + (c2 - 0xdc00);
        out.push(0xf0 | (cp >> 18), 0x80 | ((cp >> 12) & 63), 0x80 | ((cp >> 6) & 63), 0x80 | (cp & 63));
      } else { out.push(0xe0 | (c >> 12), 0x80 | ((c >> 6) & 63), 0x80 | (c & 63)); }
    }
    return out;
  }

  function trimUtf8(bytes, max) {
    var out = [], i = 0;
    while (i < bytes.length) {
      var b = bytes[i];
      var len = b < 0x80 ? 1 : (b >> 5) === 0x6 ? 2 : (b >> 4) === 0xe ? 3 : 4;
      if (out.length + len > max) break;
      for (var k = 0; k < len; k++) out.push(bytes[i + k]);
      i += len;
    }
    return out;
  }

  function bitLen(n) { var l = 0; while (n) { l++; n >>>= 1; } return l; }
  var G15 = 0x537;
  var G18 = 0x1f25;
  function bch(d, g, shift) {
    var v = d << shift;
    while (bitLen(v) - bitLen(g) >= 0) v ^= g << (bitLen(v) - bitLen(g));
    return (d << shift) | v;
  }
  function maskFn(p, r, c) {
    switch (p) {
      case 0: return (r + c) % 2 === 0;
      case 1: return r % 2 === 0;
      case 2: return c % 3 === 0;
      case 3: return (r + c) % 3 === 0;
      case 4: return (Math.floor(r / 2) + Math.floor(c / 3)) % 2 === 0;
      case 5: return ((r * c) % 2 + (r * c) % 3) === 0;
      case 6: return (((r * c) % 2 + (r * c) % 3) % 2) === 0;
      default: return (((r + c) % 2 + (r * c) % 3) % 2) === 0;
    }
  }

  function build(text) {
    var bytes = utf8Bytes(text);
    var ver = 1;
    while (ver <= 7 && SPEC[ver].data < bytes.length + 2) ver++;
    if (ver > 7) ver = 7;
    bytes = trimUtf8(bytes, SPEC[ver].data - 2);

    var spec = SPEC[ver];
    var size = 17 + 4 * ver;

    // ---- 位流 ----
    var bits = [];
    function put(v, len) { for (var i = len - 1; i >= 0; i--) bits.push((v >> i) & 1); }
    put(4, 4);
    put(bytes.length, 8);
    for (var i = 0; i < bytes.length; i++) put(bytes[i], 8);
    var capBits = spec.data * 8;
    for (var t = 0; t < 4 && bits.length < capBits; t++) bits.push(0);
    while (bits.length % 8) bits.push(0);
    var dc = [];
    for (var b = 0; b < bits.length; b += 8) {
      var byteV = 0;
      for (var k = 0; k < 8; k++) byteV = (byteV << 1) | bits[b + k];
      dc.push(byteV);
    }
    while (dc.length < spec.data) dc.push(dc.length % 2 === 0 ? 0xec : 0x11);

    // ---- 分块 + 纠错 ----
    var per = Math.floor(spec.data / spec.blocks);
    var extra = spec.data % spec.blocks;
    var blocks = [], pos = 0;
    for (var bi = 0; bi < spec.blocks; bi++) {
      var len = per + (bi < extra ? 1 : 0);
      var arr = dc.slice(pos, pos + len);
      pos += len;
      blocks.push({ data: arr, ec: rsEncode(arr, spec.ec) });
    }
    var final = [];
    var maxD = Math.max.apply(null, blocks.map(function (x) { return x.data.length; }));
    for (var i2 = 0; i2 < maxD; i2++) blocks.forEach(function (bl) { if (i2 < bl.data.length) final.push(bl.data[i2]); });
    for (var i3 = 0; i3 < spec.ec; i3++) blocks.forEach(function (bl) { final.push(bl.ec[i3]); });

    // ---- 矩阵 ----
    var mods = [];
    for (var r = 0; r < size; r++) { mods.push(new Array(size).fill(null)); }
    function finder(row, col) {
      for (var rr = -1; rr <= 7; rr++) for (var cc = -1; cc <= 7; cc++) {
        var R = row + rr, C = col + cc;
        if (R < 0 || R >= size || C < 0 || C >= size) continue;
        mods[R][C] = (rr >= 0 && rr <= 6 && (cc === 0 || cc === 6)) ||
          (cc >= 0 && cc <= 6 && (rr === 0 || rr === 6)) ||
          (rr >= 2 && rr <= 4 && cc >= 2 && cc <= 4);
      }
    }
    finder(0, 0); finder(0, size - 7); finder(size - 7, 0);

    var alignPos = ALIGN[ver];
    for (var a = 0; a < alignPos.length; a++) {
      for (var b2 = 0; b2 < alignPos.length; b2++) {
        var ar = alignPos[a], ac = alignPos[b2];
        if (mods[ar][ac] !== null) continue;
        for (var rr2 = -2; rr2 <= 2; rr2++) for (var cc2 = -2; cc2 <= 2; cc2++) {
          mods[ar + rr2][ac + cc2] = (rr2 === -2 || rr2 === 2 || cc2 === -2 || cc2 === 2 || (rr2 === 0 && cc2 === 0));
        }
      }
    }

    for (var tr = 8; tr < size - 8; tr++) if (mods[tr][6] === null) mods[tr][6] = tr % 2 === 0;
    for (var tc = 8; tc < size - 8; tc++) if (mods[6][tc] === null) mods[6][tc] = tc % 2 === 0;

    if (ver >= 7) {
      var vbits = bch(ver, G18, 12);
      for (var vi = 0; vi < 18; vi++) {
        var bit = ((vbits >> vi) & 1) === 1;
        mods[Math.floor(vi / 3)][vi % 3 + size - 11] = bit;
        mods[vi % 3 + size - 11][Math.floor(vi / 3)] = bit;
      }
    }

    function placeFormat(mask) {
      var data = (0 << 3) | mask; // 纠错等级 M = 00
      var bitsF = bch(data, G15, 10);
      for (var i = 0; i < 15; i++) {
        var m = ((bitsF >> i) & 1) === 1;
        if (i < 6) mods[i][8] = m;
        else if (i < 8) mods[i + 1][8] = m;
        else mods[size - 15 + i][8] = m;

        if (i < 8) mods[8][size - i - 1] = m;
        else if (i < 9) mods[8][15 - i - 1 + 1] = m;
        else mods[8][15 - i - 1] = m;
      }
      mods[size - 8][8] = true;
    }

    function mapData(mask) {
      var inc = -1, row = size - 1, bitIndex = 7, byteIndex = 0;
      for (var col = size - 1; col > 0; col -= 2) {
        if (col === 6) col--;
        for (;;) {
          for (var c2 = 0; c2 < 2; c2++) {
            if (mods[row][col - c2] === null) {
              var dark = false;
              if (byteIndex < final.length) dark = ((final[byteIndex] >>> bitIndex) & 1) === 1;
              if (maskFn(mask, row, col - c2)) dark = !dark;
              mods[row][col - c2] = dark;
              bitIndex--;
              if (bitIndex === -1) { byteIndex++; bitIndex = 7; }
            }
          }
          row += inc;
          if (row < 0 || row >= size) { row -= inc; inc = -inc; break; }
        }
      }
    }

    function penalty() {
      var p = 0, i, j;
      // 规则1：连续同色
      for (i = 0; i < size; i++) {
        var runC = 1, runR = 1;
        for (j = 1; j < size; j++) {
          if (mods[i][j] === mods[i][j - 1]) runC++; else { if (runC >= 5) p += 3 + (runC - 5); runC = 1; }
          if (mods[j][i] === mods[j - 1][i]) runR++; else { if (runR >= 5) p += 3 + (runR - 5); runR = 1; }
        }
        if (runC >= 5) p += 3 + (runC - 5);
        if (runR >= 5) p += 3 + (runR - 5);
      }
      // 规则2：2x2 同色块
      for (i = 0; i < size - 1; i++) for (j = 0; j < size - 1; j++) {
        var v = mods[i][j];
        if (v === mods[i][j + 1] && v === mods[i + 1][j] && v === mods[i + 1][j + 1]) p += 3;
      }
      // 规则3：1:1:3:1:1 图案
      var pat = [true, false, true, true, true, false, true];
      for (i = 0; i < size; i++) {
        for (j = 0; j + 7 <= size; j++) {
          var okH = true, okV = true;
          for (var k2 = 0; k2 < 7; k2++) {
            if (mods[i][j + k2] !== pat[k2]) okH = false;
            if (mods[j + k2][i] !== pat[k2]) okV = false;
          }
          if (okH || okV) p += 40;
        }
      }
      // 规则4：深色比例
      var dark = 0;
      for (i = 0; i < size; i++) for (j = 0; j < size; j++) if (mods[i][j]) dark++;
      var ratio = dark / (size * size) * 100;
      p += Math.floor(Math.abs(ratio - 50) / 5) * 10;
      return p;
    }

    var best = 0, bestP = Infinity, bestMods = null;
    for (var mask = 0; mask < 8; mask++) {
      var copy = mods.map(function (row2) { return row2.slice(); });
      var saved = mods;
      mods = copy;
      placeFormat(mask);
      mapData(mask);
      var pv = penalty();
      if (pv < bestP) { bestP = pv; best = mask; bestMods = copy.map(function (r3) { return r3.slice(); }); }
      mods = saved;
    }
    mods = bestMods;

    return { size: size, modules: mods, version: ver, mask: best };
  }

  global.QR = { build: build };
})(window);
