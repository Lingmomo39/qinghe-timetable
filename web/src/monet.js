/* 莫奈取色（Material You 简化版）：种子色 → OKLCH 色调板 → 一整套主题角色 */
(function (global) {
  'use strict';

  function srgbToLin(c) { c /= 255; return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4); }
  function linToSrgb(c) { c = c <= 0.0031308 ? 12.92 * c : 1.055 * Math.pow(c, 1 / 2.4) - 0.055; return c; }

  function hexToRgb(hex) {
    var h = String(hex).replace('#', '');
    if (h.length === 3) h = h[0] + h[0] + h[1] + h[1] + h[2] + h[2];
    return [parseInt(h.slice(0, 2), 16), parseInt(h.slice(2, 4), 16), parseInt(h.slice(4, 6), 16)];
  }
  function toHex(rgb) {
    return '#' + rgb.map(function (v) {
      var n = Math.max(0, Math.min(255, Math.round(v)));
      return (n < 16 ? '0' : '') + n.toString(16);
    }).join('');
  }

  function rgbToOklch(rgb) {
    var r = srgbToLin(rgb[0]), g = srgbToLin(rgb[1]), b = srgbToLin(rgb[2]);
    var l = 0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b;
    var m = 0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b;
    var s = 0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b;
    var l_ = Math.cbrt(l), m_ = Math.cbrt(m), s_ = Math.cbrt(s);
    var L = 0.2104542553 * l_ + 0.7936177850 * m_ - 0.0040720468 * s_;
    var A = 1.9779984951 * l_ - 2.4285922050 * m_ + 0.4505937099 * s_;
    var B = 0.0259040371 * l_ + 0.7827717662 * m_ - 0.8086757660 * s_;
    var C = Math.sqrt(A * A + B * B);
    var H = Math.atan2(B, A) * 180 / Math.PI;
    if (H < 0) H += 360;
    return { L: L, C: C, H: H };
  }

  function oklchToRgb(L, C, H) {
    var h = H * Math.PI / 180;
    var a = C * Math.cos(h), b = C * Math.sin(h);
    var l_ = L + 0.3963377774 * a + 0.2158037573 * b;
    var m_ = L - 0.1055613458 * a - 0.0638541728 * b;
    var s_ = L - 0.0894841775 * a - 1.2914855480 * b;
    var l = l_ * l_ * l_, m = m_ * m_ * m_, s = s_ * s_ * s_;
    var r = 4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s;
    var g = -1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s;
    var bb = -0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s;
    return [linToSrgb(r) * 255, linToSrgb(g) * 255, linToSrgb(bb) * 255];
  }

  // 给定的色相 + 目标明度（0-100）生成 tone
  function tone(hue, chroma, t) {
    var L = t / 100;
    var c = chroma * (t < 15 || t > 95 ? 0.45 : 1);
    return toHex(oklchToRgb(L, c, hue));
  }

  function scheme(seedHex, dark) {
    var seed = hexToRgb(seedHex);
    var o = rgbToOklch(seed);
    var hue = o.H;
    var baseC = Math.max(0.03, Math.min(o.C, 0.17));
    var P = function (t) { return tone(hue, baseC, t); };
    var S = function (t) { return tone(hue, baseC * 0.42, t); };
    var T = function (t) { return tone((hue + 55) % 360, baseC * 0.62, t); };
    var N = function (t) { return tone(hue, baseC * 0.06, t); };   // 中性

    if (!dark) {
      return {
        primary: P(38), onPrimary: N(99), primaryContainer: P(90), onPrimaryContainer: P(12),
        secondary: S(40), secondaryContainer: S(92), onSecondaryContainer: S(14),
        tertiary: T(40), tertiaryContainer: T(92), onTertiaryContainer: T(14),
        surface: N(99), surfaceDim: N(96), surfaceContainerLow: N(97), surfaceContainer: N(95),
        surfaceContainerHigh: N(92), onSurface: N(12), onSurfaceVariant: N(38),
        outline: N(64), outlineVariant: N(86), error: '#b3261e', onError: '#ffffff',
        scrim: '#000000'
      };
    }
    return {
      primary: P(80), onPrimary: P(16), primaryContainer: P(28), onPrimaryContainer: P(92),
      secondary: S(80), secondaryContainer: S(26), onSecondaryContainer: S(90),
      tertiary: T(80), tertiaryContainer: T(26), onTertiaryContainer: T(90),
      surface: N(8), surfaceDim: N(6), surfaceContainerLow: N(11), surfaceContainer: N(13),
      surfaceContainerHigh: N(17), onSurface: N(92), onSurfaceVariant: N(78),
      outline: N(58), outlineVariant: N(28), error: '#f2b8b5', onError: '#601410',
      scrim: '#000000'
    };
  }

  function apply(seedHex, dark) {
    var s = scheme(seedHex, dark);
    var root = document.documentElement;
    Object.keys(s).forEach(function (k) {
      root.style.setProperty('--md-' + k.replace(/[A-Z]/g, function (c) { return '-' + c.toLowerCase(); }), s[k]);
    });
    root.setAttribute('data-scheme', dark ? 'dark' : 'light');
    return s;
  }

  // 预设种子色（对应莫奈风格色板）
  var PRESETS = [
    { name: '莫奈·睡莲', color: '#7a8fd8' },
    { name: '莫奈·日出', color: '#e07a5f' },
    { name: '莫奈·草甸', color: '#6f9e6b' },
    { name: '莫奈·睡莲池', color: '#8e7cc3' },
    { name: '莫奈·罂粟', color: '#d94f4f' },
    { name: '莫奈·晨雾', color: '#7f9aa6' },
    { name: '樱花', color: '#e79aab' },
    { name: '海盐', color: '#4fa8b8' }
  ];

  global.Monet = { apply: apply, scheme: scheme, PRESETS: PRESETS, hexToRgb: hexToRgb, toHex: toHex, rgbToOklch: rgbToOklch };
})(window);
