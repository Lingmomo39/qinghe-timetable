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
    }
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
    ctx.beginPath();
    var n = 7;
    for (var i = 0; i < n; i++) {
      var a = (i / n) * Math.PI * 2;
      var rx = w / 2 * (0.78 + 0.22 * Math.cos(a * 2));
      var ry = h / 2 * (0.9 + 0.1 * Math.sin(a * 3));
      var px = cx + Math.cos(a) * rx * 0.86;
      var py = cy + Math.sin(a) * ry * 0.86;
      var r = Math.min(rx, ry) * (0.34 + 0.12 * ((i * 37) % 3) / 3);
      ctx.moveTo(px + r, py);
      ctx.arc(px, py, r, 0, Math.PI * 2);
    }
    ctx.rect(cx - w * 0.38, cy - h * 0.1, w * 0.76, h * 0.42);
    ctx.fill();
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

  function drawPoster(cv, cfg) {
    var th = THEMES[cfg.theme] || THEMES.sakura;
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
    spaced(ctx, cfg.title || '课 程 表', cx, cy + 2, 26);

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
        var l = cfg.grid[c] && cfg.grid[c][r];
        row.push(l ? l.name : '');
      }
      rows.push(row);
    }
    return rows;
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

  global.Poster = {
    W: W, H: H, THEMES: THEMES, draw: drawPoster,
    jpegToPdf: jpegToPdf, dataUrlToBytes: dataUrlToBytes,
    buildDoc: buildDoc, buildHtml: buildHtml, buildCsv: buildCsv, gridOf: gridOf
  };
})(window);
