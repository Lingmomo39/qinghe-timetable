/* 海报绘制 + 各种格式导出 */
(function (global) {
  'use strict';

  var W = 1600, H = 1200;

  var THEMES = {
    sakura: {
      name: '樱花粉', bg: '#f7d9dc', card: '#ffffff', cloud: '#e9929b', title: '#ffffff',
      text: '#a8595a', line: '#f0b8bd', rowAlt: '#fff7f7',
      heads: ['#a8d8e8', '#f2cf6b', '#a9d49f', '#e9a7b7', '#f2cf6b'],
      ink: '#9c5b5e'
    },
    mint: {
      name: '薄荷绿', bg: '#d7ece4', card: '#ffffff', cloud: '#7fbfa8', title: '#ffffff',
      text: '#2f6b58', line: '#bfe0d3', rowAlt: '#f6fcf9',
      heads: ['#a9d9c4', '#f0d78c', '#9fc9e8', '#e5b6c8', '#b8d9a8'],
      ink: '#37695a'
    },
    cream: {
      name: '奶油黄', bg: '#fdf0d5', card: '#ffffff', cloud: '#e9b872', title: '#ffffff',
      text: '#8a6224', line: '#f0dcb0', rowAlt: '#fffcf4',
      heads: ['#f3d59a', '#e9c46a', '#cbdba4', '#eec7b4', '#f3d59a'],
      ink: '#8a6224'
    },
    lavender: {
      name: '薰衣草', bg: '#e6dff2', card: '#ffffff', cloud: '#a48fd0', title: '#ffffff',
      text: '#5c4a80', line: '#d6c9ea', rowAlt: '#faf8ff',
      heads: ['#c9bcea', '#f0cfa0', '#b6d3ea', '#e7bcd4', '#c9bcea'],
      ink: '#5c4a80'
    },
    night: {
      name: '深夜高级', bg: '#111419', card: '#181c24', cloud: '#c9a86a', title: '#f2ead9',
      text: '#e9e3d6', line: '#2b313d', rowAlt: '#1d222b', heading: '#c9a86a',
      heads: ['#2a303c'], ink: '#f2ead9', accent: '#c9a86a'
    },
    mono: {
      name: '极简留白', bg: '#ffffff', card: '#ffffff', cloud: '#111418', title: '#111418',
      text: '#111418', line: '#e8e8e8', rowAlt: '#fbfbfb', heading: '#111418',
      heads: ['#f1f2f4'], ink: '#111418', accent: '#111418'
    },
    ink: {
      name: '国风宣纸', bg: '#f4efe4', card: '#fffdf7', cloud: '#b08d6a', title: '#2b2b2b',
      text: '#3c3a36', line: '#ded3bf', rowAlt: '#faf6ec', heading: '#8b3a2f',
      heads: ['#c9b79c', '#d8c9ad', '#bfae94', '#cdbda2', '#c9b79c'],
      ink: '#4a4139', accent: '#8b3a2f'
    },
    ocean: {
      name: '科技蓝', bg: '#0b1626', card: '#101d30', cloud: '#4fb8e8', title: '#bfe9ff',
      text: '#dbeaf8', line: '#1d3350', rowAlt: '#132339', heading: '#4fb8e8',
      heads: ['#16304d'], ink: '#bfe9ff', accent: '#4fb8e8'
    }
  };

  /* 风格模板：版式 + 配色 + 装饰 */
  var STYLES = {
    sakura:  { name: '樱花手绘', layout: 'card', palette: 'sakura', decor: true },
    cream:   { name: '奶油暖调', layout: 'card', palette: 'cream', decor: true },
    ink:     { name: '国风宣纸', layout: 'card', palette: 'ink', decor: true },
    table:   { name: '简洁表格', layout: 'table', palette: 'sakura' },
    mint:    { name: '薄荷清爽', layout: 'table', palette: 'mint' },
    minimal: { name: '极简留白', layout: 'minimal', palette: 'mono' },
    elegant: { name: '高级深色', layout: 'elegant', palette: 'night' },
    ocean:   { name: '科技蓝', layout: 'elegant', palette: 'ocean' },
    custom:  { name: '自定义', layout: 'custom' }
  };

  function rr(ctx, x, y, w, h, r) {
    ctx.beginPath();
    ctx.moveTo(x + r, y);
    ctx.arcTo(x + w, y, x + w, y + h, r);
    ctx.arcTo(x + w, y + h, x, y + h, r);
    ctx.arcTo(x, y + h, x, y, r);
    ctx.arcTo(x, y, x + w, y, r);
    ctx.closePath();
  }

  function spaced(ctx, text, cx, y, gap) {
    var chars = String(text).split('');
    var total = 0, i;
    for (i = 0; i < chars.length; i++) total += ctx.measureText(chars[i]).width + (i ? gap : 0);
    var x = cx - total / 2;
    for (i = 0; i < chars.length; i++) {
      ctx.fillText(chars[i], x, y);
      x += ctx.measureText(chars[i]).width + gap;
    }
  }

  function cloud(ctx, cx, cy, w, h, color) {
    ctx.fillStyle = color;
    var r = h * 0.4;
    rr(ctx, cx - w * 0.44, cy - r * 0.5, w * 0.88, r * 1.55, r * 0.7);
    ctx.fill();
    var bumps = [[-0.27, 0.05, 0.82], [-0.05, -0.4, 1.0], [0.2, -0.18, 0.86], [0.36, 0.14, 0.62]];
    for (var i = 0; i < bumps.length; i++) {
      ctx.beginPath();
      ctx.arc(cx + w * bumps[i][0], cy + h * bumps[i][1], r * bumps[i][2], 0, Math.PI * 2);
      ctx.fill();
    }
  }

  function drawClock(ctx, x, y, r, th) {
    ctx.save();
    ctx.fillStyle = '#fff';
    ctx.beginPath(); ctx.arc(x, y, r, 0, Math.PI * 2); ctx.fill();
    ctx.strokeStyle = '#9aa8c8'; ctx.lineWidth = 6; ctx.stroke();
    ctx.fillStyle = '#8f9bb8';
    for (var i = 0; i < 12; i++) {
      var a = i / 12 * Math.PI * 2;
      ctx.beginPath();
      ctx.arc(x + Math.cos(a) * r * 0.82, y + Math.sin(a) * r * 0.82, 4, 0, Math.PI * 2);
      ctx.fill();
    }
    ctx.strokeStyle = '#2b3550'; ctx.lineWidth = 8; ctx.lineCap = 'round';
    ctx.beginPath(); ctx.moveTo(x, y); ctx.lineTo(x + r * 0.42, y - r * 0.3); ctx.stroke();
    ctx.beginPath(); ctx.moveTo(x, y); ctx.lineTo(x - r * 0.12, y + r * 0.55); ctx.stroke();
    ctx.beginPath(); ctx.arc(x, y, 7, 0, Math.PI * 2); ctx.fillStyle = '#2b3550'; ctx.fill();
    ctx.restore();
  }

  function drawDog(ctx, x, y, s) {
    ctx.save();
    ctx.translate(x, y);
    ctx.fillStyle = '#f0d9a8';
    ctx.beginPath(); ctx.ellipse(0, 0, 62 * s, 40 * s, 0, 0, Math.PI * 2); ctx.fill();
    ctx.beginPath(); ctx.ellipse(78 * s, -12 * s, 34 * s, 32 * s, 0, 0, Math.PI * 2); ctx.fill();
    ctx.fillStyle = '#e3c48c';
    ctx.beginPath(); ctx.ellipse(52 * s, -40 * s, 15 * s, 20 * s, -0.5, 0, Math.PI * 2); ctx.fill();
    ctx.beginPath(); ctx.ellipse(96 * s, -40 * s, 15 * s, 20 * s, 0.5, 0, Math.PI * 2); ctx.fill();
    ctx.fillStyle = '#fff';
    ctx.beginPath(); ctx.arc(86 * s, -16 * s, 5 * s, 0, Math.PI * 2); ctx.fill();
    ctx.beginPath(); ctx.arc(104 * s, -16 * s, 5 * s, 0, Math.PI * 2); ctx.fill();
    ctx.fillStyle = '#2b3550';
    ctx.beginPath(); ctx.arc(87 * s, -16 * s, 2.4 * s, 0, Math.PI * 2); ctx.fill();
    ctx.beginPath(); ctx.arc(105 * s, -16 * s, 2.4 * s, 0, Math.PI * 2); ctx.fill();
    ctx.beginPath(); ctx.ellipse(110 * s, 0, 7 * s, 5 * s, 0, 0, Math.PI * 2); ctx.fill();
    ctx.strokeStyle = '#e3c48c'; ctx.lineWidth = 12 * s; ctx.lineCap = 'round';
    ctx.beginPath(); ctx.moveTo(-56 * s, -8 * s); ctx.quadraticCurveTo(-96 * s, -46 * s, -70 * s, -62 * s); ctx.stroke();
    ctx.restore();
  }

  function drawPencils(ctx, x, y, s) {
    ctx.save();
    ctx.translate(x, y);
    ctx.fillStyle = '#f2b3b8';
    ctx.beginPath();
    ctx.moveTo(-55 * s, -10 * s); ctx.lineTo(55 * s, -10 * s);
    ctx.lineTo(42 * s, 62 * s); ctx.lineTo(-42 * s, 62 * s); ctx.closePath(); ctx.fill();
    var colors = ['#8fd0e8', '#f3c96b', '#a9d49f', '#e9a7b7'];
    for (var i = 0; i < 4; i++) {
      ctx.save();
      ctx.translate(-33 * s + i * 22 * s, 0);
      ctx.rotate((i - 1.5) * 0.12);
      ctx.fillStyle = colors[i];
      ctx.fillRect(-7 * s, -86 * s, 14 * s, 88 * s);
      ctx.beginPath();
      ctx.moveTo(-7 * s, -86 * s); ctx.lineTo(0, -104 * s); ctx.lineTo(7 * s, -86 * s); ctx.fill();
      ctx.restore();
    }
    ctx.restore();
  }

  function drawCactus(ctx, x, y, s) {
    ctx.save(); ctx.translate(x, y);
    ctx.fillStyle = '#8fc79a';
    rr(ctx, -22 * s, -80 * s, 44 * s, 110 * s, 22 * s); ctx.fill();
    rr(ctx, 24 * s, -52 * s, 22 * s, 34 * s, 11 * s); ctx.fill();
    ctx.fillStyle = '#f2b3b8';
    rr(ctx, -40 * s, 26 * s, 80 * s, 54 * s, 12 * s); ctx.fill();
    ctx.fillStyle = '#fff';
    for (var i = -1; i <= 1; i++) {
      ctx.beginPath(); ctx.arc(i * 20 * s, 52 * s, 6 * s, 0, Math.PI * 2); ctx.fill();
    }
    ctx.restore();
  }

  function drawBook(ctx, x, y, s) {
    ctx.save(); ctx.translate(x, y);
    ctx.fillStyle = '#fff';
    ctx.strokeStyle = '#c9d4e8'; ctx.lineWidth = 4;
    ctx.beginPath();
    ctx.moveTo(0, 0); ctx.quadraticCurveTo(-50 * s, -22 * s, -96 * s, -6 * s);
    ctx.lineTo(-96 * s, 52 * s); ctx.quadraticCurveTo(-50 * s, 36 * s, 0, 58 * s);
    ctx.closePath(); ctx.fill(); ctx.stroke();
    ctx.beginPath();
    ctx.moveTo(0, 0); ctx.quadraticCurveTo(50 * s, -22 * s, 96 * s, -6 * s);
    ctx.lineTo(96 * s, 52 * s); ctx.quadraticCurveTo(50 * s, 36 * s, 0, 58 * s);
    ctx.closePath(); ctx.fill(); ctx.stroke();
    ctx.strokeStyle = '#aab8d4'; ctx.lineWidth = 3;
    for (var i = 0; i < 4; i++) {
      ctx.beginPath(); ctx.moveTo(-80 * s, -2 * s + i * 12 * s); ctx.lineTo(-16 * s, 8 * s + i * 12 * s); ctx.stroke();
      ctx.beginPath(); ctx.moveTo(16 * s, 8 * s + i * 12 * s); ctx.lineTo(80 * s, -2 * s + i * 12 * s); ctx.stroke();
    }
    ctx.restore();
  }

  function drawStar(ctx, x, y, r, color) {
    ctx.save(); ctx.fillStyle = color;
    ctx.beginPath();
    for (var i = 0; i < 10; i++) {
      var ang = -Math.PI / 2 + i * Math.PI / 5;
      var rad = i % 2 ? r * 0.45 : r;
      ctx.lineTo(x + Math.cos(ang) * rad, y + Math.sin(ang) * rad);
    }
    ctx.closePath(); ctx.fill(); ctx.restore();
  }

  function drawHeart(ctx, x, y, r, color) {
    ctx.save(); ctx.fillStyle = color;
    ctx.beginPath();
    ctx.moveTo(x, y + r * 0.7);
    ctx.bezierCurveTo(x - r * 1.4, y - r * 0.4, x - r * 0.5, y - r * 1.2, x, y - r * 0.35);
    ctx.bezierCurveTo(x + r * 0.5, y - r * 1.2, x + r * 1.4, y - r * 0.4, x, y + r * 0.7);
    ctx.fill(); ctx.restore();
  }

  function drawFlower(ctx, x, y, r, color) {
    ctx.save(); ctx.fillStyle = color;
    for (var i = 0; i < 5; i++) {
      var a = i / 5 * Math.PI * 2;
      ctx.beginPath();
      ctx.ellipse(x + Math.cos(a) * r * 0.75, y + Math.sin(a) * r * 0.75, r * 0.55, r * 0.45, a, 0, Math.PI * 2);
      ctx.fill();
    }
    ctx.fillStyle = '#fff';
    ctx.beginPath(); ctx.arc(x, y, r * 0.3, 0, Math.PI * 2); ctx.fill();
    ctx.restore();
  }

  function drawDecor(ctx, th) {
    ctx.save();
    // 小云
    cloud(ctx, 1330, 150, 190, 90, 'rgba(255,255,255,.75)');
    cloud(ctx, 250, 1050, 220, 100, 'rgba(255,255,255,.6)');
    // 纸飞机线
    ctx.strokeStyle = 'rgba(255,255,255,.8)'; ctx.lineWidth = 4;
    ctx.beginPath();
    ctx.moveTo(1290, 90); ctx.quadraticCurveTo(1180, 130, 1105, 95); ctx.stroke();
    // 彩旗
    var flagX = 1150, cols = ['#a8d8e8', '#f2cf6b', '#a9d49f', '#e9a7b7'];
    ctx.strokeStyle = 'rgba(160,140,150,.5)'; ctx.lineWidth = 3;
    ctx.beginPath(); ctx.moveTo(1100, 40); ctx.quadraticCurveTo(1250, 70, 1400, 30); ctx.stroke();
    for (var i = 0; i < 5; i++) {
      var bx = 1130 + i * 56, by = 52 + Math.sin(i) * 6;
      ctx.fillStyle = cols[i % 4];
      ctx.beginPath(); ctx.moveTo(bx, by); ctx.lineTo(bx + 44, by + 6); ctx.lineTo(bx + 22, by + 54); ctx.closePath(); ctx.fill();
    }
    drawClock(ctx, 110, 130, 78, th);
    drawDog(ctx, 260, 175, 1);
    drawPencils(ctx, 1450, 300, 0.85);
    drawCactus(ctx, 240, 1050, 1);
    drawFlower(ctx, 520, 1110, 46, '#ef9aa1');
    drawBook(ctx, 1230, 1070, 0.95);
    drawStar(ctx, 1490, 940, 40, '#f2cf6b');
    drawHeart(ctx, 1470, 560, 34, '#f0a8b0');
    // 紫星球
    ctx.fillStyle = '#b9a8e0';
    ctx.beginPath(); ctx.arc(120, 860, 46, 0, Math.PI * 2); ctx.fill();
    ctx.strokeStyle = '#b9a8e0'; ctx.lineWidth = 5;
    ctx.beginPath(); ctx.ellipse(120, 860, 74, 24, -0.35, 0, Math.PI * 2); ctx.stroke();
    ctx.restore();
  }

  function drawPoster(cv, cfg, palette) {
    var th = palette || THEMES[cfg.theme] || THEMES.sakura;
    cv.width = W; cv.height = H;
    var ctx = cv.getContext('2d');
    ctx.clearRect(0, 0, W, H);

    ctx.fillStyle = th.bg;
    ctx.fillRect(0, 0, W, H);

    if (cfg.decor !== false) drawDecor(ctx, th);

    // 白纸
    ctx.save();
    ctx.shadowColor = 'rgba(120,90,95,.18)';
    ctx.shadowBlur = 40;
    ctx.shadowOffsetY = 12;
    ctx.fillStyle = th.card;
    rr(ctx, 90, 200, 1420, 900, 44);
    ctx.fill();
    ctx.restore();

    // 云 + 标题
    var cx = 800, cy = 128;
    if (cfg.decor !== false) {
      cloud(ctx, cx - 60, cy - 6, 700, 200, th.cloud);
      cloud(ctx, cx + 300, cy + 6, 260, 120, th.cloud);
      cloud(ctx, cx - 380, cy + 4, 300, 130, th.cloud);
    } else {
      ctx.fillStyle = th.cloud;
      rr(ctx, 340, 60, 920, 130, 65); ctx.fill();
    }
    ctx.fillStyle = th.title;
    ctx.font = '700 96px "PingFang SC","HarmonyOS Sans SC","Microsoft YaHei",sans-serif';
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    spaced(ctx, cfg.title || '课 程 表', cx, cy + 4, 10);

    // 表格
    var left = 150, top = 300, right = 1450, bottom = 1020;
    var labelW = 150;
    var colW = (right - left - labelW) / 5;
    var headH = 76;
    var rowH = (bottom - top - headH) / 8;

    // 表头星期
    var days = ['星期一', '星期二', '星期三', '星期四', '星期五'];
    ctx.font = '600 34px "PingFang SC","HarmonyOS Sans SC",sans-serif';
    for (var d = 0; d < 5; d++) {
      var x0 = left + labelW + d * colW;
      ctx.fillStyle = th.heads[d % th.heads.length];
      rr(ctx, x0 + 6, top + 8, colW - 12, headH - 8, 34);
      ctx.fill();
      ctx.fillStyle = '#fff';
      ctx.textAlign = 'center';
      ctx.textBaseline = 'middle';
      spaced(ctx, days[d], x0 + colW / 2, top + headH / 2 + 6, 10);
    }

    // 节次列
    ctx.fillStyle = th.ink;
    ctx.font = '700 34px "PingFang SC","HarmonyOS Sans SC",sans-serif';
    spaced(ctx, '节 次', left + labelW / 2, top + headH / 2 + 6, 8);

    // 行
    for (var r = 0; r < 8; r++) {
      var ry = top + headH + r * rowH;
      if (r % 2 === 1) {
        ctx.fillStyle = th.rowAlt;
        ctx.fillRect(left, ry, right - left, rowH);
      }
      ctx.strokeStyle = th.line;
      ctx.lineWidth = 3;
      ctx.beginPath(); ctx.moveTo(left, ry); ctx.lineTo(right, ry); ctx.stroke();

      ctx.fillStyle = th.ink;
      ctx.font = '700 34px "PingFang SC","HarmonyOS Sans SC",sans-serif';
      ctx.textAlign = 'center'; ctx.textBaseline = 'middle';
      spaced(ctx, ['第一节', '第二节', '第三节', '第四节', '第五节', '第六节', '第七节', '第八节'][r],
        left + labelW / 2, ry + rowH / 2, 6);

      for (var c = 0; c < 5; c++) {
        var cxp = left + labelW + c * colW + colW / 2;
        var lessons = cfg.grid && cfg.grid[c] && cfg.grid[c][r];
        var label = lessons ? lessons.name : '';
        ctx.fillStyle = th.text;
        ctx.font = '600 40px "PingFang SC","HarmonyOS Sans SC",sans-serif';
        if (label) spaced(ctx, label, cxp, ry + rowH / 2, 10);
      }
    }

    // 竖线
    ctx.strokeStyle = th.line; ctx.lineWidth = 3;
    for (var i = 0; i <= 5; i++) {
      var lx = left + labelW + i * colW;
      ctx.beginPath(); ctx.moveTo(lx, top); ctx.lineTo(lx, bottom); ctx.stroke();
    }
    ctx.beginPath(); ctx.moveTo(left + labelW, top); ctx.lineTo(left + labelW, bottom); ctx.stroke();
    ctx.beginPath(); ctx.moveTo(left, bottom); ctx.lineTo(right, bottom); ctx.stroke();

    // 底部小字
    ctx.fillStyle = 'rgba(255,255,255,.85)';
    ctx.font = '500 30px "PingFang SC",sans-serif';
    ctx.textAlign = 'center';
    ctx.fillText(cfg.footer || ('青禾课程表 · 第 ' + (cfg.week || 1) + ' 周'), W / 2, H - 42);

    return cv;
  }

  /* ---------- PDF（把海报 JPEG 嵌进单页 PDF） ---------- */
  function jpegToPdf(jpegBytes, pw, ph) {
    var enc = new TextEncoder();
    var parts = [], offset = 0, offsets = [];
    function push(x) { parts.push(x); offset += x.length; }
    function str(s) { push(enc.encode(s)); }
    function obj(n, body) { offsets[n] = offset; str(n + ' 0 obj\n' + body + '\nendobj\n'); }

    var imgW = W, imgH = H;
    str('%PDF-1.4\n');
    obj(1, '<< /Type /Catalog /Pages 2 0 R >>');
    obj(2, '<< /Type /Pages /Kids [3 0 R] /Count 1 >>');
    obj(3, '<< /Type /Page /Parent 2 0 R /MediaBox [0 0 ' + pw + ' ' + ph +
      '] /Resources << /XObject << /Im0 4 0 R >> >> /Contents 5 0 R >>');
    offsets[4] = offset;
    str('4 0 obj\n<< /Type /XObject /Subtype /Image /Width ' + imgW + ' /Height ' + imgH +
      ' /ColorSpace /DeviceRGB /BitsPerComponent 8 /Filter /DCTDecode /Length ' + jpegBytes.length + ' >>\nstream\n');
    push(jpegBytes);
    str('\nendstream\nendobj\n');
    var cs = 'q ' + pw + ' 0 0 ' + ph + ' 0 0 cm /Im0 Do Q\n';
    obj(5, '<< /Length ' + cs.length + ' >>\nstream\n' + cs + 'endstream');

    var xrefPos = offset;
    var total = 6;
    str('xref\n0 ' + total + '\n0000000000 65535 f \n');
    for (var i = 1; i < total; i++) {
      str(String(offsets[i]).padStart(10, '0') + ' 00000 n \n');
    }
    str('trailer\n<< /Size ' + total + ' /Root 1 0 R >>\nstartxref\n' + xrefPos + '\n%%EOF');

    var len = parts.reduce(function (a, p) { return a + p.length; }, 0);
    var out = new Uint8Array(len), pos = 0;
    parts.forEach(function (p) { out.set(p, pos); pos += p.length; });
    return out;
  }

  function dataUrlToBytes(url) {
    var b64 = url.split(',')[1];
    var bin = atob(b64);
    var arr = new Uint8Array(bin.length);
    for (var i = 0; i < bin.length; i++) arr[i] = bin.charCodeAt(i);
    return arr;
  }

  /* ---------- Word / Excel / HTML ---------- */
  function gridOf(cfg) {
    var rows = [];
    var days = ['星期一', '星期二', '星期三', '星期四', '星期五'];
    rows.push(['节次'].concat(days));
    var names = ['第一节', '第二节', '第三节', '第四节', '第五节', '第六节', '第七节', '第八节'];
    for (var r = 0; r < 8; r++) {
      var row = [names[r]];
      for (var c = 0; c < 5; c++) {
        var l = cfg.grid && cfg.grid[c] && cfg.grid[c][r];
        row.push(typeof l === 'string' ? l : (l && l.name) || '');
      }
      rows.push(row);
    }
    return rows;
  }

  /* 与原生 Poster.gridGeometry 一致：返回 [left, labelW, top, headH, colW, rowH]（按宽高缩放） */
  function gridGeometry(cfg, w, h) {
    var st = STYLES[cfg.style] || STYLES.sakura;
    var layout = st.layout === 'custom' ? ((cfg.custom && cfg.custom.layout) || 'card') : st.layout;
    var left, right, top, bottom, labelW, headH;
    if (layout === 'table') { left = 96; right = W - 96; top = 268; bottom = H - 132; labelW = 170; headH = 96; }
    else if (layout === 'minimal') { left = 110; right = 1490; top = 270; bottom = 1030; labelW = 170; headH = 84; }
    else if (layout === 'elegant') { left = 130; right = 1470; top = 250; bottom = 1020; labelW = 160; headH = 86; }
    else { left = 150; right = 1450; top = 300; bottom = 1020; labelW = 150; headH = 76; }
    var sx = (w || W) / W, sy = (h || H) / H;
    return [left * sx, labelW * sx, top * sy, headH * sy,
      (right - left - labelW) / 5 * sx, (bottom - top - headH) / 8 * sy];
  }

  function themeOf(cfg) {
    var st = STYLES[cfg.style] || STYLES.sakura;
    return (cfg.style === 'custom' && cfg.custom) ? customPalette(cfg.custom) : (THEMES[st.palette || cfg.theme] || THEMES.sakura);
  }

  function drawGridByStyle(cv, cfg) {
    var st = STYLES[cfg.style] || STYLES.sakura;
    var th = themeOf(cfg);
    if (cfg.style === 'custom') return drawCustom(cv, cfg, cfg.custom);
    if (st.layout === 'table') return drawTable(cv, cfg, th);
    if (st.layout === 'minimal') return drawMinimal(cv, cfg, th);
    if (st.layout === 'elegant') return drawElegant(cv, cfg, th);
    return drawPoster(cv, cfg, th);
  }

  function buildDoc(cfg, th) {
    var rows = gridOf(cfg);
    var head = rows[0].map(function (t) {
      return '<th style="background:#' + th.heads[0].replace('#', '') + ';color:#fff;border:1px solid #ddd;padding:8px;font-size:14pt">' + t + '</th>';
    }).join('');
    var body = rows.slice(1).map(function (r) {
      return '<tr>' + r.map(function (t, i) {
        return '<td style="border:1px solid #ddd;padding:8px;text-align:' + (i === 0 ? 'center' : 'center') +
          ';font-size:' + (i === 0 ? '12' : '14') + 'pt">' + (t || '') + '</td>';
      }).join('') + '</tr>';
    }).join('');
    return '<html xmlns:o="urn:schemas-microsoft-com:office:office" xmlns:w="urn:schemas-microsoft-com:office:word">' +
      '<head><meta charset="utf-8"><title>' + cfg.title + '</title></head><body style="font-family:\'PingFang SC\',sans-serif">' +
      '<h1 style="text-align:center;color:#' + th.text.replace('#', '') + '">' + cfg.title + '</h1>' +
      '<p style="text-align:center;color:#888">' + (cfg.footer || '') + '</p>' +
      '<table cellspacing="0" cellpadding="0" style="border-collapse:collapse;width:100%">' +
      '<tr>' + head + '</tr>' + body + '</table></body></html>';
  }

  function buildHtml(cfg, th) {
    var rows = gridOf(cfg);
    var head = rows[0].map(function (t, i) {
      return '<th style="background:' + (i === 0 ? th.text : th.heads[(i - 1) % th.heads.length]) + ';color:#fff">' + t + '</th>';
    }).join('');
    var body = rows.slice(1).map(function (r) {
      return '<tr>' + r.map(function (t) { return '<td>' + (t || '') + '</td>'; }).join('') + '</tr>';
    }).join('');
    return '<!DOCTYPE html><html lang="zh-CN"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">' +
      '<title>' + cfg.title + '</title><style>body{font-family:"PingFang SC",sans-serif;background:' + th.bg + ';margin:0;padding:24px}' +
      'h1{text-align:center;color:' + th.text + '}table{border-collapse:collapse;width:100%;max-width:900px;margin:0 auto;background:#fff;border-radius:16px;overflow:hidden}' +
      'th,td{border:1px solid #eee;padding:12px;text-align:center;color:#333}th{font-weight:600}</style></head><body>' +
      '<h1>' + cfg.title + '</h1><table><tr>' + head + '</tr>' + body + '</table></body></html>';
  }

  function buildCsv(cfg) {
    var rows = gridOf(cfg);
    return '\ufeff' + rows.map(function (r) {
      return r.map(function (t) { return '"' + String(t || '').replace(/"/g, '""') + '"'; }).join(',');
    }).join('\r\n');
  }


  /* ---------------- 表格风课表 ---------------- */
  function drawTable(cv, cfg, palette) {
    var th = palette || THEMES[cfg.theme] || THEMES.sakura;
    cv.width = W; cv.height = H;
    var ctx = cv.getContext('2d');
    ctx.clearRect(0, 0, W, H);
    ctx.fillStyle = '#ffffff';
    ctx.fillRect(0, 0, W, H);

    // 顶部条
    ctx.fillStyle = th.bg;
    ctx.fillRect(0, 0, W, 190);
    ctx.textAlign = 'left';
    ctx.textBaseline = 'middle';
    ctx.fillStyle = th.text;
    ctx.font = '700 66px "PingFang SC","HarmonyOS Sans SC",sans-serif';
    ctx.fillText(String(cfg.title || '课程表').replace(/\s+/g, ''), 96, 86);
    ctx.font = '500 28px "PingFang SC",sans-serif';
    ctx.fillStyle = 'rgba(60,50,60,.62)';
    ctx.fillText(cfg.footer || '', 98, 146);

    var left = 96, right = W - 96, top = 268, bottom = H - 132;
    var labelW = 170;
    var colW = (right - left - labelW) / 5;
    var headH = 96;
    var rowH = (bottom - top - headH) / 8;
    var lineC = '#e3e8f2';
    var days = ['星期一', '星期二', '星期三', '星期四', '星期五'];
    var names = ['第一节', '第二节', '第三节', '第四节', '第五节', '第六节', '第七节', '第八节'];

    // 表头底色
    ctx.fillStyle = '#f7f9fd';
    ctx.fillRect(left, top, right - left, headH);

    // 表头文字
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.fillStyle = '#31405c';
    ctx.font = '600 30px "PingFang SC","HarmonyOS Sans SC",sans-serif';
    ctx.fillText('节 次', left + labelW / 2, top + headH / 2);

    for (var d = 0; d < 5; d++) {
      var hx = left + labelW + d * colW;
      ctx.fillStyle = th.heads[d % th.heads.length];
      ctx.globalAlpha = 0.85;
      ctx.fillRect(hx + 2, top + 8, colW - 4, headH - 10);
      ctx.globalAlpha = 1;
      ctx.fillStyle = '#ffffff';
      ctx.font = '600 30px "PingFang SC","HarmonyOS Sans SC",sans-serif';
      ctx.fillText(days[d], hx + colW / 2, top + headH / 2);
    }

    // 行
    for (var r = 0; r < 8; r++) {
      var ry = top + headH + r * rowH;
      if (r % 2 === 1) {
        ctx.fillStyle = '#fafcff';
        ctx.fillRect(left, ry, right - left, rowH);
      }
      ctx.fillStyle = '#31405c';
      ctx.font = '600 28px "PingFang SC","HarmonyOS Sans SC",sans-serif';
      ctx.fillText(names[r], left + labelW / 2, ry + rowH / 2);

      for (var c = 0; c < 5; c++) {
        var l = cfg.grid[c] && cfg.grid[c][r];
        if (!l) continue;
        var cx2 = left + labelW + c * colW + colW / 2;
        ctx.fillStyle = '#2b3550';
        ctx.font = '500 38px "PingFang SC","HarmonyOS Sans SC",sans-serif';
        ctx.fillText(l.name, cx2, ry + rowH / 2);
      }
    }

    // 网格线
    ctx.strokeStyle = lineC;
    ctx.lineWidth = 2;
    for (var i = 0; i <= 8; i++) {
      var y = top + headH + i * rowH;
      ctx.beginPath(); ctx.moveTo(left, y); ctx.lineTo(right, y); ctx.stroke();
    }
    ctx.beginPath(); ctx.moveTo(left, top); ctx.lineTo(left, bottom); ctx.stroke();
    for (var j = 0; j <= 5; j++) {
      var x = left + labelW + j * colW;
      ctx.beginPath(); ctx.moveTo(x, top + (j === 0 ? 0 : headH)); ctx.lineTo(x, bottom); ctx.stroke();
    }
    ctx.beginPath(); ctx.moveTo(left, top); ctx.lineTo(right, top); ctx.stroke();
    ctx.beginPath(); ctx.moveTo(left, bottom); ctx.lineTo(right, bottom); ctx.stroke();

    // 外框
    ctx.strokeStyle = '#d3dbea';
    ctx.lineWidth = 3;
    ctx.strokeRect(left, top, right - left, bottom - top);

    // 页脚
    ctx.textAlign = 'right';
    ctx.fillStyle = '#9aa5bb';
    ctx.font = '400 24px "PingFang SC",sans-serif';
    ctx.fillText('青禾课程表 · ' + (cfg.footer || ''), right, H - 64);
    return cv;
  }

  /* ---------------- 迷你 ZIP（store 模式） ---------------- */
  var CRCT = (function () {
    var t = new Int32Array(256);
    for (var n = 0; n < 256; n++) {
      var c = n;
      for (var k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1;
      t[n] = c;
    }
    return t;
  })();
  function crc32(buf) {
    var c = 0xffffffff;
    for (var i = 0; i < buf.length; i++) c = CRCT[(c ^ buf[i]) & 0xff] ^ (c >>> 8);
    return (c ^ 0xffffffff) >>> 0;
  }
  function zipStore(files) {
    var enc = new TextEncoder();
    var parts = [], central = [], offset = 0;
    files.forEach(function (f) {
      var name = enc.encode(f.name);
      var data = f.data;
      var crc = crc32(data);
      var lh = new Uint8Array(30 + name.length);
      var dv = new DataView(lh.buffer);
      dv.setUint32(0, 0x04034b50, true);
      dv.setUint16(4, 20, true);
      dv.setUint16(6, 0x0800, true);
      dv.setUint16(8, 0, true);
      dv.setUint32(14, crc, true);
      dv.setUint32(18, data.length, true);
      dv.setUint32(22, data.length, true);
      dv.setUint16(26, name.length, true);
      lh.set(name, 30);
      parts.push(lh, data);

      var cd = new Uint8Array(46 + name.length);
      var dv2 = new DataView(cd.buffer);
      dv2.setUint32(0, 0x02014b50, true);
      dv2.setUint16(4, 20, true);
      dv2.setUint16(6, 20, true);
      dv2.setUint16(8, 0x0800, true);
      dv2.setUint32(16, crc, true);
      dv2.setUint32(20, data.length, true);
      dv2.setUint32(24, data.length, true);
      dv2.setUint16(28, name.length, true);
      dv2.setUint32(42, offset, true);
      cd.set(name, 46);
      central.push(cd);
      offset += lh.length + data.length;
    });
    var cdSize = central.reduce(function (a, c) { return a + c.length; }, 0);
    var eocd = new Uint8Array(22);
    var dv3 = new DataView(eocd.buffer);
    dv3.setUint32(0, 0x06054b50, true);
    dv3.setUint16(8, files.length, true);
    dv3.setUint16(10, files.length, true);
    dv3.setUint32(12, cdSize, true);
    dv3.setUint32(16, offset, true);

    var total = offset + cdSize + 22;
    var out = new Uint8Array(total), pos = 0;
    parts.concat(central).concat([eocd]).forEach(function (p) { out.set(p, pos); pos += p.length; });
    return out;
  }
  function xmlEsc(s) {
    return String(s == null ? '' : s).replace(/[&<>"']/g, function (c) {
      return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&apos;' }[c];
    });
  }

  /* ---------------- xlsx ---------------- */
  function buildXlsx(cfg) {
    var rows = gridOf(cfg);
    var enc = new TextEncoder();
    var sheet = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>' +
      '<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">' +
      '<cols><col min="1" max="1" width="12" customWidth="1"/><col min="2" max="6" width="16" customWidth="1"/></cols>' +
      '<sheetData>';
    rows.forEach(function (r, ri) {
      sheet += '<row r="' + (ri + 1) + '">';
      r.forEach(function (cell, ci) {
        var ref = String.fromCharCode(65 + ci) + (ri + 1);
        sheet += '<c r="' + ref + '" t="inlineStr" s="' + (ri === 0 ? 1 : 0) + '"><is><t>' +
          xmlEsc(cell) + '</t></is></c>';
      });
      sheet += '</row>';
    });
    sheet += '</sheetData></worksheet>';

    var styles = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>' +
      '<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">' +
      '<fonts count="2"><font><sz val="12"/><name val="等线"/></font><font><b/><sz val="12"/><name val="等线"/></font></fonts>' +
      '<fills count="2"><fill><patternFill patternType="none"/></fill><fill><patternFill patternType="gray125"/></fill></fills>' +
      '<borders count="1"><border><left/><right/><top/><bottom/><diagonal/></border></borders>' +
      '<cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>' +
      '<cellXfs count="2"><xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>' +
      '<xf numFmtId="0" fontId="1" fillId="0" borderId="0" xfId="0" applyFont="1"/></cellXfs>' +
      '</styleSheet>';

    var wb = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>' +
      '<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" ' +
      'xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">' +
      '<sheets><sheet name="课程表" sheetId="1" r:id="rId1"/></sheets></workbook>';

    var wbRels = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>' +
      '<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">' +
      '<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>' +
      '<Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>' +
      '</Relationships>';

    var rels = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>' +
      '<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">' +
      '<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>' +
      '</Relationships>';

    var ct = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>' +
      '<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">' +
      '<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>' +
      '<Default Extension="xml" ContentType="application/xml"/>' +
      '<Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>' +
      '<Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>' +
      '<Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>' +
      '</Types>';

    return zipStore([
      { name: '[Content_Types].xml', data: enc.encode(ct) },
      { name: '_rels/.rels', data: enc.encode(rels) },
      { name: 'xl/workbook.xml', data: enc.encode(wb) },
      { name: 'xl/_rels/workbook.xml.rels', data: enc.encode(wbRels) },
      { name: 'xl/styles.xml', data: enc.encode(styles) },
      { name: 'xl/worksheets/sheet1.xml', data: enc.encode(sheet) }
    ]);
  }

  /* ---------------- docx ---------------- */
  function buildDocx(cfg) {
    var rows = gridOf(cfg);
    var enc = new TextEncoder();
    var body = '<w:p><w:pPr><w:jc w:val="center"/></w:pPr><w:r><w:rPr><w:b/><w:sz w:val="36"/></w:rPr>' +
      '<w:t>' + xmlEsc(cfg.title) + '</w:t></w:r></w:p>' +
      '<w:p><w:pPr><w:jc w:val="center"/></w:pPr><w:r><w:rPr><w:color w:val="888888"/><w:sz w:val="20"/></w:rPr>' +
      '<w:t>' + xmlEsc(cfg.footer || '') + '</w:t></w:r></w:p>';

    var tbl = '<w:tbl><w:tblPr><w:tblW w:w="5000" w:type="pct"/>' +
      '<w:tblBorders><w:top w:val="single" w:sz="6" w:color="BBBBBB"/>' +
      '<w:left w:val="single" w:sz="6" w:color="BBBBBB"/>' +
      '<w:bottom w:val="single" w:sz="6" w:color="BBBBBB"/>' +
      '<w:right w:val="single" w:sz="6" w:color="BBBBBB"/>' +
      '<w:insideH w:val="single" w:sz="6" w:color="BBBBBB"/>' +
      '<w:insideV w:val="single" w:sz="6" w:color="BBBBBB"/></w:tblBorders></w:tblPr>';
    rows.forEach(function (r, ri) {
      tbl += '<w:tr>';
      r.forEach(function (cell) {
        tbl += '<w:tc><w:tcPr><w:tcW w:w="1000" w:type="dxa"/></w:tcPr>' +
          '<w:p><w:pPr><w:jc w:val="center"/></w:pPr><w:r>' +
          (ri === 0 ? '<w:rPr><w:b/></w:rPr>' : '') +
          '<w:t>' + xmlEsc(cell) + '</w:t></w:r></w:p></w:tc>';
      });
      tbl += '</w:tr>';
    });
    tbl += '</w:tbl>';

    var doc = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>' +
      '<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">' +
      '<w:body>' + body + tbl +
      '<w:sectPr><w:pgSz w:w="11906" w:h="16838"/><w:pgMar w:top="1134" w:right="1134" w:bottom="1134" w:left="1134"/></w:sectPr>' +
      '</w:body></w:document>';

    var ct = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>' +
      '<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">' +
      '<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>' +
      '<Default Extension="xml" ContentType="application/xml"/>' +
      '<Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>' +
      '</Types>';
    var rels = '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>' +
      '<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">' +
      '<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>' +
      '</Relationships>';

    return zipStore([
      { name: '[Content_Types].xml', data: enc.encode(ct) },
      { name: '_rels/.rels', data: enc.encode(rels) },
      { name: 'word/document.xml', data: enc.encode(doc) }
    ]);
  }


  function mixHex(hex, target, t) {
    var a = [parseInt(hex.slice(1, 3), 16), parseInt(hex.slice(3, 5), 16), parseInt(hex.slice(5, 7), 16)];
    var b = target === 'white' ? [255, 255, 255] : [0, 0, 0];
    return '#' + a.map(function (v, i) {
      var n = Math.round(v + (b[i] - v) * t);
      return (n < 16 ? '0' : '') + n.toString(16);
    }).join('');
  }

  function gridBox(ctx, cfg, o) {
    var days = ['星期一', '星期二', '星期三', '星期四', '星期五'];
    var names = ['第一节', '第二节', '第三节', '第四节', '第五节', '第六节', '第七节', '第八节'];
    var left = o.left, right = o.right, top = o.top, bottom = o.bottom;
    var labelW = o.labelW, headH = o.headH;
    var colW = (right - left - labelW) / 5;
    var rowH = (bottom - top - headH) / 8;

    ctx.textBaseline = 'middle';

    // 表头
    for (var d = 0; d < 5; d++) {
      var x0 = left + labelW + d * colW;
      if (o.headStyle === 'block') {
        ctx.fillStyle = o.headBg;
        ctx.fillRect(x0 + 2, top, colW - 4, headH - 2);
      }
      ctx.fillStyle = o.headColor;
      ctx.font = o.headFont || '600 28px "PingFang SC",sans-serif';
      ctx.textAlign = 'center';
      ctx.fillText(days[d], x0 + colW / 2, top + headH / 2);
    }
    ctx.fillStyle = o.headColor;
    ctx.font = o.headFont || '600 26px "PingFang SC",sans-serif';
    ctx.textAlign = 'center';
    ctx.fillText(o.labelText || '节 次', left + labelW / 2, top + headH / 2);

    // 行
    for (var r = 0; r < 8; r++) {
      var ry = top + headH + r * rowH;
      if (o.rowAlt && r % 2 === 1) {
        ctx.fillStyle = o.rowAlt;
        ctx.fillRect(left, ry, right - left, rowH);
      }
      ctx.fillStyle = o.cellColor;
      ctx.font = o.labelFont || '500 26px "PingFang SC",sans-serif';
      ctx.textAlign = 'center';
      ctx.fillText(names[r], left + labelW / 2, ry + rowH / 2);

      for (var c = 0; c < 5; c++) {
        var l = cfg.grid[c] && cfg.grid[c][r];
        if (!l) continue;
        ctx.fillStyle = o.textColor;
        ctx.font = o.bodyFont || '500 36px "PingFang SC",sans-serif';
        ctx.fillText(l.name, left + labelW + c * colW + colW / 2, ry + rowH / 2);
      }
    }

    // 线
    ctx.strokeStyle = o.lineColor;
    ctx.lineWidth = o.lineWidth || 2;
    if (o.hLines !== false) {
      for (var i = 0; i <= 8; i++) {
        var y = top + headH + i * rowH;
        ctx.beginPath(); ctx.moveTo(left, y); ctx.lineTo(right, y); ctx.stroke();
      }
      ctx.beginPath(); ctx.moveTo(left, top); ctx.lineTo(right, top); ctx.stroke();
      ctx.beginPath(); ctx.moveTo(left, bottom); ctx.lineTo(right, bottom); ctx.stroke();
    }
    if (o.vLines !== false) {
      ctx.beginPath(); ctx.moveTo(left, top); ctx.lineTo(left, bottom); ctx.stroke();
      for (var j = 0; j <= 5; j++) {
        var x = left + labelW + j * colW;
        ctx.beginPath(); ctx.moveTo(x, top); ctx.lineTo(x, bottom); ctx.stroke();
      }
    }
  }

  /* 极简留白 */
  function drawMinimal(cv, cfg, palette) {
    var th = palette || THEMES.mono;
    cv.width = W; cv.height = H;
    var ctx = cv.getContext('2d');
    ctx.fillStyle = th.bg; ctx.fillRect(0, 0, W, H);

    ctx.textAlign = 'left'; ctx.textBaseline = 'alphabetic';
    ctx.fillStyle = th.title;
    ctx.font = '700 74px "PingFang SC","HarmonyOS Sans SC",sans-serif';
    ctx.fillText('课程表', 110, 150);
    ctx.fillStyle = '#949bab';
    ctx.font = '400 26px "PingFang SC",sans-serif';
    ctx.fillText((cfg.footer || '').replace(/ · /g, '   '), 112, 200);

    ctx.textAlign = 'right';
    ctx.font = '400 24px "PingFang SC",sans-serif';
    ctx.fillText('第 ' + (cfg.week || 1) + ' 周', 1490, 150);

    gridBox(ctx, cfg, {
      left: 110, right: 1490, top: 270, bottom: 1030,
      labelW: 170, headH: 84,
      headStyle: 'text', headColor: '#111418',
      headFont: '600 28px "PingFang SC",sans-serif',
      cellColor: '#7c8494', labelFont: '400 26px "PingFang SC",sans-serif',
      textColor: '#111418', bodyFont: '500 36px "PingFang SC",sans-serif',
      lineColor: '#e8e8e8', lineWidth: 2, vLines: false
    });

    ctx.textAlign = 'left';
    ctx.fillStyle = '#b7bdc9';
    ctx.font = '400 22px "PingFang SC",sans-serif';
    ctx.fillText('青禾课程表', 110, 1110);
    return cv;
  }

  /* 高级深色 */
  function drawElegant(cv, cfg, palette) {
    var th = palette || THEMES.night;
    cv.width = W; cv.height = H;
    var ctx = cv.getContext('2d');
    ctx.fillStyle = th.bg; ctx.fillRect(0, 0, W, H);

    // 细金线装饰
    ctx.strokeStyle = th.accent; ctx.globalAlpha = .5; ctx.lineWidth = 2;
    ctx.beginPath(); ctx.moveTo(110, 96); ctx.lineTo(470, 96); ctx.stroke();
    ctx.beginPath(); ctx.moveTo(1130, 96); ctx.lineTo(1490, 96); ctx.stroke();
    ctx.globalAlpha = 1;

    ctx.textAlign = 'center'; ctx.textBaseline = 'middle';
    ctx.fillStyle = th.title;
    ctx.font = '400 66px serif, "Songti SC", "STSong", "SimSun"';
    spaced(ctx, '课 程 表', W / 2, 96, 22);

    ctx.fillStyle = th.accent;
    ctx.font = '400 22px "PingFang SC",sans-serif';
    ctx.fillText(cfg.footer || '', W / 2, 168);

    gridBox(ctx, cfg, {
      left: 130, right: 1470, top: 250, bottom: 1020,
      labelW: 160, headH: 86,
      headStyle: 'text', headColor: th.accent,
      headFont: '500 26px "PingFang SC",sans-serif',
      cellColor: '#7c8798', labelFont: '400 24px "PingFang SC",sans-serif',
      textColor: th.text, bodyFont: '400 38px serif, "Songti SC", sans-serif',
      lineColor: th.line, lineWidth: 1.6, vLines: false, rowAlt: th.rowAlt
    });

    ctx.fillStyle = '#5c6673';
    ctx.font = '400 20px "PingFang SC",sans-serif';
    ctx.textAlign = 'left';
    ctx.fillText('QINGHE · TIMETABLE', 130, 1105);
    return cv;
  }

  function customPalette(cs) {
    var head = cs.head || '#a8d8e8';
    return {
      bg: cs.bg || '#fdf6f7',
      card: cs.card || '#ffffff',
      cloud: head,
      title: cs.title || '#ffffff',
      text: cs.text || '#454a58',
      line: mixHex(head, 'white', .55),
      rowAlt: mixHex(cs.bg || '#ffffff', 'white', .55),
      heads: [head, head, head, head, head],
      ink: cs.text || '#454a58',
      accent: head
    };
  }

  function drawCustom(cv, cfg, cs) {
    var pal = customPalette(cs || {});
    var layout = (cs && cs.layout) || 'card';
    if (layout === 'table') return drawTable(cv, cfg, pal);
    if (layout === 'minimal') return drawMinimal(cv, cfg, pal);
    if (layout === 'elegant') return drawElegant(cv, cfg, pal);
    return drawPoster(cv, cfg, pal);
  }


  /* ---------------- 分享卡（二维码） ---------------- */
  function drawShareCard(cv, cfg, qr) {
    var th = THEMES[cfg.theme] || THEMES.sakura;
    var width = 1080, height = 1350;
    cv.width = width; cv.height = height;
    var ctx = cv.getContext('2d');
    ctx.fillStyle = th.bg; ctx.fillRect(0, 0, width, height);

    // 顶部
    ctx.textAlign = 'left'; ctx.textBaseline = 'alphabetic';
    ctx.fillStyle = th.text;
    ctx.font = '700 64px "PingFang SC","HarmonyOS Sans SC",sans-serif';
    ctx.fillText('课 程 表', 80, 150);
    ctx.fillStyle = th.accent || th.text;
    ctx.font = '400 28px "PingFang SC",sans-serif';
    ctx.fillText(cfg.footer || '', 82, 200);

    // 课程卡
    var cardY = 250, cardH = 560;
    ctx.fillStyle = th.card;
    rr(ctx, 60, cardY, width - 120, cardH, 36);
    ctx.fill();
    if (cfg.decor !== false) {
      ctx.fillStyle = th.cloud;
      ctx.globalAlpha = .18;
      rr(ctx, 60, cardY, width - 120, 8, 4); ctx.fill();
      ctx.globalAlpha = 1;
    }

    var day = cfg.shareDay || 1;
    var rows = cfg.shareRows || [];
    ctx.textBaseline = 'middle';
    var rowY = cardY + 74, rowH = (cardH - 110) / Math.max(rows.length, 1);
    rows.forEach(function (r2, i) {
      var y = rowY + i * rowH;
      ctx.textAlign = 'left';
      ctx.fillStyle = th.accent || th.text;
      ctx.font = '600 26px "PingFang SC",sans-serif';
      ctx.fillText(r2.slot, 110, y);
      ctx.fillStyle = th.text;
      ctx.font = '600 34px "PingFang SC","HarmonyOS Sans SC",sans-serif';
      ctx.fillText(r2.name, 220, y);
      ctx.textAlign = 'right';
      ctx.fillStyle = '#8b94a6';
      ctx.font = '400 24px "PingFang SC",sans-serif';
      ctx.fillText(r2.time || '', width - 110, y);
    });
    if (!rows.length) {
      ctx.textAlign = 'center';
      ctx.fillStyle = '#8b94a6';
      ctx.font = '400 28px "PingFang SC",sans-serif';
      ctx.fillText('今天没有课', width / 2, cardY + cardH / 2);
    }

    // 二维码
    var qsize = 300;
    var qx = (width - qsize) / 2, qy = 880;
    ctx.fillStyle = '#ffffff';
    rr(ctx, qx - 26, qy - 26, qsize + 52, qsize + 52, 24);
    ctx.fill();
    if (qr) {
      var cell = qsize / qr.size;
      ctx.fillStyle = '#111418';
      for (var r = 0; r < qr.size; r++) {
        for (var c = 0; c < qr.size; c++) {
          if (qr.modules[r][c]) {
            ctx.fillRect(qx + c * cell, qy + r * cell, Math.ceil(cell), Math.ceil(cell));
          }
        }
      }
    }

    ctx.textAlign = 'center';
    ctx.fillStyle = th.text;
    ctx.font = '500 26px "PingFang SC",sans-serif';
    ctx.fillText('扫码查看课程表', width / 2, qy + qsize + 76);
    ctx.fillStyle = '#9aa3b2';
    ctx.font = '400 22px "PingFang SC",sans-serif';
    ctx.fillText('青禾课程表 · 离线可用', width / 2, height - 60);
    return cv;
  }


  /* ---------------- 壁纸（竖版 1080×2400） ---------------- */
  function drawWallpaper(cv, cfg) {
    var th = THEMES[cfg.theme] || THEMES.sakura;
    var W2 = 1080, H2 = 2400;
    cv.width = W2; cv.height = H2;
    var ctx = cv.getContext('2d');
    var g = ctx.createLinearGradient(0, 0, 0, H2);
    g.addColorStop(0, th.bg);
    g.addColorStop(1, mixHex(th.bg, 'white', .45));
    ctx.fillStyle = g; ctx.fillRect(0, 0, W2, H2);

    ctx.textAlign = 'center'; ctx.textBaseline = 'middle';
    ctx.fillStyle = th.text;
    ctx.font = '700 150px "PingFang SC","HarmonyOS Sans SC",sans-serif';
    ctx.globalAlpha = .14;
    ctx.fillText('课程表', W2 / 2, 210);
    ctx.globalAlpha = 1;

    ctx.font = '700 52px "PingFang SC",sans-serif';
    ctx.fillStyle = th.text;
    ctx.fillText(cfg.footer || '', W2 / 2, 400);

    // 课表
    var left = 80, right = W2 - 80, top = 520;
    var labelW = 120, headH = 90;
    var colW = (right - left - labelW) / 5;
    var rowH = 128;
    ctx.font = '500 34px "PingFang SC",sans-serif';
    var days = ['一', '二', '三', '四', '五'];
    for (var d = 0; d < 5; d++) {
      ctx.fillStyle = th.heads[d % th.heads.length];
      rr(ctx, left + labelW + d * colW + 4, top - headH, colW - 8, headH - 8, 24);
      ctx.fill();
      ctx.fillStyle = '#fff';
      ctx.font = '600 34px "PingFang SC",sans-serif';
      ctx.fillText(days[d], left + labelW + d * colW + colW / 2, top - headH / 2 - 4);
    }
    for (var r = 0; r < 8; r++) {
      var ry = top + r * rowH;
      if (r % 2 === 1) {
        ctx.fillStyle = 'rgba(255,255,255,.55)';
        ctx.fillRect(left, ry, right - left, rowH);
      }
      ctx.fillStyle = th.text;
      ctx.font = '600 30px "PingFang SC",sans-serif';
      ctx.textAlign = 'center';
      ctx.fillText(['一', '二', '三', '四', '五', '六', '七', '八'][r], left + labelW / 2, ry + rowH / 2);
      for (var c = 0; c < 5; c++) {
        var l = cfg.grid[c] && cfg.grid[c][r];
        if (!l) continue;
        ctx.fillStyle = th.text;
        ctx.font = '500 34px "PingFang SC",sans-serif';
        ctx.fillText(l.name, left + labelW + c * colW + colW / 2, ry + rowH / 2);
      }
    }
    ctx.strokeStyle = 'rgba(255,255,255,.35)';
    ctx.lineWidth = 2;
    for (var i = 0; i <= 8; i++) {
      var y = top + i * rowH;
      ctx.beginPath(); ctx.moveTo(left, y); ctx.lineTo(right, y); ctx.stroke();
    }
    ctx.fillStyle = 'rgba(255,255,255,.8)';
    ctx.font = '400 28px "PingFang SC",sans-serif';
    ctx.textAlign = 'center';
    ctx.fillText('青禾课程表', W2 / 2, H2 - 120);
    return cv;
  }

  /* ---------------- 成绩单 ---------------- */
  function drawReport(cv, rows, cfg) {
    var th = THEMES[cfg.theme] || THEMES.sakura;
    var W2 = 1600, H2 = 1100;
    cv.width = W2; cv.height = H2;
    var ctx = cv.getContext('2d');
    ctx.fillStyle = '#ffffff'; ctx.fillRect(0, 0, W2, H2);
    ctx.fillStyle = th.bg; ctx.fillRect(0, 0, W2, 170);
    ctx.textAlign = 'left'; ctx.textBaseline = 'middle';
    ctx.fillStyle = th.text;
    ctx.font = '700 58px "PingFang SC","HarmonyOS Sans SC",sans-serif';
    ctx.fillText('成绩单', 90, 92);
    ctx.font = '400 26px "PingFang SC",sans-serif';
    ctx.fillStyle = 'rgba(60,50,60,.6)';
    ctx.fillText(cfg.footer || '', 92, 138);

    var cols = ['科目', '考试', '得分', '满分', '折算', '日期'];
    var left = 90, right = W2 - 90, top = 240;
    var colW = (right - left) / cols.length;
    var rowH = Math.min(72, (H2 - top - 120) / Math.max(rows.length + 1, 1));

    ctx.fillStyle = '#f3f6fc';
    ctx.fillRect(left, top, right - left, rowH);
    ctx.fillStyle = '#31405c';
    ctx.font = '600 28px "PingFang SC",sans-serif';
    ctx.textAlign = 'center';
    cols.forEach(function (c, i) {
      ctx.fillText(c, left + colW * i + colW / 2, top + rowH / 2);
    });
    rows.forEach(function (r2, ri) {
      var y = top + rowH * (ri + 1);
      if (ri % 2 === 1) { ctx.fillStyle = '#fafcff'; ctx.fillRect(left, y, right - left, rowH); }
      ctx.fillStyle = '#2b3550';
      ctx.font = '400 26px "PingFang SC",sans-serif';
      r2.forEach(function (v, ci) {
        ctx.fillText(String(v), left + colW * ci + colW / 2, y + rowH / 2);
      });
    });
    ctx.strokeStyle = '#e3e8f2'; ctx.lineWidth = 2;
    for (var i = 0; i <= rows.length + 1; i++) {
      var yy = top + rowH * i;
      ctx.beginPath(); ctx.moveTo(left, yy); ctx.lineTo(right, yy); ctx.stroke();
    }
    return cv;
  }

  /* ---------------- 学期日历 ---------------- */
  function drawCalendar(cv, cfg) {
    var th = THEMES[cfg.theme] || THEMES.sakura;
    var W2 = 1200, H2 = 1500;
    cv.width = W2; cv.height = H2;
    var ctx = cv.getContext('2d');
    ctx.fillStyle = '#ffffff'; ctx.fillRect(0, 0, W2, H2);
    ctx.fillStyle = th.bg; ctx.fillRect(0, 0, W2, 150);
    ctx.textAlign = 'center'; ctx.textBaseline = 'middle';
    ctx.fillStyle = th.text;
    ctx.font = '700 52px "PingFang SC",sans-serif';
    ctx.fillText(cfg.year + ' 年 ' + cfg.month + ' 月', W2 / 2, 78);

    var first = new Date(cfg.year, cfg.month - 1, 1);
    var startDow = (first.getDay() + 6) % 7;
    var daysIn = new Date(cfg.year, cfg.month, 0).getDate();
    var cellW = (W2 - 100) / 7, cellH = 150;
    var head = ['一', '二', '三', '四', '五', '六', '日'];
    ctx.font = '600 30px "PingFang SC",sans-serif';
    ctx.fillStyle = '#8b94a6';
    head.forEach(function (h, i) { ctx.fillText(h, 50 + cellW * i + cellW / 2, 200); });

    var marks = cfg.marks || {};
    for (var d = 1; d <= daysIn; d++) {
      var idx = startDow + d - 1;
      var col = idx % 7, row = Math.floor(idx / 7);
      var x = 50 + col * cellW, y = 230 + row * cellH;
      ctx.fillStyle = '#f7f9fd';
      rr(ctx, x + 6, y + 6, cellW - 12, cellH - 12, 18);
      ctx.fill();
      ctx.fillStyle = (col >= 5) ? '#b0b8c8' : '#2b3550';
      ctx.font = '500 34px "PingFang SC",sans-serif';
      ctx.fillText(String(d), x + cellW / 2, y + 52);
      var ev = marks[d];
      if (ev) {
        ctx.fillStyle = th.cloud || th.accent || '#e9929b';
        rr(ctx, x + 14, y + 86, cellW - 28, 34, 12);
        ctx.fill();
        ctx.fillStyle = '#fff';
        ctx.font = '500 20px "PingFang SC",sans-serif';
        ctx.fillText(ev.slice(0, 4), x + cellW / 2, y + 103);
      }
    }
    return cv;
  }

  // 课表格子的几何位置（和 drawPoster 的表格布局一致），供点按命中检测用
  function layoutGeo(w, h) {
    var sx = w / W, sy = h / H;
    return { left: 150 * sx, top: 300 * sy, right: 1450 * sx, labelW: 150 * sx,
             colW: (1450 - 150 - 150) / 5 * sx, rowH: (1020 - 300 - 76) / 8 * sy, headH: 76 * sy };
  }


  /* 时刻表海报：只有节次与时间 */
  function drawTimeTable(cv, cfg) {
    var th = THEMES[cfg.theme] || THEMES.sakura;
    cv.width = W; cv.height = H;
    var ctx = cv.getContext('2d');
    ctx.fillStyle = '#ffffff'; ctx.fillRect(0, 0, W, H);
    ctx.fillStyle = th.bg; ctx.fillRect(0, 0, W, 190);
    ctx.textAlign = 'left'; ctx.textBaseline = 'middle';
    ctx.fillStyle = th.text;
    ctx.font = '700 66px "PingFang SC","HarmonyOS Sans SC",sans-serif';
    ctx.fillText('时刻表', 96, 86);
    ctx.font = '500 26px "PingFang SC",sans-serif';
    ctx.fillStyle = 'rgba(60,50,60,.6)';
    ctx.fillText(cfg.footer || '', 98, 146);

    var periods = cfg.periods || [];
    var left = 110, right = W - 110, top = 260, bottom = H - 120;
    var headH = 76, rowH = Math.min(96, (bottom - top - headH) / Math.max(periods.length, 1));
    var cols = ['节次', '开始', '结束', '时长'];

    ctx.fillStyle = '#f3f6fc';
    ctx.fillRect(left, top, right - left, headH);
    ctx.fillStyle = '#31405c';
    ctx.font = '600 28px "PingFang SC",sans-serif';
    ctx.textAlign = 'center';
    var colW = (right - left) / 4;
    cols.forEach(function (c, i) { ctx.fillText(c, left + colW * i + colW / 2, top + headH / 2); });

    periods.forEach(function (p, i) {
      var y = top + headH + i * rowH;
      if (i % 2 === 1) { ctx.fillStyle = '#fafcff'; ctx.fillRect(left, y, right - left, rowH); }
      var s1 = p.start.split(':'), s2 = p.end.split(':');
      var mins = (+s2[0] * 60 + +s2[1]) - (+s1[0] * 60 + +s1[1]);
      var row = [p.label, p.start, p.end, mins > 0 ? mins + ' 分钟' : '—'];
      ctx.fillStyle = '#2b3550';
      ctx.font = '500 ' + (i === 0 ? 30 : 28) + 'px "PingFang SC",sans-serif';
      row.forEach(function (v, ci) { ctx.fillText(String(v), left + colW * ci + colW / 2, y + rowH / 2); });
    });

    ctx.strokeStyle = '#e3e8f2'; ctx.lineWidth = 2;
    for (var i2 = 0; i2 <= periods.length + 1; i2++) {
      var yy = top + headH + i2 * rowH;
      ctx.beginPath(); ctx.moveTo(left, yy); ctx.lineTo(right, yy); ctx.stroke();
    }
    for (var j = 0; j <= 4; j++) {
      var xx = left + colW * j;
      ctx.beginPath(); ctx.moveTo(xx, top); ctx.lineTo(xx, bottom); ctx.stroke();
    }
    ctx.beginPath(); ctx.moveTo(left, top); ctx.lineTo(right, top); ctx.stroke();
    ctx.fillStyle = '#9aa5bb';
    ctx.font = '400 22px "PingFang SC",sans-serif';
    ctx.textAlign = 'right';
    ctx.fillText('青禾课程表', right, H - 70);
    return cv;
  }

  /* 混合海报：节次 + 时间 + 科目网格 */
  function drawMix(cv, cfg) {
    var th = THEMES[cfg.theme] || THEMES.sakura;
    cv.width = W; cv.height = H;
    var ctx = cv.getContext('2d');
    ctx.fillStyle = th.bg; ctx.fillRect(0, 0, W, H);
    if (cfg.decor !== false) drawDecor(ctx, th);

    // 标题
    ctx.fillStyle = th.cloud;
    rr(ctx, 380, 60, 840, 120, 60); ctx.fill();
    ctx.fillStyle = th.title;
    ctx.font = '700 62px "PingFang SC","HarmonyOS Sans SC",sans-serif';
    ctx.textAlign = 'center'; ctx.textBaseline = 'middle';
    ctx.fillText(String(cfg.title || '混合课表').replace(/\s+/g, ''), 800, 122);

    // 白卡
    ctx.fillStyle = th.card;
    ctx.save();
    ctx.shadowColor = 'rgba(120,90,95,.16)'; ctx.shadowBlur = 36; ctx.shadowOffsetY = 10;
    rr(ctx, 80, 220, 1440, 880, 40); ctx.fill();
    ctx.restore();

    var periods = cfg.periods || [];
    var left = 120, right = 1480, top = 280;
    var labelW = 130, timeW = 220;
    var headH = 72;
    var rowH = Math.min(88, (H - 380 - top - headH) / Math.max(periods.length, 1));
    var colW = (right - left - labelW - timeW) / 5;

    // 表头
    ctx.fillStyle = th.text;
    ctx.font = '600 26px "PingFang SC",sans-serif';
    ctx.textAlign = 'center';
    ctx.fillText('节次', left + labelW / 2, top + headH / 2);
    ctx.fillText('上课时间', left + labelW + timeW / 2, top + headH / 2);
    ['一', '二', '三', '四', '五'].forEach(function (d, i) {
      ctx.fillStyle = th.heads[i % th.heads.length];
      rr(ctx, left + labelW + timeW + i * colW + 4, top + 12, colW - 8, headH - 20, 20);
      ctx.fill();
      ctx.fillStyle = '#fff';
      ctx.fillText('周' + d, left + labelW + timeW + i * colW + colW / 2, top + headH / 2);
    });

    // 行
    periods.forEach(function (p, r) {
      var ry = top + headH + r * rowH;
      if (r % 2 === 1) {
        ctx.fillStyle = th.rowAlt;
        ctx.fillRect(left, ry, right - left, rowH);
      }
      ctx.fillStyle = th.ink;
      ctx.font = '700 24px "PingFang SC",sans-serif';
      ctx.textAlign = 'center';
      ctx.fillText(p.label, left + labelW / 2, ry + rowH / 2);
      ctx.font = '500 22px "PingFang SC",sans-serif';
      ctx.fillText(p.start + '–' + p.end, left + labelW + timeW / 2, ry + rowH / 2);

      for (var c = 0; c < 5; c++) {
        var l = cfg.grid[c] && cfg.grid[c][r];
        if (!l) continue;
        ctx.fillStyle = th.text;
        ctx.font = '500 28px "PingFang SC",sans-serif';
        ctx.fillText(l.name, left + labelW + timeW + c * colW + colW / 2, ry + rowH / 2);
      }
    });

    // 线
    ctx.strokeStyle = th.line; ctx.lineWidth = 2;
    for (var i = 0; i <= periods.length; i++) {
      var y = top + headH + i * rowH;
      ctx.beginPath(); ctx.moveTo(left, y); ctx.lineTo(right, y); ctx.stroke();
    }
    ctx.beginPath(); ctx.moveTo(left, top); ctx.lineTo(right, top); ctx.stroke();
    ctx.beginPath(); ctx.moveTo(left, top + headH); ctx.lineTo(right, top + headH); ctx.stroke();
    [left, left + labelW, left + labelW + timeW].forEach(function (x) {
      ctx.beginPath(); ctx.moveTo(x, top); ctx.lineTo(x, H - 200); ctx.stroke();
    });

    ctx.fillStyle = '#9aa5bb';
    ctx.font = '400 22px "PingFang SC",sans-serif';
    ctx.textAlign = 'center';
    ctx.fillText(cfg.footer || '', 800, H - 60);
    return cv;
  }

  global.Poster = {
    layoutGeo: layoutGeo,
    gridGeometry: gridGeometry,
    themeOf: themeOf,
    drawGridByStyle: drawGridByStyle,
    W: W, H: H, THEMES: THEMES, STYLES: STYLES,
    draw: drawPoster, drawTable: drawTable, drawMinimal: drawMinimal,
    drawElegant: drawElegant, drawCustom: drawCustom, customPalette: customPalette,
    drawShareCard: drawShareCard, drawWallpaper: drawWallpaper,
    drawTimeTable: drawTimeTable, drawMix: drawMix,
    drawReport: drawReport, drawCalendar: drawCalendar,
    buildXlsx: buildXlsx, buildDocx: buildDocx, zipStore: zipStore,
    jpegToPdf: jpegToPdf, dataUrlToBytes: dataUrlToBytes,
    buildDoc: buildDoc, buildHtml: buildHtml, buildCsv: buildCsv, gridOf: gridOf
  };
})(window);
