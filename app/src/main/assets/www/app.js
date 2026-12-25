(function () {
  'use strict';

  var LS = 'qh-timetable-v3';
  var APP_VERSION = '5.4';
  var REPO = 'Lingmomo39/qinghe-timetable';
  var LOCAL_QUOTES = [
    '今日事，今日毕。', '不积跬步，无以至千里。', '业精于勤，荒于嬉。', '读书破万卷，下笔如有神。',
    '少壮不努力，老大徒伤悲。', '锲而不舍，金石可镂。', '学而不思则罔，思而不学则殆。',
    '千里之行，始于足下。', '静以修身，俭以养德。', '一寸光阴一寸金。', '书山有路勤为径。',
    '宝剑锋从磨砺出，梅花香自苦寒来。', '知之者不如好之者，好之者不如乐之者。',
    '天行健，君子以自强不息。', '会当凌绝顶，一览众山小。', '长风破浪会有时。',
    '路漫漫其修远兮，吾将上下而求索。', '博观而约取，厚积而薄发。', '不驰于空想，不骛于虚声。',
    '把简单的事做好，就是不简单。', '慢一点，稳一点，远一点。', '今天多学一点，明天少慌一点。',
    '认真的人改变自己，坚持的人改变命运。', '早起的空气是甜的。', '把不会的题变成会做的题。',
    '别急，先把这一页看完。', '努力不是为了感动谁。', '课间十分钟也值得抬头看看天。',
    '你现在的努力，是未来的底气。', '做题要慢，检查要细。', '背下来的东西才是自己的。'
  ];

  var SUBJECTS = {
    chinese: { name: '语文', short: '语文', c: '#a03a16' },
    math: { name: '数学', short: '数学', c: '#1f4fd8' },
    english: { name: '英语', short: '英语', c: '#146b3a' },
    physics: { name: '物理', short: '物理', c: '#5530b5' },
    biology: { name: '生物', short: '生物', c: '#3a6b12' },
    politics: { name: '道德与法治', short: '道法', c: '#9b1d63' },
    history: { name: '历史', short: '历史', c: '#8a4b0b' },
    geography: { name: '地理', short: '地理', c: '#0b6e63' },
    pe: { name: '体育', short: '体育', c: '#9c3a0e' },
    music: { name: '音乐', short: '音乐', c: '#6b21a8' },
    art: { name: '美术', short: '美术', c: '#b01b3c' },
    it: { name: '信息科技', short: '信息', c: '#0b6a87' },
    class: { name: '班会', short: '班会', c: '#3a4a6b' },
    study: { name: '自习', short: '自习', c: '#64748b' }
  };

  var PERIODS = [
    { id: 'p0', label: '早读', full: '早读', start: '07:50', end: '08:15' },
    { id: 'p1', label: '1', full: '第 1 节', start: '08:20', end: '09:05' },
    { id: 'p2', label: '2', full: '第 2 节', start: '09:15', end: '10:00' },
    { id: 'p3', label: '3', full: '第 3 节', start: '10:30', end: '11:15' },
    { id: 'p4', label: '4', full: '第 4 节', start: '11:25', end: '12:10' },
    { id: 'p5', label: '5', full: '第 5 节', start: '14:00', end: '14:45' },
    { id: 'p6', label: '6', full: '第 6 节', start: '14:55', end: '15:40' },
    { id: 'p7', label: '7', full: '第 7 节', start: '15:50', end: '16:35' },
    { id: 'p8', label: '8', full: '第 8 节', start: '16:45', end: '17:30' }
  ];
  var BREAKS = { p2: '课间操 10:00 – 10:30', p4: '午休 12:10 – 14:00' };
  var DAYN = ['', '周一', '周二', '周三', '周四', '周五'];

  var SEED = {
    '1': ['chinese|王丽娟|本班教室|背诵《三峡》', 'math|陈志远|本班教室|一次函数图象', 'english|林晓|本班教室|Unit 6 阅读', 'physics|赵鹏|实验楼 302|凸透镜成像实验', 'pe|孙皓|操场|800 米测试', 'politics|周敏|本班教室|维护国家安全', 'biology|许静|生物实验室|细菌和真菌', 'history|胡兵|本班教室|抗日战争的胜利', 'study||本班教室|错题整理'],
    '2': ['english|林晓|本班教室|Unit 6 语法', 'chinese|王丽娟|本班教室|说明文阅读', 'math|陈志远|本班教室|函数图象练习', 'geography|吴倩|本班教室|中国的气候', 'physics|赵鹏|实验楼 302|习题讲评', 'it|郑凯|机房 A|Excel 函数', 'music|钱蕾|音乐教室|合唱排练', 'history|胡兵|本班教室|内战爆发', 'study||本班教室|英语单词背诵'],
    '3': ['chinese|王丽娟|本班教室|作文讲评', 'english|林晓|本班教室|听力训练', 'chinese|王丽娟|本班教室|古诗鉴赏', 'math|陈志远|本班教室|一次函数应用', 'biology|许静|生物实验室|细菌和真菌实验', 'it|郑凯|机房 A|图表制作', 'pe|孙皓|操场|篮球', 'politics|周敏|本班教室|维护国家安全', 'study||本班教室|数学作业'],
    '4': ['english|林晓|本班教室|Unit 6 写作', 'physics|赵鹏|实验楼 302|质量与密度', 'math|陈志远|本班教室|单元小测', 'chinese|王丽娟|本班教室|综合性学习', 'english|林晓|本班教室|阅读理解', 'history|胡兵|本班教室|人民解放战争', 'geography|吴倩|本班教室|长江三角洲', 'art|冯涛|美术教室|色彩构成', 'study||本班教室|物理习题'],
    '5': ['chinese|王丽娟|本班教室|文言文复习', 'chinese|王丽娟|本班教室|名著导读', 'english|林晓|本班教室|口语展示', 'math|陈志远|本班教室|周末作业讲评', 'politics|周敏|本班教室|国家利益', 'pe|孙皓|操场|体能训练', 'biology|许静|生物实验室|人类对细菌的利用', 'class|周敏|本班教室|冬季安全主题班会', 'study||本班教室|整理一周笔记']
  };

  function seedData() {
    var lessons = {};
    Object.keys(SEED).forEach(function (d) {
      SEED[d].forEach(function (row, i) {
        var f = row.split('|');
        lessons[d + '-' + PERIODS[i].id] = { subject: f[0], teacher: f[1] || '', room: f[2] || '', note: f[3] || '', week: '' };
      });
    });
    return {
      settings: {
        seed: '#7a8fd8', dark: false, haptic: true,
        school: '青禾中学', klass: '八年级 (2) 班', nickname: '李同学', avatar: '李',
        weekNo: 16, baseMonday: '2026-12-14',
        posterTheme: 'sakura', posterTitle: '课 程 表', posterDecor: true, posterStyle: 'sakura',
        guided: false
      },
      lessons: lessons,
      profiles: [{ name: '八年级 (2) 班', lessons: lessons }],
      activeProfile: 0,
      grades: [],
      periods: null,
      subColors: {},
      exams: [{ name: '物理单元测', date: addDays(3) }, { name: '期末考试', date: addDays(38) }],
      todos: [{ text: '数学错题整理 P48', done: false }, { text: '英语 Unit 6 单词默写', done: true }]
    };
  }

  function addDays(n) {
    var d = new Date(); d.setDate(d.getDate() + n);
    return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate());
  }
  function pad(n) { return (n < 10 ? '0' : '') + n; }

  var data = load();
  var S = data.settings;
  if (!data.profiles) data.profiles = [{ name: S.klass, lessons: data.lessons }];
  if (!data.grades) data.grades = [];
  if (!data.todos) data.todos = [];
  if (!data.exams) data.exams = [];
  if (!S.subColors) S.subColors = {};
  if (!data.teacherMap) data.teacherMap = {};
  if (!data.swapLog) data.swapLog = [];
  if (!data.focusLog) data.focusLog = [];
  if (!data.holidays) data.holidays = {};
  if (!S.city) S.city = '北京';
  if (S.remindOn === undefined) S.remindOn = false;
  if (!S.remindMin) S.remindMin = 5;
  if (!S.darkSeed) S.darkSeed = '#7a8fd8';
  if (!S.viewMode) S.viewMode = 'course';
  if (S.autoUpdate === undefined) S.autoUpdate = true;
  if (!S.quote) S.quote = { text: LOCAL_QUOTES[0], from: '', at: 0 };
  if (!S.periods) S.periods = JSON.parse(JSON.stringify(PERIODS));
  else PERIODS = S.periods;
  data.lessons = data.profiles[data.activeProfile || 0].lessons;
  if (!S.posterStyle || S.posterStyle === 'poster') S.posterStyle = 'sakura';
  if (!S.customStyle) S.customStyle = { layout: 'card', bg: '#fdf6f7', card: '#ffffff', head: '#a8d8e8', text: '#a8595a' };
  var VIEWS = ['today', 'week', 'export', 'tools', 'me'];
  var state = { view: 'today', day: 1, weekOffset: 0, navDir: '' };

  function load() {
    try {
      var raw = localStorage.getItem(LS);
      if (raw) { var d = JSON.parse(raw); if (d && d.lessons && d.settings) return d; }
    } catch (e) {}
    return seedData();
  }
  function save() {
    try { localStorage.setItem(LS, JSON.stringify(data)); } catch (e) {}
  }

  /* ---------------- 工具 ---------------- */
  function esc(s) {
    return String(s == null ? '' : s).replace(/[&<>"']/g, function (c) {
      return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c];
    });
  }
  function hm(t) { var p = t.split(':'); return (+p[0]) * 60 + (+p[1]); }
  function nowMin() { var d = new Date(); return d.getHours() * 60 + d.getMinutes(); }
  function todayDay() { var w = new Date().getDay(); return w === 0 ? 7 : w; }
  function mondayOf(dt) {
    var d = new Date(dt.getFullYear(), dt.getMonth(), dt.getDate());
    var w = d.getDay(); d.setDate(d.getDate() - (w === 0 ? 6 : w - 1)); return d;
  }
  function baseMonday() { return new Date(S.baseMonday + 'T00:00:00'); }
  function todayOffset() { return Math.round((mondayOf(new Date()) - baseMonday()) / 604800000); }
  function dayDate(d) {
    var x = baseMonday(); x.setDate(x.getDate() + state.weekOffset * 7 + (d - 1)); return x;
  }
  function md(d) { return (d.getMonth() + 1) + '/' + d.getDate(); }
  function mdCN(d) { return (d.getMonth() + 1) + ' 月 ' + d.getDate() + ' 日'; }
  function weekNo() { return S.weekNo + state.weekOffset; }
  function periodNow() { var m = nowMin(); for (var i = 0; i < PERIODS.length; i++) if (m >= hm(PERIODS[i].start) && m < hm(PERIODS[i].end)) return i; return -1; }
  function nextPeriod() { var m = nowMin(); for (var i = 0; i < PERIODS.length; i++) if (m < hm(PERIODS[i].end)) return i; return -1; }
  function isReal(d) { return state.weekOffset === todayOffset() && todayDay() === d; }
  function subC(k) {
    if (S.subColors && S.subColors[k]) return S.subColors[k];
    return (SUBJECTS[k] || SUBJECTS.study).c;
  }
  function subN(k) { return (SUBJECTS[k] || SUBJECTS.study).name; }
  function subS(k) { return (SUBJECTS[k] || SUBJECTS.study).short; }
  function weekType() { return weekNo() % 2 ? 'odd' : 'even'; }

  function buzz(ms) { if (S.haptic && navigator.vibrate) { try { navigator.vibrate(ms || 8); } catch (e) {} } }

  /* ---------------- 主题 ---------------- */
  function applyTheme() {
    document.body.classList.add('theme-fade');
    clearTimeout(applyTheme._t);
    applyTheme._t = setTimeout(function () { document.body.classList.remove('theme-fade'); }, 340);
    var scheme = Monet.apply(S.dark ? (S.darkSeed || S.seed) : S.seed, S.dark);
    document.documentElement.setAttribute('data-dark', S.dark ? '1' : '0');
    var meta = document.querySelector('meta[name=theme-color]');
    if (meta) meta.setAttribute('content', S.dark ? '#101418' : '#f8f9fd');
    // 把当前莫奈取色同步给原生壳
    if (window.AndroidBridge && window.AndroidBridge.updateTheme && scheme) {
      try {
        var out = { dark: !!S.dark };
        ['primary','onPrimary','primaryContainer','onPrimaryContainer','tertiaryContainer','surface','surfaceContainerLow','surfaceContainer','onSurface','onSurfaceVariant'].forEach(function (k) { out[k] = scheme[k]; });
        window.AndroidBridge.updateTheme(JSON.stringify(out));
      } catch (e) {}
    }
  }

  /* ---------------- 弹层 ---------------- */
  var scrim = document.createElement('div'); scrim.className = 'scrim'; scrim.hidden = true;
  var sheet = document.createElement('div'); sheet.className = 'sheet'; sheet.hidden = true;
  var snack = document.createElement('div'); snack.className = 'snackbar'; snack.hidden = true;
  document.body.appendChild(scrim); document.body.appendChild(sheet); document.body.appendChild(snack);
  scrim.addEventListener('click', closeSheet);

  function openSheet(html) {
    sheet.classList.remove('closing');
    scrim.classList.remove('closing');
    sheet.innerHTML = '<div class="grab"></div>' + html;
    sheet.hidden = false; scrim.hidden = false; sheet.scrollTop = 0;
    var overNative = state.view === 'today' || state.view === 'week' || state.view === 'tools';
    document.body.classList.toggle('sheet-over-native', overNative);
    document.documentElement.classList.toggle('sheet-over-native', overNative);
    try { if (window.AndroidBridge && window.AndroidBridge.showToolOverlay) window.AndroidBridge.showToolOverlay(overNative); } catch (e) {}
  }
  function closeSheet() {
    if (sheet.hidden) return;
    setTimeout(function () {
      document.body.classList.remove('sheet-over-native');
      document.documentElement.classList.remove('sheet-over-native');
      try { if (window.AndroidBridge && window.AndroidBridge.hideToolOverlay) window.AndroidBridge.hideToolOverlay(); } catch (e) {}
    }, 230);
    sheet.classList.add('closing');
    scrim.classList.add('closing');
    setTimeout(function () {
      sheet.hidden = true; scrim.hidden = true;
      sheet.classList.remove('closing');
      scrim.classList.remove('closing');
      state.editing = null;
      if (state.quickDirty) { state.quickDirty = false; render(true); }
      else if (!document.getElementById('view') || !document.getElementById('view').innerHTML.trim()) render(true);
    }, 200);
  }
  var snackTimer;
  function toast(msg) {
    if (window.AndroidBridge && window.AndroidBridge.showToast) {
      try { window.AndroidBridge.showToast(String(msg)); return; } catch (e) {}
    }
    snack.textContent = msg; snack.hidden = false;
    clearTimeout(snackTimer);
    snackTimer = setTimeout(function () { snack.hidden = true; }, 2200);
  }

  /* ---------------- 视图 ---------------- */
  function vToday() {
    var day = state.day, real = isReal(day), m = nowMin();
    var nowIdx = real ? periodNow() : -1, nextIdx = real ? nextPeriod() : -1;

    var s = '<header class="appbar"><div class="title">' +
      '<p class="eyebrow">' + esc(S.school) + ' · ' + esc(S.klass) + '</p>' +
      '<h1>第 ' + weekNo() + ' 周<small>' + mdCN(dayDate(1)) + ' – ' + mdCN(dayDate(5)) + '</small></h1></div>' +
      '<button class="iconbtn" data-act="wprev" aria-label="上一周"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M15 5l-7 7 7 7"/></svg></button>' +
      '<button class="iconbtn" data-act="wnext" aria-label="下一周"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 5l7 7-7 7"/></svg></button>' +
      '<button class="iconbtn" data-act="search" aria-label="搜索"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/></svg></button>' +
      '</header>';

    s += '<div class="days">';
    for (var d = 1; d <= 5; d++) {
      s += '<button class="day' + (d === day ? ' on' : '') + '" data-act="pick" data-day="' + d + '"><b>' + DAYN[d].slice(1) + '</b><span>' + dayDate(d).getDate() + '</span></button>';
    }
    s += '</div>';

    if (state.moving) {
      s += '<div class="next" style="background:var(--md-secondary-container)"><span class="dot" style="background:var(--md-primary);animation:none"></span>' +
        '<p>搬运中 · 点一个格子放下，<b data-act="move-cancel">取消</b></p></div>';
    }
    if (real && nextIdx >= 0) {
      var np = PERIODS[nextIdx], nl = data.lessons[day + '-' + np.id];
      var doing = nextIdx === nowIdx;
      var txt = np.full + ' · ' + (nl ? subN(nl.subject) : '空课') + (nl && nl.room ? ' · ' + esc(nl.room) : '');
      var extra = doing ? '，还有 ' + (hm(np.end) - m) + ' 分钟下课' : (hm(np.start) - m > 0 ? '，还有 ' + (hm(np.start) - m) + ' 分钟' : '');
      s += '<div class="next"><span class="dot"></span><p><b>' + (doing ? '正在上' : '下一节') + '</b> · ' + txt + extra + '</p></div>';
    } else if (real && todayDay() > 5) {
      s += '<div class="next"><span class="dot"></span><p><b>周末愉快</b> · 今天没有课，可以看看下周安排</p></div>';
    }

    s += '<div class="list">';
    PERIODS.forEach(function (p, i) {
      var key = day + '-' + p.id, l = data.lessons[key];
      var cls = 'lcard', chip = '';
      if (real && i < nowIdx) cls += ' done';
      if (real && i === nowIdx) { cls += ' now'; chip = '<span class="chip">进行中</span>'; }
      else if (real && i === nextIdx) { cls += ' now'; chip = '<span class="chip tonal">下一节</span>'; }

      var style = l ? ' style="--sub-c:' + subC(l.subject) + '"' : '';
      s += '<div class="row" style="animation-delay:' + (i * 26) + 'ms"><div class="slot"><b>' + p.label + '</b><span>' + p.start + '</span></div>';
      if (!l) {
        s += '<button class="lcard" data-act="edit" data-key="' + key + '" style="--sub-c:var(--md-outline-variant)"><div><div class="name" style="color:var(--md-on-surface-variant);font-weight:500">＋ 添加课程</div></div></button>';
      } else {
        var wkTag = l.week === 'odd' ? '<span class="chip tonal">单周</span>' : l.week === 'even' ? '<span class="chip tonal">双周</span>' : '';
        s += '<button class="' + cls + '"' + style + ' data-act="open" data-key="' + key + '"><div style="min-width:0">' +
          '<div class="name">' + esc(subN(l.subject)) + chip + wkTag + '</div>' +
          '<div class="meta">' + esc(l.teacher || '—') + (l.note ? ' · ' + esc(l.note) : '') +
          (todoCountOf(l.subject) ? ' · ' + todoCountOf(l.subject) + ' 项作业' : '') + '</div></div>' +
          (l.room ? '<span class="room">' + esc(l.room) + '</span>' : '') + '</button>';
      }
      s += '</div>';
      if (BREAKS[p.id]) s += '<div class="break"><i></i><span>' + BREAKS[p.id] + '</span><i></i></div>';
    });
    s += '</div>';
    return s;
  }

  function modeBar() {
    var mode = S.viewMode || 'course';
    return '<div class="modebar">' + [['course', '课程表'], ['time', '时刻表'], ['mix', '混合']].map(function (m) {
      return '<button class="' + (mode === m[0] ? 'on' : '') + '" data-act="set-view-mode" data-v="' + m[0] + '">' + m[1] + '</button>';
    }).join('') + '</div>';
  }
  function quickPanelBtn() {
    return '<button class="qbtn" data-act="quick-panel"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M4 20h16M14.5 4.5l5 5L9 20H4v-5L14.5 4.5z"/></svg>快捷编辑</button>';
  }

  function vWeek() {
    var today = todayOffset() === state.weekOffset ? todayDay() : -1;
    var nowIdx = periodNow();
    var mode = S.viewMode || 'course';
    var s = '<header class="appbar"><div class="title"><p class="eyebrow">全周视图</p>' +
      '<h1>第 ' + weekNo() + ' 周<small>' + md(dayDate(1)) + ' – ' + md(dayDate(5)) + ' · ' +
      (state.weekOffset % 2 === 0 ? '单周' : '双周') + '</small></h1></div>' +
      '<button class="iconbtn" data-act="quick-panel" aria-label="快捷编辑"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M4 20h16M14.5 4.5l5 5L9 20H4v-5L14.5 4.5z"/></svg></button>' +
      '<button class="iconbtn" data-act="wprev"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M15 5l-7 7 7 7"/></svg></button>' +
      '<button class="iconbtn" data-act="wnext"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 5l7 7-7 7"/></svg></button>' +
      '</header>';
    s += modeBar() + '<div style="display:flex;margin-top:10px">' + quickPanelBtn() + '</div>';

    if (mode === 'time') {
      s += '<div class="timelist">';
      PERIODS.forEach(function (p, i) {
        s += '<div class="timerow">' +
          '<div class="tlabel"><b>' + esc(p.label) + '</b></div>' +
          '<div class="ttime"><b>' + p.start + '</b><span>– ' + p.end + '</span></div>' +
          '<button class="iconbtn" data-act="quick-panel" aria-label="编辑"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M4 20h16M14.5 4.5l5 5L9 20H4v-5L14.5 4.5z"/></svg></button>' +
          '<button class="iconbtn" data-act="q-del-period" data-v="' + i + '" aria-label="删除"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M6 6l12 12M18 6L6 18"/></svg></button>' +
          '</div>';
      });
      s += '</div><div class="btnrow"><button class="btn tonal block" data-act="q-add-period">＋ 添加一行</button></div>';
      return s;
    }

    s += '<div class="grid' + (mode === 'mix' ? ' mix' : '') + '"><div class="hd"></div>';
    for (var d = 1; d <= 5; d++) s += '<div class="hd' + (d === today ? ' on' : '') + '"><b>' + DAYN[d].slice(1) + '</b>' + dayDate(d).getDate() + '</div>';
    PERIODS.forEach(function (p, i) {
      if (mode === 'mix') s += '<div class="slotno"><b>' + esc(p.label) + '</b><span>' + p.start + '</span></div>';
      else s += '<div class="slotno"><b>' + esc(p.label) + '</b></div>';
      for (var c = 1; c <= 5; c++) {
        var l = data.lessons[c + '-' + p.id];
        if (weekFiltered(l)) {
          s += '<button class="cell empty" data-act="edit" data-key="' + c + '-' + p.id + '"><b>—</b></button>';
        } else if (!l) {
          s += '<button class="cell empty" data-act="edit" data-key="' + c + '-' + p.id + '"><b>＋</b></button>';
        } else {
          s += '<button class="cell' + (today === c && nowIdx === i ? ' now' : '') + '" style="background:' + subC(l.subject) + '1f;color:' + subC(l.subject) + '" data-act="open" data-key="' + c + '-' + p.id + '">' +
            '<b>' + esc(subS(l.subject)) + '</b><span>' + esc((l.teacher || '').slice(0, 1) || '·') + '</span></button>';
        }
      }
      if (BREAKS[p.id]) s += '<div class="break" style="grid-column:1/-1"><i></i><span>' + BREAKS[p.id] + '</span><i></i></div>';
    });
    s += '</div><p class="hint">点格子可以看这节课或直接改；单双周课程用「单周 / 双周」标记。</p>';
    return s;
  }

  function weekFiltered(l) { return l && l.week && l.week !== '' && l.week !== weekType(); }

  function buildGrid() {
    var g = [[], [], [], [], []];
    for (var c = 0; c < 5; c++) {
      for (var r = 0; r < 8; r++) {
        var l = data.lessons[(c + 1) + '-' + PERIODS[r + 1].id];
        g[c][r] = (l && !weekFiltered(l)) ? { name: subS(l.subject) } : null;
      }
    }
    return g;
  }

  function curStyle() { return Poster.STYLES[S.posterStyle] || Poster.STYLES.sakura; }
  function posterCfg() {
    var st = curStyle();
    return {
      title: S.posterTitle || '课 程 表',
      footer: S.school + ' · ' + S.klass + ' · 第 ' + weekNo() + ' 周',
      theme: st.palette || 'sakura', decor: st.decor !== false, week: weekNo(), grid: buildGrid(),
      periods: PERIODS.map(function (p) { return { label: p.label, start: p.start, end: p.end }; })
    };
  }

  function vExport() {
    var mode = S.viewMode || 'course';
    var modeName = mode === 'time' ? '时刻表' : mode === 'mix' ? '混合表' : '课程表';
    var s = '<header class="appbar"><div class="title"><p class="eyebrow">导出与分享</p><h1>' + modeName + '<small>9 种风格 · 9 种格式</small></h1></div>' +
      '<button class="iconbtn" data-act="poster-edit"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M4 20h16"/><path d="M14.5 4.5l5 5L9 20H4v-5L14.5 4.5z"/></svg></button></header>';
    s += modeBar();
    s += '<div style="display:flex;margin-top:10px">' + quickPanelBtn() + '</div>';
    s += '<div class="preview-wrap"><canvas id="posterCv"></canvas></div>';
    s += '<div class="section-title">海报风格</div>';
    s += '<div class="chiprow" style="margin-top:2px">';
    Object.keys(Poster.STYLES).forEach(function (k) {
      s += '<button class="' + (S.posterStyle === k ? 'on' : '') + '" data-act="pstyle" data-v="' + k + '">' + Poster.STYLES[k].name + '</button>';
    });
    s += '</div>';
    if (S.posterStyle === 'custom') {
      s += '<div class="btnrow" style="margin-top:6px"><button class="btn tonal" data-act="custom-edit">编辑自定义配色</button></div>';
    }
    s += '<div class="section-title">导出格式</div>';
    s += '<div class="btnrow"><button class="btn filled" data-act="exp-png">PNG 图片</button><button class="btn tonal" data-act="exp-pdf">PDF 文档</button></div>';
    s += '<div class="btnrow"><button class="btn tonal" data-act="exp-xlsx">Excel 表格 .xlsx</button><button class="btn tonal" data-act="exp-docx">Word 文档 .docx</button></div>';
    s += '<div class="btnrow"><button class="btn outlined" data-act="exp-html">网页 HTML</button><button class="btn outlined" data-act="exp-csv">CSV 文本</button></div>';
    s += '<div class="btnrow"><button class="btn tonal" data-act="exp-share">分享卡 · 带二维码</button></div>';
    s += '<div class="btnrow"><button class="btn outlined" data-act="exp-doc">Word .doc</button><button class="btn outlined" data-act="exp-print">系统打印</button></div>';
    s += '<div class="section-title">数据</div>';
    s += '<div class="btnrow"><button class="btn outlined" data-act="backup">导出备份</button><button class="btn outlined" data-act="restore">导入备份</button></div>';
    s += '<p class="hint">导出的文件保存在手机「下载」目录；也可以用老师要求的 Word / Excel 交作业。</p>';
    return s;
  }

  var TOOLS = [
    { k: 'search', t: '课程搜索', d: '按科目、老师、教室找课', i: 'search' },
    { k: 'stats', t: '课时统计', d: '各科每周课时分布', i: 'chart' },
    { k: 'pomodoro', t: '专注计时', d: '25 分钟番茄钟', i: 'timer' },
    { k: 'todos', t: '作业清单', d: '记下要交的作业', i: 'check' },
    { k: 'exams', t: '考试倒计时', d: '重要日期提醒', i: 'flag' },
    { k: 'weektype', t: '单双周', d: '当前是单周还是双周', i: 'cal' },
    { k: 'copytext', t: '复制课表', d: '一键复制成文字发给同学', i: 'copy' },
    { k: 'backup', t: '备份与恢复', d: '换手机不丢数据', i: 'box' },
    { k: 'theme', t: '莫奈取色', d: '换个配色整个 App 都变', i: 'drop' },
    { k: 'dark', t: '深色模式', d: '夜里看不刺眼', i: 'moon' },
    { k: 'guide', t: '新手引导', d: '再看一次用法', i: 'help' },
    { k: 'about', t: '关于与更新', d: '版本和更新日志', i: 'info' },
    { k: 'periods', t: '节次设置', d: '加晚自习、改上课时间', i: 'timer' },
    { k: 'subcolors', t: '科目颜色', d: '每科配一个颜色', i: 'drop' },
    { k: 'grades', t: '成绩记录', d: '记分数、算平均', i: 'chart' },
    { k: 'profiles', t: '班级切换', d: '多张课表分开存', i: 'box' },
    { k: 'teachers', t: '老师快捷', d: '选科目自动带出老师', i: 'profile' },
    { k: 'checkin', t: '学习打卡', d: '连续打卡天数', i: 'flag' },
    { k: 'trend', t: '成绩趋势', d: '看分数怎么走', i: 'chart' },
    { k: 'speak', t: '朗读课表', d: '把今天念出来', i: 'help' },
    { k: 'today-left', t: '还要上几节', d: '距离放学还有多久', i: 'timer' },
    { k: 'weather', t: '天气', d: '今天穿什么、带不带伞', i: 'drop' },
    { k: 'remind', t: '上课提醒', d: '课前几分钟弹通知', i: 'timer' },
    { k: 'progress', t: '课程进度', d: '每科讲到哪了', i: 'chart' },
    { k: 'template', t: '课表模板', d: '常规周 / 考试周分开存', i: 'box' },
    { k: 'swap-log', t: '换课记录', d: '搬过的课可撤销', i: 'copy' },
    { k: 'share-code', t: '共享课表', d: '生成课表码发给同学', i: 'copy' },
    { k: 'report', t: '成绩单', d: '汇总并导出', i: 'chart' },
    { k: 'calendar', t: '学期日历', d: '考试和假期标记', i: 'cal' },
    { k: 'wallpaper', t: '课表壁纸', d: '设成手机壁纸', i: 'drop' },
    { k: 'focus-stats', t: '学习时长', d: '专注记录统计', i: 'timer' },
    { k: 'dark-theme', t: '深色主题', d: '五套深色配色', i: 'moon' },
    { k: 'check-update', t: '检查更新', d: '看看有没有新版本', i: 'info' },
    { k: 'quick-panel', t: '快捷编辑', d: '批量改科目、增删行', i: 'box' }
  ];

  var ICONS = {
    search: '<circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/>',
    chart: '<path d="M4 20V10M10 20V4M16 20v-7M22 20H2"/>',
    timer: '<circle cx="12" cy="13" r="8"/><path d="M12 9v4l2.5 2.5M9 2h6"/>',
    check: '<path d="M4 12l5 5L20 6"/>',
    flag: '<path d="M5 21V4M5 4h13l-2.5 4L18 12H5"/>',
    cal: '<rect x="3" y="5" width="18" height="16" rx="3"/><path d="M3 10h18M8 3v4M16 3v4"/>',
    copy: '<rect x="9" y="9" width="12" height="12" rx="2"/><path d="M5 15H4a1 1 0 0 1-1-1V4a1 1 0 0 1 1-1h10a1 1 0 0 1 1 1v1"/>',
    box: '<path d="M3 8l9-5 9 5v8l-9 5-9-5V8z"/><path d="M3 8l9 5 9-5M12 21V13"/>',
    drop: '<path d="M12 3s6 6.5 6 10.5A6 6 0 0 1 6 13.5C6 9.5 12 3 12 3z"/>',
    moon: '<path d="M20 14.5A8.5 8.5 0 0 1 9.5 4a8.5 8.5 0 1 0 10.5 10.5z"/>',
    help: '<circle cx="12" cy="12" r="9"/><path d="M9.5 9.5a2.5 2.5 0 1 1 3.4 2.3c-.6.3-.9.9-.9 1.6v.4"/><circle cx="12" cy="17" r=".8" fill="currentColor"/>',
    info: '<circle cx="12" cy="12" r="9"/><path d="M12 11v6M12 7.5v.6"/>',
    profile: '<circle cx="12" cy="8" r="4"/><path d="M4 21c0-4 3.6-6 8-6s8 2 8 6"/>',
    theme: '<circle cx="12" cy="12" r="9"/><path d="M12 3a9 9 0 0 0 0 18c1.7 0 2.5-1.2 2.5-2.5S13.7 16 12 16h-.5a1.5 1.5 0 0 1 0-3H15a6 6 0 0 0 6-6c0-2.2-4-4-9-4z"/>',
    dark: '<path d="M20 14.5A8.5 8.5 0 0 1 9.5 4a8.5 8.5 0 1 0 10.5 10.5z"/>',
    guide: '<circle cx="12" cy="12" r="9"/><path d="M9.5 9.5a2.5 2.5 0 1 1 3.4 2.3c-.6.3-.9.9-.9 1.6v.4"/><circle cx="12" cy="17" r=".8" fill="currentColor"/>',
    about: '<circle cx="12" cy="12" r="9"/><path d="M12 11v6M12 7.5v.6"/>'
  };

  function vTools() {
    var s = '<header class="appbar"><div class="title"><p class="eyebrow">工具箱</p><h1>34 个工具<small>全在本机跑，不联网</small></h1></div></header>';
    s += '<div class="hero-pill"><div class="menu"><div><span></span><span></span><span></span></div></div>' +
      '<div><b>课程表工具</b><em><i></i>本机 · 离线可用</em></div></div>';
    s += '<div class="tools">';
    TOOLS.forEach(function (t, i) {
      s += '<button class="tool" style="animation-delay:' + (i * 18) + 'ms" data-act="tool" data-v="' + t.k + '">' +
        '<div class="ico"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">' + ICONS[t.i] + '</svg></div>' +
        '<div><span class="t">' + t.t + '</span><span class="d">' + t.d + '</span></div>' +
        '<svg class="go" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M9 5l7 7-7 7"/></svg>' +
        '</button>';
    });
    s += '</div>';
    var cnt = 0;
    for (var c = 1; c <= 5; c++) for (var r = 1; r < PERIODS.length; r++) if (data.lessons[c + '-' + PERIODS[r].id]) cnt++;
    s += '<div class="section-title">今日概览</div>';
    s += '<div class="stat"><div><b>' + cnt + '</b><span>本周课程</span></div><div><b>' + (data.todos || []).filter(function (t) { return !t.done; }).length + '</b><span>待办作业</span></div><div><b>' + (data.exams || []).length + '</b><span>重要日期</span></div></div>';
    return s;
  }

  function vMe() {
    var s = '<header class="appbar"><div class="title"><p class="eyebrow">个人中心</p><h1>我的<small>' + esc(S.school) + '</small></h1></div></header>';
    s += '<div class="card" style="display:flex;align-items:center;gap:14px;margin-top:6px">' +
      '<div style="width:56px;height:56px;border-radius:50%;background:var(--md-primary);color:var(--md-on-primary);display:grid;place-items:center;font-size:22px;font-weight:600">' + esc(S.avatar || S.nickname.slice(0, 1)) + '</div>' +
      '<div style="flex:1;min-width:0"><div style="font-size:18px;font-weight:600">' + esc(S.nickname) + '</div>' +
      '<div style="font-size:12.5px;color:var(--md-on-surface-variant);margin-top:2px">' + esc(S.klass) + ' · 第 ' + weekNo() + ' 周</div></div>' +
      '<button class="btn text" data-act="profile">编辑</button></div>';

    var rows = [
      { act: 'profile', t: '个人资料', d: '昵称、头像、学校、班级' },
      { act: 'theme', t: '主题配色', d: '莫奈取色 · ' + (Monet.PRESETS.filter(function (p) { return p.color === S.seed; })[0] || { name: '自定义' }).name },
      { act: 'dark', t: '深色模式', d: S.dark ? '已开启' : '跟随浅色' },
      { act: 'guide', t: '新手引导', d: '重新看一遍用法' },
      { act: 'about', t: '关于与更新日志', d: 'v' + APP_VERSION },
      { act: 'check-update', t: '检查更新', d: '当前 v' + APP_VERSION + ' · 点击检查新版本' }
    ];
    s += '<div class="section-title">设置</div>';
    rows.forEach(function (r) {
      s += '<button class="tile" data-act="' + (r.act === 'check-update' ? 'check-update' : (r.act === 'native-today' ? 'native-today' : (r.act === 'native-tools' ? 'native-tools' : 'tool'))) + '"' + (r.act === 'check-update' || r.act === 'native-today' || r.act === 'native-tools' ? '' : ' data-v="' + r.act + '"') + '><div class="ico"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">' + (ICONS[r.act] || ICONS.info) + '</svg></div>' +
        '<div class="txt"><b>' + r.t + '</b><span>' + r.d + '</span></div>' +
        '<svg class="arrow" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M9 5l7 7-7 7"/></svg></button>';
    });
    return s;
  }

  /* ---------------- 渲染 ---------------- */
  var lastView = null;
  function render(keepScroll) {
    var shellNative = document.body.classList.contains('native-shell') &&
      (state.view === 'today' || state.view === 'week' || state.view === 'tools');
    var view = document.getElementById('view');
    if (!view) return;
    if (!shellNative) {
      var html = state.view === 'today' ? vToday() : state.view === 'week' ? vWeek() :
        state.view === 'export' ? vExport() : state.view === 'tools' ? vTools() : vMe();
      view.innerHTML = '<div class="page ' + (state.navDir || '') + '">' + quoteBar() + html + '</div>';
      state.navDir = '';

      Array.prototype.forEach.call(document.querySelectorAll('.nav'), function (n) {
        n.classList.toggle('on', n.getAttribute('data-go') === state.view);
      });
      updateNavIndicator();

      var fab = document.getElementById('fabHost');
      if (state.view === 'today' || state.view === 'week') {
        fab.innerHTML = '<button class="fab" data-act="new"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>加课</button>';
      } else fab.innerHTML = '';
    }

    if (window.AndroidBridge && window.AndroidBridge.updateToday) {
      try {
        var pToday = nativeTodayPayload();
        if (pToday !== render._t) { render._t = pToday; window.AndroidBridge.updateToday(pToday); }
      } catch (e) {}
    }
    if (window.AndroidBridge && window.AndroidBridge.updateWeek) {
      try {
        var pWeek = nativeWeekPayload();
        if (pWeek !== render._w2) { render._w2 = pWeek; window.AndroidBridge.updateWeek(pWeek); }
      } catch (e) {}
    }
    if (window.AndroidBridge && window.AndroidBridge.updateWidget) {
      if (!render._w || Date.now() - render._w > 60000) {
        render._w = Date.now();
        try { window.AndroidBridge.updateWidget(widgetPayload()); } catch (e) {}
      }
    }
    if (!shellNative && state.view === 'export') requestAnimationFrame(drawPreview);
    if (!shellNative && !keepScroll && lastView !== state.view) {
      var toTop = function () { try { window.scrollTo(0, 0); } catch (e) {} };
      toTop();
      requestAnimationFrame(toTop);
    }
    lastView = state.view;
  }

  function drawCanvas(cv) {
    var cfg = posterCfg(), st = curStyle();
    if (S.posterStyle === 'custom') Poster.drawCustom(cv, cfg, S.customStyle);
    else if (st.layout === 'table') Poster.drawTable(cv, cfg);
    else if (st.layout === 'minimal') Poster.drawMinimal(cv, cfg);
    else if (st.layout === 'elegant') Poster.drawElegant(cv, cfg);
    else Poster.draw(cv, cfg);
    return cv;
  }
  var navStretchTimer = null;
  function updateNavIndicator() {
    var el = document.getElementById('navInd');
    if (!el) return;
    var idx = VIEWS.indexOf(state.view);
    if (idx < 0) idx = 0;
    if (!el.dataset.ready) {
      el.classList.add('no-anim');
      el.style.transform = 'translateX(' + (idx * 100) + '%)';
      el.dataset.ready = '1';
      requestAnimationFrame(function () {
        requestAnimationFrame(function () { el.classList.remove('no-anim'); });
      });
      return;
    }
    el.style.transform = 'translateX(' + (idx * 100) + '%)';
    el.classList.remove('stretch');
    requestAnimationFrame(function () { el.classList.add('stretch'); });
    clearTimeout(navStretchTimer);
    navStretchTimer = setTimeout(function () { el.classList.remove('stretch'); }, 300);
  }

  /* ---- 底部导航：手指拖动，指示器跟着走，松手吸附 ---- */
  var navDrag = null, suppressNavClick = false;
  function initNavDrag() {
    var navbar = document.getElementById('navbar');
    var ind = document.getElementById('navInd');
    if (!navbar || !ind) return;
    function posFromX(x, rect) {
      var w = rect.width, iw = w * 0.2;
      return Math.max(0, Math.min(w - iw, x - rect.left - iw / 2));
    }
    navbar.addEventListener('pointerdown', function (e) {
      var tab = e.target.closest('.nav');
      if (!tab) return;
      navDrag = { id: e.pointerId, startX: e.clientX, rect: navbar.getBoundingClientRect(), moved: false };
      try { navbar.setPointerCapture(e.pointerId); } catch (err) {}
      ind.classList.remove('no-anim');
      ind.style.transition = 'none';
      suppressNavClick = false;
    });
    navbar.addEventListener('pointermove', function (e) {
      if (!navDrag || e.pointerId !== navDrag.id) return;
      if (!navDrag.moved && Math.abs(e.clientX - navDrag.startX) < 6) return;
      navDrag.moved = true;
      ind.style.transform = 'translateX(' + posFromX(e.clientX, navDrag.rect) + 'px)';
      ind.classList.add('stretch');
    });
    function finish(e) {
      if (!navDrag || e.pointerId !== navDrag.id) return;
      var d = navDrag; navDrag = null;
      ind.classList.remove('stretch');
      ind.style.transition = '';
      if (!d.moved) return;
      suppressNavClick = true;
      setTimeout(function () { suppressNavClick = false; }, 400);
      var per = d.rect.width / 5;
      var idx = Math.max(0, Math.min(4, Math.floor((e.clientX - d.rect.left) / per)));
      var tab = navbar.querySelectorAll('.nav')[idx];
      var go = tab && tab.getAttribute('data-go');
      if (go && go !== state.view) {
        var fromI = VIEWS.indexOf(state.view), toI = VIEWS.indexOf(go);
        state.navDir = toI === fromI ? '' : (toI > fromI ? 'fwd' : 'back');
        state.view = go; buzz(6); render();
      } else {
        updateNavIndicator();
      }
    }
    navbar.addEventListener('pointerup', finish);
    navbar.addEventListener('pointercancel', finish);
  }

  function drawPreview() {
    var cv = document.getElementById('posterCv');
    if (!cv) return;
    var mode = S.viewMode || 'course';
    if (mode === 'time') { Poster.drawTimeTable(cv, posterCfg()); return; }
    if (mode === 'mix') { Poster.drawMix(cv, posterCfg()); return; }
    drawCanvas(cv);
  }

  /* ---------------- 导出保存 ---------------- */
  function bytesOfText(str) { return new TextEncoder().encode(str); }
  function b64(bytes) {
    var out = '', CH = 0x8000;
    for (var i = 0; i < bytes.length; i += CH) out += String.fromCharCode.apply(null, bytes.subarray(i, i + CH));
    return btoa(out);
  }
  function saveFile(name, mime, bytes) {
    if (window.AndroidBridge && window.AndroidBridge.saveFile) {
      try {
        var r = window.AndroidBridge.saveFile(name, mime, b64(bytes));
        toast(r === 'ok' ? '已保存到 下载/' + name : '保存失败：' + r);
        return;
      } catch (e) { toast('保存失败：' + e.message); return; }
    }
    try {
      var url = URL.createObjectURL(new Blob([bytes], { type: mime }));
      var a = document.createElement('a'); a.href = url; a.download = name;
      document.body.appendChild(a); a.click(); a.remove();
      setTimeout(function () { URL.revokeObjectURL(url); }, 5000);
      toast('已导出 ' + name);
    } catch (e) { toast('导出失败：' + e.message); }
  }
  function saveText(name, mime, text) { saveFile(name, mime, bytesOfText(text)); }

  function makeCanvas() {
    var cv = document.createElement('canvas');
    var mode = S.viewMode || 'course';
    if (mode === 'time') { Poster.drawTimeTable(cv, posterCfg()); return cv; }
    if (mode === 'mix') { Poster.drawMix(cv, posterCfg()); return cv; }
    return drawCanvas(cv);
  }

  /* ---------------- 弹层内容 ---------------- */
  function todoCountOf(subject) {
    return (data.todos || []).filter(function (t) { return !t.done && t.subject === subject; }).length;
  }

  function openDetail(key) {
    var l = data.lessons[key];
    if (!l) return openEdit(key);
    var parts = key.split('-'), day = +parts[0], pid = parts[1];
    var p = PERIODS.filter(function (x) { return x.id === pid; })[0];
    openSheet('<h2 style="color:' + subC(l.subject) + '">' + esc(subN(l.subject)) + '</h2>' +
      '<p class="sub">' + DAYN[day] + ' ' + md(dayDate(day)) + ' · ' + p.full + ' · ' + p.start + ' – ' + p.end + '</p>' +
      '<dl class="kv"><div><dt>老师</dt><dd>' + esc(l.teacher || '—') + '</dd></div>' +
      '<div><dt>教室</dt><dd>' + esc(l.room || '—') + '</dd></div>' +
      '<div><dt>内容</dt><dd>' + esc(l.note || '—') + '</dd></div>' +
      '<div><dt>周次</dt><dd>' + (l.week === 'odd' ? '仅单周' : l.week === 'even' ? '仅双周' : '每周') + '</dd></div>' +
      '<div><dt>进度</dt><dd>' + esc(l.progress || '—') + '</dd></div>' +
      '<div><dt>作业</dt><dd>' + todoCountOf(l.subject) + ' 项未完成</dd></div></dl>' +
      '<div class="btnrow"><button class="btn filled" data-act="edit" data-key="' + key + '">编辑这节课</button></div>' +
      '<div class="btnrow"><button class="btn tonal" data-act="move-start" data-key="' + key + '">搬到别的格子</button>' +
      '<button class="btn tonal" data-act="set-progress" data-key="' + key + '">记进度</button></div>' +
      '<div class="btnrow"><button class="btn danger" data-act="del" data-key="' + key + '">清空</button><button class="btn tonal" data-act="close">关闭</button></div>');
  }

  function allTeachers() {
    var set = {};
    Object.keys(data.lessons).forEach(function (k) {
      var t = data.lessons[k].teacher;
      if (t) set[t] = (set[t] || 0) + 1;
    });
    Object.keys(data.teacherMap || {}).forEach(function (k) { set[data.teacherMap[k]] = (set[data.teacherMap[k]] || 0) + 1; });
    return Object.keys(set).sort(function (a, b) { return set[b] - set[a]; });
  }
  function teacherChips(current) {
    var list = allTeachers();
    if (!list.length) return '<span style="font-size:12px;color:var(--md-on-surface-variant)">还没有记录过老师</span>';
    return list.slice(0, 10).map(function (t) {
      return '<button type="button" class="' + (t === current ? 'on' : '') + '" data-act="pick-teacher" data-v="' + esc(t) + '">' + esc(t) + '</button>';
    }).join('');
  }

  function openEdit(key) {
    var parts = key.split('-'), day = +parts[0], pid = parts[1];
    var l = data.lessons[key] || { subject: 'chinese', teacher: '', room: '', note: '', week: '' };
    var opts = Object.keys(SUBJECTS).map(function (k) { return '<option value="' + k + '"' + (k === l.subject ? ' selected' : '') + '>' + SUBJECTS[k].name + '</option>'; }).join('');
    var pOpts = PERIODS.map(function (p) { return '<option value="' + p.id + '"' + (p.id === pid ? ' selected' : '') + '>' + p.full + '（' + p.start + '）</option>'; }).join('');
    var dOpts = [1, 2, 3, 4, 5].map(function (d) { return '<option value="' + d + '"' + (d === day ? ' selected' : '') + '>' + DAYN[d] + '</option>'; }).join('');
    openSheet('<h2>' + (data.lessons[key] ? '编辑课程' : '添加课程') + '</h2>' +
      '<div class="form">' +
      '<div class="line"><div><span class="flabel">星期</span><select id="e-day">' + dOpts + '</select></div>' +
      '<div><span class="flabel">节次</span><select id="e-period">' + pOpts + '</select></div></div>' +
      '<div class="line"><div><span class="flabel">科目</span><select id="e-subject">' + opts + '</select></div>' +
      '<div><span class="flabel">周次</span><select id="e-week"><option value="">每周</option><option value="odd"' + (l.week === 'odd' ? ' selected' : '') + '>仅单周</option><option value="even"' + (l.week === 'even' ? ' selected' : '') + '>仅双周</option></select></div></div>' +
      '<div><span class="flabel">老师 · 点一下快速选择</span><input id="e-teacher" value="' + esc(l.teacher) + '" placeholder="王丽娟">' +
      '<div class="chipwrap" id="e-teacher-chips">' + teacherChips(l.teacher) + '</div></div>' +
      '<div><span class="flabel">教室</span><input id="e-room" value="' + esc(l.room) + '" placeholder="实验楼 302"></div>' +
      '<div><span class="flabel">内容 / 备注</span><input id="e-note" value="' + esc(l.note) + '" placeholder="凸透镜成像实验"></div>' +
      '<label class="switchrow"><input type="checkbox" id="e-bind" checked><span id="e-bind-text">把「' + esc(subN(l.subject)) + '」和这位老师记住</span></label>' +
      '</div><div class="btnrow"><button class="btn filled" data-act="save" data-key="' + key + '">保存</button>' +
      '<button class="btn tonal" data-act="close">取消</button></div>');
  }

  function openTheme() {
    var s = '<h2>莫奈取色</h2><p class="sub">选一个种子色，整套界面（按钮、卡片、高亮）会跟着变。</p><div class="swatches">';
    Monet.PRESETS.forEach(function (p) {
      s += '<button class="swatch' + (S.seed === p.color ? ' on' : '') + '" data-act="setseed" data-v="' + p.color + '"><i style="background:' + p.color + '"></i>' + p.name.split('·').pop() + '</button>';
    });
    s += '</div><div class="section-title">深色模式</div>' +
      '<div class="btnrow"><button class="btn ' + (S.dark ? 'outlined' : 'filled') + '" data-act="setdark" data-v="0">浅色</button>' +
      '<button class="btn ' + (S.dark ? 'filled' : 'outlined') + '" data-act="setdark" data-v="1">深色</button></div>' +
      '<div class="btnrow"><button class="btn text" data-act="close">完成</button></div>';
    openSheet(s);
  }

  function openProfile() {
    openSheet('<h2>个人资料</h2><div class="form">' +
      '<div><span class="flabel">昵称</span><input id="p-nick" value="' + esc(S.nickname) + '"></div>' +
      '<div><span class="flabel">头像文字（1 个字）</span><input id="p-ava" maxlength="2" value="' + esc(S.avatar) + '"></div>' +
      '<div><span class="flabel">学校</span><input id="p-school" value="' + esc(S.school) + '"></div>' +
      '<div><span class="flabel">班级</span><input id="p-klass" value="' + esc(S.klass) + '"></div>' +
      '<div class="line"><div><span class="flabel">本周是第几周</span><input id="p-week" type="number" min="1" max="40" value="' + S.weekNo + '"></div>' +
      '<div><span class="flabel">该周周一</span><input id="p-base" type="date" value="' + esc(S.baseMonday) + '"></div></div>' +
      '</div><div class="btnrow"><button class="btn filled" data-act="save-profile">保存</button><button class="btn tonal" data-act="close">取消</button></div>');
  }

  var editSel = null;

  function openPosterEdit() {
    openSheet('<h2>海报编辑</h2><p class="sub">直接点图上的格子改科目；其他设置照常。</p>' +
      '<div class="preview-wrap"><canvas id="editCv"></canvas></div>' +
      '<div class="form" style="margin-top:14px">' +
      '<div><span class="flabel">标题</span><input id="q-title" value="' + esc(S.posterTitle) + '"></div>' +
      '<div><span class="flabel">底部说明</span><input id="q-edit-foot" value="' + esc(S.school + ' · ' + S.klass) + '"></div>' +
      '<div><span class="flabel">画风</span><div class="chiprow">' +
      Object.keys(Poster.THEMES).map(function (k) {
        return '<button class="' + (S.posterTheme === k ? 'on' : '') + '" data-act="ptheme-edit" data-v="' + k + '">' + Poster.THEMES[k].name + '</button>';
      }).join('') + '</div></div>' +
      '<div class="line"><button class="btn tonal" data-act="toggle-decor">装饰：' + (S.posterDecor ? '开' : '关') + '</button></div>' +
      '<p class="hint" id="editHint">点图上的任意格子可以改科目</p>' +
      '</div><div class="btnrow"><button class="btn filled" data-act="save-poster">保存</button><button class="btn tonal" data-act="close">取消</button></div>');
    requestAnimationFrame(function () {
      var cv = document.getElementById('editCv');
      if (!cv) return;
      bindPosterTap(cv);
      drawEditPoster();
    });
  }

  function drawEditPoster() {
    var cv = document.getElementById('editCv');
    if (!cv) return;
    var cfg = posterCfg();
    var st = curStyle();
    if (S.posterStyle === 'custom') Poster.drawCustom(cv, cfg, S.customStyle);
    else if (st.layout === 'table') Poster.drawTable(cv, cfg);
    else if (st.layout === 'minimal') Poster.drawMinimal(cv, cfg);
    else if (st.layout === 'elegant') Poster.drawElegant(cv, cfg);
    else Poster.draw(cv, cfg);
    // 选中格子高亮
    if (editSel) {
      var c = cv.getContext('2d');
      var geo = Poster.layoutGeo(cv.width, cv.height);
      var x = geo.left + geo.labelW + editSel.c * geo.colW;
      var y = geo.top + geo.headH + editSel.r * geo.rowH;
      c.strokeStyle = '#2d6cf6'; c.lineWidth = 6;
      c.strokeRect(x + 4, y + 4, geo.colW - 8, geo.rowH - 8);
    }
    var hint = document.getElementById('editHint');
    if (hint) hint.textContent = editSel
      ? '已选中 周' + '一二三四五'[editSel.c] + ' 第 ' + (editSel.r + 1) + ' 节，按「保存」写入'
      : '点图上的任意格子可以改科目';
  }

  function bindPosterTap(cv) {
    cv.addEventListener('click', function (e) {
      var rect = cv.getBoundingClientRect();
      var px = (e.clientX - rect.left) / rect.width * cv.width;
      var py = (e.clientY - rect.top) / rect.height * cv.height;
      var geo = Poster.layoutGeo(cv.width, cv.height);
      var c = Math.floor((px - geo.left - geo.labelW) / geo.colW);
      var r = Math.floor((py - geo.top - geo.headH) / geo.rowH);
      if (c < 0 || c > 4 || r < 0 || r > 7) return;
      editSel = { c: c, r: r };
      var key = (c + 1) + '-' + PERIODS[r + 1].id;
      var cur = data.lessons[key];
      var subs = Object.keys(SUBJECTS);
      openSheet('<h2>改科目</h2><p class="sub">周' + '一二三四五'[c] + ' 第 ' + (r + 1) + ' 节' +
        (cur ? ' · 现在是「' + subN(cur.subject) + '」' : ' · 现在是空的') + '</p>' +
        '<div class="chipwrap" style="margin-top:14px">' +
        subs.map(function (k) {
          return '<button class="' + (cur && cur.subject === k ? 'on' : '') + '" data-act="poster-set-sub" data-v="' + k + '" data-c="' + c + '" data-r="' + r + '">' + SUBJECTS[k].name + '</button>';
        }).join('') + '</div>' +
        (cur ? '<div class="btnrow"><button class="btn danger" data-act="poster-clear-sub" data-c="' + c + '" data-r="' + r + '">清空这格</button></div>' : '') +
        '<div class="btnrow"><button class="btn tonal" data-act="poster-edit-back">返回</button></div>');
    });
  }

  function setPosterCell(c, r, subject) {
    var key = (c + 1) + '-' + PERIODS[r + 1].id;
    if (subject) {
      var old = data.lessons[key] || {};
      data.lessons[key] = {
        subject: subject, teacher: old.teacher || '', room: old.room || '',
        note: old.note || '', week: old.week || '', progress: old.progress || ''
      };
    } else delete data.lessons[key];
    save();
  }

  /* ---- 快捷面板：增删行 + 快速改科目 ---- */
  function openQuickPanel() {
    var day = state.quickDay || todayDay() || 1;
    if (day > 5) day = 1;
    state.quickDay = day;
    var mode = S.viewMode || 'course';
    var s = '<div class="qpanel"><div class="qhead"><h2>快捷面板</h2>' +
      '<button class="upd-x" data-act="close" aria-label="关闭">✕</button></div>' +
      '<div class="modebar" style="margin-top:10px">' +
      [['course', '课程表'], ['time', '时刻表'], ['mix', '混合']].map(function (m) {
        return '<button class="' + (mode === m[0] ? 'on' : '') + '" data-act="set-view-mode" data-v="' + m[0] + '">' + m[1] + '</button>';
      }).join('') + '</div>' +
      '<p class="hint" style="margin-top:6px">直接改时间、名称和科目，改完自动保存。</p>' +
      '<div class="chiprow" style="margin-top:8px">' +
      [1, 2, 3, 4, 5].map(function (d) {
        return '<button class="' + (d === day ? 'on' : '') + '" data-act="q-day" data-v="' + d + '">' + DAYN[d] + '</button>';
      }).join('') + '</div>';
    PERIODS.forEach(function (p, i) {
      var key = day + '-' + p.id;
      var l = data.lessons[key];
      var sel = Object.keys(SUBJECTS).map(function (k) {
        return '<option value="' + k + '"' + (l && l.subject === k ? ' selected' : '') + '>' + SUBJECTS[k].name + '</option>';
      }).join('');
      s += '<div class="qrow">' +
        '<div class="qrow-top">' +
        '<input class="qin qlabel" data-qper="label" data-i="' + i + '" value="' + esc(p.label) + '" placeholder="节次">' +
        '<input class="qin qtime" type="time" data-qper="start" data-i="' + i + '" value="' + p.start + '">' +
        '<input class="qin qtime" type="time" data-qper="end" data-i="' + i + '" value="' + p.end + '">' +
        '<button class="iconbtn qdel" data-act="q-del-period" data-v="' + i + '" aria-label="删除这一行">✕</button>' +
        '</div>' +
        '<div class="qrow-bottom">' +
        '<select class="qin" data-qsub="' + key + '"><option value="">— 空 —</option>' + sel + '</select>' +
        '<button class="btn text" data-act="q-clear-cell" data-key="' + key + '">清空</button>' +
        '</div></div>';
    });
    s += '<div class="btnrow" style="margin-top:14px"><button class="btn filled block" data-act="q-add-period">＋ 添加一行</button></div></div>';
    openSheet(s);
  }

  /* ---- 节次设置 ---- */
  function openPeriods() {
    var rows = S.periods.map(function (p, i) {
      return '<div class="line" style="align-items:flex-end;margin-bottom:10px">' +
        '<div style="flex:0 0 76px"><span class="flabel">名称</span><input data-per="label" data-i="' + i + '" value="' + esc(p.label) + '"></div>' +
        '<div><span class="flabel">开始</span><input type="time" data-per="start" data-i="' + i + '" value="' + p.start + '"></div>' +
        '<div><span class="flabel">结束</span><input type="time" data-per="end" data-i="' + i + '" value="' + p.end + '"></div>' +
        '<button class="btn text" data-act="per-del" data-v="' + i + '" style="flex:0 0 44px;color:var(--md-error)">删</button></div>';
    }).join('');
    openSheet('<h2>节次设置</h2><p class="sub">可以加晚自习、改每节课的时间。</p>' + rows +
      '<div class="btnrow"><button class="btn tonal block" data-act="per-add">＋ 添加一节</button></div>' +
      '<div class="btnrow"><button class="btn filled" data-act="per-save">保存</button><button class="btn tonal" data-act="close">取消</button></div>');
  }

  /* ---- 科目颜色 ---- */
  function openSubColors() {
    var s = '<h2>科目颜色</h2><p class="sub">改了之后课表卡片、统计条全都跟着变。</p><div style="margin-top:12px">';
    Object.keys(SUBJECTS).forEach(function (k) {
      s += '<div style="display:flex;align-items:center;gap:12px;padding:8px 0">' +
        '<span style="flex:1;font-size:14px">' + SUBJECTS[k].name + '</span>' +
        '<input type="color" data-sub="' + k + '" value="' + subC(k) + '" style="width:56px;height:40px;padding:2px;flex:0 0 56px"></div>';
    });
    s += '</div><div class="btnrow"><button class="btn filled" data-act="sub-save">保存</button><button class="btn tonal" data-act="sub-reset">恢复默认</button></div>';
    openSheet(s);
  }

  /* ---- 成绩记录 ---- */
  function openGrades() {
    var g = data.grades.slice().sort(function (a, b) { return a.date < b.date ? 1 : -1; });
    var avg = g.length ? (g.reduce(function (s, x) { return s + (x.score / (x.full || 100)) * 100; }, 0) / g.length).toFixed(1) : '—';
    var s = '<h2>成绩记录</h2><p class="sub">整理了 ' + g.length + ' 次，折算平均 ' + avg + ' 分</p>';
    s += '<div class="form" style="margin-top:12px"><div class="line">' +
      '<select id="gr-sub">' + Object.keys(SUBJECTS).map(function (k) { return '<option value="' + k + '">' + SUBJECTS[k].name + '</option>'; }).join('') + '</select>' +
      '<input id="gr-name" placeholder="考试名称"></div>' +
      '<div class="line"><input id="gr-score" type="number" placeholder="得分"><input id="gr-full" type="number" placeholder="满分" value="100">' +
      '<input id="gr-date" type="date" style="max-width:150px"></div>' +
      '<button class="btn filled block" data-act="grade-add">记一笔</button></div>';
    if (!g.length) s += '<p class="hint" style="margin-top:16px">还没有成绩记录。</p>';
    g.forEach(function (x, i) {
      var pct = Math.round(x.score / (x.full || 100) * 100);
      s += '<div style="margin-top:14px"><div style="display:flex;justify-content:space-between;font-size:13px">' +
        '<b>' + esc(subN(x.subject)) + ' · ' + esc(x.name || '测验') + '</b>' +
        '<span style="color:var(--md-on-surface-variant)">' + x.score + '/' + (x.full || 100) + ' · ' + x.date + '</span></div>' +
        '<div class="bar"><i style="width:' + pct + '%;background:' + subC(x.subject) + '"></i></div></div>';
    });
    s += '<div class="btnrow"><button class="btn text" data-act="close">关闭</button></div>';
    openSheet(s);
  }

  /* ---- 班级切换 ---- */
  function openProfiles() {
    var s = '<h2>班级切换</h2><p class="sub">每个班级一张独立的课表，互不影响。</p>';
    data.profiles.forEach(function (p, i) {
      var cnt = Object.keys(p.lessons || {}).length;
      s += '<button class="tile" data-act="profile-switch" data-v="' + i + '">' +
        '<div class="ico">' + (i === (data.activeProfile || 0) ? '✓' : '') + '</div>' +
        '<div class="txt"><b>' + esc(p.name) + '</b><span>' + cnt + ' 节课</span></div>' +
        (i === (data.activeProfile || 0) ? '<span class="chip">当前</span>' : '') + '</button>';
    });
    s += '<div class="form" style="margin-top:12px"><input id="pf-name" placeholder="新班级名称，如 九年级 (1) 班">' +
      '<button class="btn tonal block" data-act="profile-add">新建空课表</button></div>' +
      '<div class="btnrow"><button class="btn text" data-act="close">关闭</button></div>';
    openSheet(s);
  }

  /* ---- 搬移调课 ---- */
  function doMove(from, to) {
    if (!from || !to || from === to) return;
    var a = data.lessons[from], b = data.lessons[to];
    if (!a) return;
    data.lessons[to] = a;
    if (b) data.lessons[from] = b; else delete data.lessons[from];
    if (!data.swapLog) data.swapLog = [];
    data.swapLog.unshift({ from: from, to: to, at: Date.now() });
    if (data.swapLog.length > 30) data.swapLog.pop();
    save();
  }


  function nativeTodayPayload() {
    var days = [];
    for (var d = 1; d <= 5; d++) {
      var rows = PERIODS.map(function (p) {
        var key = d + '-' + p.id;
        var l = data.lessons[key];
        return {
          key: key, label: p.label, start: p.start, end: p.end,
          name: l && !weekFiltered(l) ? subN(l.subject) : '',
          teacher: l && !weekFiltered(l) ? (l.teacher || '') : '',
          room: l && !weekFiltered(l) ? (l.room || '') : '',
          week: l && l.week ? l.week : '',
          color: l ? subC(l.subject) : ''
        };
      });
      var nextText = '';
      if (d === todayDay()) {
        var nx = nextPeriod();
        if (nx >= 0) {
          var np = PERIODS[nx], nl2 = data.lessons[d + '-' + np.id];
          var doing = nx === periodNow();
          nextText = (doing ? '正在上 · ' : '下一节 · ') + np.full + ' · ' + (nl2 ? subN(nl2.subject) : '空课') + (nl2 && nl2.room ? ' · ' + nl2.room : '');
        }
      }
      days.push({ d: d, name: DAYN[d], date: md(dayDate(d)), rows: rows, nextText: nextText });
    }
    return JSON.stringify({
      week: weekNo(), school: S.school, klass: S.klass,
      todayDay: todayDay(), days: days
    });
  }

  function nativeWeekPayload() {
    var dates = [];
    for (var d = 1; d <= 5; d++) dates.push({ d: d, name: DAYN[d], date: md(dayDate(d)) });
    var periods = PERIODS.map(function (p) { return { id: p.id, label: p.label, start: p.start }; });
    var cells = {};
    for (var c = 1; c <= 5; c++) {
      PERIODS.forEach(function (p) {
        var key = c + '-' + p.id, l = data.lessons[key];
        if (!l) return;
        cells[key] = {
          short: subS(l.subject),
          teacher: l.teacher || '',
          color: subC(l.subject),
          hidden: !!weekFiltered(l)
        };
      });
    }
    return JSON.stringify({
      week: weekNo(), range: md(dayDate(1)) + ' – ' + md(dayDate(5)),
      weekType: weekType() === 'odd' ? '单周' : '双周',
      dates: dates, periods: periods, cells: cells
    });
  }

  function widgetPayload() {
    var day = state.day, real = isReal(day);
    var nowIdx = real ? periodNow() : -1;
    var nextIdx = real ? nextPeriod() : -1;
    var head = DAYN[day] + ' · 第 ' + weekNo() + ' 周';
    var body = '今天没有课';
    if (nextIdx >= 0) {
      var l = data.lessons[day + '-' + PERIODS[nextIdx].id];
      var p = PERIODS[nextIdx];
      body = l ? ((nowIdx === nextIdx ? '正在上 ' : '下一节 ') + subN(l.subject) + ' ' + p.start)
               : ('下一节 ' + p.label + ' ' + p.start);
    } else if (PERIODS.length && nowMin() > hm(PERIODS[PERIODS.length - 1].end)) {
      body = '今天的课结束了';
    }
    var lines = [body];
    var started = false;
    PERIODS.forEach(function (p2) {
      var l2 = data.lessons[day + '-' + p2.id];
      if (!l2 || weekFiltered(l2)) return;
      if (p2.start === (PERIODS[nextIdx] || {}).start) started = true;
      if (!started) return;
      if (lines.length < 4) lines.push(p2.start + ' ' + subN(l2.subject));
    });
    try { return JSON.stringify({ title: head, body: body, lines: lines }); } catch (e) { return ''; }
  }

  function shareRows() {
    var out = [];
    for (var i = 0; i < PERIODS.length; i++) {
      var l = data.lessons[state.day + '-' + PERIODS[i].id];
      if (l && !weekFiltered(l)) out.push({ slot: PERIODS[i].label, name: subN(l.subject), time: PERIODS[i].start });
    }
    return out.slice(0, 9);
  }
  function shareText() {
    var arr = [];
    for (var i = 1; i < PERIODS.length; i++) {
      var l = data.lessons[state.day + '-' + PERIODS[i].id];
      if (l && !weekFiltered(l)) arr.push(subS(l.subject));
    }
    return (S.klass + DAYN[state.day] + '：' + arr.join('/')).slice(0, 40);
  }
  function makeShareCard() {
    var cfg = posterCfg();
    cfg.shareDay = state.day;
    cfg.shareRows = shareRows();
    var qr = null;
    try { qr = QR.build(shareText()); } catch (e) {}
    var cv = document.createElement('canvas');
    Poster.drawShareCard(cv, cfg, qr);
    return cv;
  }


  /* ---- 打卡 ---- */
  function ymd(d) { return d.getFullYear() + '-' + pad(d.getMonth() + 1) + '-' + pad(d.getDate()); }
  function openTeachers() {
    var map = data.teacherMap || {};
    var s = '<h2>老师快捷</h2><p class="sub">绑定后，改课时一选科目就自动带出老师。</p><div style="margin-top:14px">';
    var keys = Object.keys(map);
    if (!keys.length) s += '<p class="hint">还没有绑定。改课时勾上「把科目和老师记住」会自动记录，也可以在下面手动加。</p>';
    keys.forEach(function (k) {
      s += '<div class="tile" style="cursor:default">' +
        '<div class="ico" style="background:' + subC(k) + '22;color:' + subC(k) + '">' + subS(k).slice(0, 1) + '</div>' +
        '<div class="txt"><b>' + esc(subN(k)) + '</b><span>' + esc(map[k]) + '</span></div>' +
        '<button class="btn text" data-act="unbind" data-v="' + k + '">解除</button></div>';
    });
    s += '</div><div class="form" style="margin-top:14px"><div class="line">' +
      '<select id="tm-sub">' + Object.keys(SUBJECTS).map(function (k) { return '<option value="' + k + '">' + SUBJECTS[k].name + '</option>'; }).join('') + '</select>' +
      '<input id="tm-teacher" placeholder="老师姓名"></div>' +
      '<button class="btn filled block" data-act="bind-add">绑定</button></div>' +
      '<div class="btnrow"><button class="btn text" data-act="close">关闭</button></div>';
    openSheet(s);
  }

  function openCheckin() {
    if (!data.checkins) data.checkins = [];
    var today = ymd(new Date());
    var done = data.checkins.indexOf(today) >= 0;
    var streak = 0, d = new Date();
    for (;;) {
      if (data.checkins.indexOf(ymd(d)) >= 0) { streak++; d.setDate(d.getDate() - 1); } else break;
    }
    var total = data.checkins.length;
    openSheet('<h2>学习打卡</h2><p class="sub">连续 ' + streak + ' 天 · 累计 ' + total + ' 天</p>' +
      '<div style="text-align:center;padding:28px 0"><div style="font-size:64px;font-weight:700;letter-spacing:-.03em">' + streak + '</div>' +
      '<div style="font-size:13px;color:var(--md-on-surface-variant)">连续打卡天数</div></div>' +
      '<div class="btnrow"><button class="btn ' + (done ? 'tonal' : 'filled') + '" data-act="checkin-do">' +
      (done ? '今天已经打过卡了' : '今天打卡') + '</button></div>' +
      '<div class="btnrow"><button class="btn text" data-act="close">关闭</button></div>');
  }

  /* ---- 成绩趋势 ---- */
  function openTrend() {
    openSheet('<h2>成绩趋势</h2><p class="sub">按时间看每次考试的折算分</p>' +
      '<div class="preview-wrap" style="margin-top:12px"><canvas id="trendCv"></canvas></div>' +
      '<div class="btnrow"><button class="btn text" data-act="close">关闭</button></div>');
    requestAnimationFrame(function () {
      var cv = document.getElementById('trendCv');
      if (!cv) return;
      var g = data.grades.slice().sort(function (a, b) { return a.date < b.date ? -1 : 1; });
      var W2 = 900, H2 = 460;
      cv.width = W2; cv.height = H2;
      var c = cv.getContext('2d');
      c.fillStyle = '#fff'; c.fillRect(0, 0, W2, H2);
      c.strokeStyle = '#e8ebf2'; c.lineWidth = 2;
      for (var i = 0; i <= 4; i++) {
        var y = 40 + i * (H2 - 100) / 4;
        c.beginPath(); c.moveTo(60, y); c.lineTo(W2 - 30, y); c.stroke();
        c.fillStyle = '#9aa3b2'; c.font = '20px "PingFang SC",sans-serif'; c.textAlign = 'left';
        c.fillText(String(100 - i * 25), 12, y + 7);
      }
      if (g.length < 2) {
        c.fillStyle = '#9aa3b2'; c.font = '24px "PingFang SC",sans-serif'; c.textAlign = 'center';
        c.fillText('至少记录两次成绩才能画趋势', W2 / 2, H2 / 2);
        return;
      }
      var step = (W2 - 110) / (g.length - 1);
      c.beginPath();
      g.forEach(function (x, i) {
        var v = Math.max(0, Math.min(100, x.score / (x.full || 100) * 100));
        var px = 70 + i * step, py = 40 + (100 - v) / 100 * (H2 - 100);
        if (i === 0) c.moveTo(px, py); else c.lineTo(px, py);
      });
      c.strokeStyle = '#2d6cf6'; c.lineWidth = 5; c.lineJoin = 'round'; c.stroke();
      g.forEach(function (x, i) {
        var v = Math.max(0, Math.min(100, x.score / (x.full || 100) * 100));
        var px = 70 + i * step, py = 40 + (100 - v) / 100 * (H2 - 100);
        c.beginPath(); c.arc(px, py, 9, 0, Math.PI * 2);
        c.fillStyle = '#2d6cf6'; c.fill();
        c.fillStyle = '#17203a'; c.font = '22px "PingFang SC",sans-serif'; c.textAlign = 'center';
        c.fillText(Math.round(v), px, py - 20);
      });
    });
  }

  /* ---- 朗读 ---- */
  function speakTimetable() {
    if (!('speechSynthesis' in window)) { toast('这台手机不支持朗读'); return; }
    var txt = '第 ' + weekNo() + ' 周，' + DAYN[state.day] + '。';
    var rows = shareRows();
    if (!rows.length) txt += '今天没有课。';
    else {
      rows.forEach(function (r) { txt += r.slot + '，' + r.name + '，' + r.time + '。'; });
    }
    try {
      speechSynthesis.cancel();
      var u = new SpeechSynthesisUtterance(txt);
      u.lang = 'zh-CN'; u.rate = 0.95;
      speechSynthesis.speak(u);
      toast('开始朗读今天的课表');
    } catch (e) { toast('朗读失败'); }
  }

  /* ---- 今天还要上几节 ---- */
  function openTodayLeft() {
    var real = isReal(state.day);
    var m = nowMin(), left = 0, rest = 0;
    PERIODS.forEach(function (p) {
      if (hm(p.end) > m) {
        var l = data.lessons[state.day + '-' + p.id];
        if (l && !weekFiltered(l)) { left++; rest += hm(p.end) - Math.max(m, hm(p.start)); }
      }
    });
    var lastEnd = PERIODS.length ? PERIODS[PERIODS.length - 1].end : '—';
    openSheet('<h2>还要上几节</h2><p class="sub">' + DAYN[state.day] + ' · ' + (real ? '今天' : '选中这天') + '</p>' +
      '<div class="stat" style="margin-top:16px">' +
      '<div><b>' + left + '</b><span>还剩几节</span></div>' +
      '<div><b>' + Math.floor(rest / 60) + 'h' + (rest % 60) + 'm</b><span>上课时间</span></div>' +
      '<div><b>' + lastEnd + '</b><span>最后一节</span></div></div>' +
      '<div class="btnrow"><button class="btn text" data-act="close">知道了</button></div>');
  }



  /* ---- 换课记录 ---- */
  function openSwapLog() {
    var log = data.swapLog || [];
    var s = '<h2>换课记录</h2><p class="sub">最近的搬移可以撤销</p>';
    if (!log.length) s += '<p class="hint" style="margin-top:14px">还没有搬过课。在课程详情里点「搬到别的格子」。</p>';
    log.slice(0, 12).forEach(function (x, i) {
      var f = x.from.split('-'), t = x.to.split('-');
      s += '<div class="tile" style="cursor:default"><div class="ico">' + (i + 1) + '</div>' +
        '<div class="txt"><b>' + DAYN[+f[0]] + ' ' + periodLabel(f[1]) + ' → ' + DAYN[+t[0]] + ' ' + periodLabel(t[1]) + '</b>' +
        '<span>' + new Date(x.at).toLocaleString('zh-CN', { hour12: false }).slice(5, 16) + '</span></div>' +
        '<button class="btn text" data-act="swap-undo" data-v="' + i + '">撤销</button></div>';
    });
    s += '<div class="btnrow"><button class="btn text" data-act="close">关闭</button></div>';
    openSheet(s);
  }
  function periodLabel(pid) {
    var p = PERIODS.filter(function (x) { return x.id === pid; })[0];
    return p ? p.label : pid;
  }

  /* ---- 课程进度 ---- */
  function openProgress() {
    var rows = [];
    Object.keys(data.lessons).forEach(function (k) {
      var l = data.lessons[k];
      if (l && l.progress) rows.push({ k: k, l: l });
    });
    var s = '<h2>课程进度</h2><p class="sub">在课程详情里可以写「讲到第几章」</p>';
    if (!rows.length) s += '<p class="hint" style="margin-top:14px">还没有记录。打开任意一节课 → 记进度。</p>';
    rows.slice(0, 30).forEach(function (r2) {
      s += '<button class="tile" data-act="open" data-key="' + r2.k + '">' +
        '<div class="ico" style="background:' + subC(r2.l.subject) + '22;color:' + subC(r2.l.subject) + '">' + subS(r2.l.subject).slice(0, 1) + '</div>' +
        '<div class="txt"><b>' + esc(subN(r2.l.subject)) + '</b><span>' + esc(r2.l.progress) + '</span></div></button>';
    });
    s += '<div class="btnrow"><button class="btn text" data-act="close">关闭</button></div>';
    openSheet(s);
  }

  /* ---- 课表模板 ---- */
  function openTemplate() {
    var s = '<h2>课表模板</h2><p class="sub">常规周、考试周各存一份，切换即可</p>';
    data.profiles.forEach(function (p, i) {
      s += '<button class="tile" data-act="profile-switch" data-v="' + i + '">' +
        '<div class="ico">' + (i === (data.activeProfile || 0) ? '✓' : '') + '</div>' +
        '<div class="txt"><b>' + esc(p.name) + '</b><span>' + Object.keys(p.lessons || {}).length + ' 节课</span></div>' +
        (i === (data.activeProfile || 0) ? '<span class="chip">当前</span>' : '') + '</button>';
    });
    s += '<div class="form" style="margin-top:12px"><input id="tpl-name" placeholder="模板名，如 考试周">' +
      '<button class="btn tonal block" data-act="tpl-copy">复制当前课表为这个模板</button></div>' +
      '<div class="btnrow"><button class="btn text" data-act="close">关闭</button></div>';
    openSheet(s);
  }

  /* ---- 共享课表（码） ---- */
  function makeShareCode() {
    var payload = { v: 1, s: S.klass, l: {} };
    Object.keys(data.lessons).forEach(function (k) {
      var x = data.lessons[k];
      payload.l[k] = [x.subject, x.teacher || '', x.room || '', x.note || ''];
    });
    return btoa(unescape(encodeURIComponent(JSON.stringify(payload))));
  }
  function openShareCode() {
    var code = makeShareCode();
    openSheet('<h2>共享课表</h2><p class="sub">把这段代码发给同学，他在「导入」里粘贴就能得到同一张课表</p>' +
      '<textarea id="codeBox" readonly style="min-height:150px;margin-top:12px;font-size:12px">' + esc(code) + '</textarea>' +
      '<div class="btnrow"><button class="btn filled" data-act="code-copy">复制</button>' +
      '<button class="btn tonal" data-act="code-import">导入别人的码</button></div>' +
      '<p class="hint">共 ' + Object.keys(data.lessons).length + ' 节课 · ' + Math.round(code.length / 1024 * 10) / 10 + ' KB</p>');
  }

  /* ---- 学习时长 ---- */
  function openFocusStats() {
    var log = data.focusLog || [];
    var week = [];
    for (var i = 6; i >= 0; i--) {
      var d = new Date(); d.setDate(d.getDate() - i);
      var key = ymd(d);
      var min = log.filter(function (x) { return x.date === key; }).reduce(function (a, b) { return a + b.minutes; }, 0);
      week.push({ label: ['日', '一', '二', '三', '四', '五', '六'][d.getDay()], min: min });
    }
    var total = week.reduce(function (a, b) { return a + b.min; }, 0);
    var max = Math.max.apply(null, week.map(function (w) { return w.min; })) || 1;
    var s = '<h2>学习时长</h2><p class="sub">近 7 天专注 ' + total + ' 分钟</p><div style="margin-top:18px">';
    week.forEach(function (w) {
      s += '<div style="display:flex;align-items:center;gap:10px;margin-bottom:12px">' +
        '<span style="width:24px;font-size:13px;color:var(--md-on-surface-variant)">' + w.label + '</span>' +
        '<div class="bar" style="flex:1"><i style="width:' + Math.round(w.min / max * 100) + '%"></i></div>' +
        '<span style="width:52px;text-align:right;font-size:12px;color:var(--md-on-surface-variant)">' + w.min + 'm</span></div>';
    });
    s += '</div><p class="hint">每次番茄钟跑完自动记一笔。</p><div class="btnrow"><button class="btn text" data-act="close">关闭</button></div>';
    openSheet(s);
  }

  /* ---- 深色主题 ---- */
  function openDarkTheme() {
    var presets = [
      { name: '夜蓝', color: '#4a63c8' },
      { name: '墨绿', color: '#3f8f6e' },
      { name: '暗紫', color: '#7c5bb8' },
      { name: '酒红', color: '#a8495a' },
      { name: '石墨', color: '#6b7280' }
    ];
    var s = '<h2>深色主题</h2><p class="sub">深色模式下的主色调</p><div class="swatches">';
    presets.forEach(function (p) {
      s += '<button class="swatch' + (S.darkSeed === p.color ? ' on' : '') + '" data-act="set-darkseed" data-v="' + p.color + '"><i style="background:' + p.color + '"></i>' + p.name + '</button>';
    });
    s += '</div><div class="btnrow"><button class="btn ' + (S.dark ? 'tonal' : 'filled') + '" data-act="setdark" data-v="1">切到深色看效果</button></div>' +
      '<div class="btnrow"><button class="btn text" data-act="close">关闭</button></div>';
    openSheet(s);
  }



  /* ---- 天气 ---- */
  var WEATHER_TXT = {
    0: ['晴', '☀️'], 1: ['多云', '🌤'], 2: ['多云', '⛅'], 3: ['阴', '☁️'],
    45: ['有雾', '🌫'], 48: ['雾凇', '🌫'],
    51: ['小毛雨', '🌦'], 53: ['毛毛雨', '🌦'], 55: ['毛毛雨', '🌧'],
    61: ['小雨', '🌦'], 63: ['中雨', '🌧'], 65: ['大雨', '🌧'],
    71: ['小雪', '🌨'], 73: ['中雪', '🌨'], 75: ['大雪', '❄️'],
    80: ['阵雨', '🌦'], 81: ['阵雨', '🌧'], 82: ['强阵雨', '⛈'],
    95: ['雷阵雨', '⛈'], 96: ['雷雨冰雹', '⛈'], 99: ['雷雨冰雹', '⛈']
  };
  function weatherLabel(code) { return WEATHER_TXT[code] || ['未知', '🌡']; }

  /* 旧版 open-meteo 版 loadWeather 已被下方 vvhan 优先的版本取代，这里只保留渲染函数供回退使用 */
  function renderWeather(w) {
    var box = document.getElementById('w-body');
    if (!box || !w) return;
    var lab = weatherLabel(w.cur.weather_code);
    var html = '<div style="display:flex;align-items:center;gap:16px">' +
      '<div style="font-size:46px">' + lab[1] + '</div>' +
      '<div><div style="font-size:32px;font-weight:700">' + Math.round(w.cur.temperature_2m) + '°</div>' +
      '<div style="font-size:13px;color:var(--md-on-surface-variant)">' + esc(w.name) + ' · ' + lab[0] + '</div></div></div>';
    html += '<div class="stat" style="margin-top:16px">';
    for (var i = 0; i < 3; i++) {
      var code = w.daily.weather_code[i];
      var l2 = weatherLabel(code);
      html += '<div><b>' + l2[1] + '</b><span>' + Math.round(w.daily.temperature_2m_max[i]) + '° / ' +
        Math.round(w.daily.temperature_2m_min[i]) + '°</span></div>';
    }
    html += '</div><p class="hint">数据来自 open-meteo，仅在你点获取时联网。</p>';
    box.innerHTML = html;
  }
  function openWeather() {
    openSheet('<h2>天气</h2><p class="sub">决定今天穿什么、带不带伞</p>' +
      '<div class="form" style="margin-top:12px"><div class="line"><input id="w-city" value="' + esc(S.city) + '" placeholder="城市，如 北京">' +
      '<button class="btn tonal" data-act="weather-fetch" style="flex:0 0 92px">获取</button></div></div>' +
      '<div id="w-body" style="margin-top:16px"></div>' +
      '<div class="btnrow"><button class="btn text" data-act="close">关闭</button></div>');
    if (S.weather) renderWeather(S.weather);
  }

  /* ---- 上课提醒 ---- */
  function pushReminders() {
    if (!window.AndroidBridge || !window.AndroidBridge.scheduleReminders) {
      toast('这个环境不支持系统通知（用 APK 版可以）');
      return;
    }
    try {
      if (S.remindOn && window.AndroidBridge.requestNotifications) window.AndroidBridge.requestNotifications();
      if (!S.remindOn) { window.AndroidBridge.scheduleReminders('[]'); toast('提醒已关闭'); return; }
      var items = [];
      PERIODS.forEach(function (p) {
        var l = data.lessons[state.day + '-' + p.id];
        if (!l || weekFiltered(l)) return;
        items.push({ time: p.start, name: subN(l.subject), room: l.room || '' });
      });
      window.AndroidBridge.scheduleReminders(JSON.stringify({ min: S.remindMin, items: items }));
      toast('已排程 ' + items.length + ' 节课');
    } catch (e) { toast('排程失败'); }
  }
  function openRemind() {
    openSheet('<h2>上课提醒</h2><p class="sub">课前几分钟弹一条通知</p>' +
      '<label class="switchrow" style="margin-top:12px"><input type="checkbox" id="rm-on"' + (S.remindOn ? ' checked' : '') + '><span>开启提醒</span></label>' +
      '<div class="form"><div><span class="flabel">提前几分钟</span><input id="rm-min" type="number" min="1" max="30" value="' + S.remindMin + '"></div></div>' +
      '<div class="btnrow"><button class="btn filled" data-act="remind-save">保存并排程</button><button class="btn tonal" data-act="remind-test">发一条试试</button></div>' +
      '<p class="hint">只排今天剩下的课；每次打开 App 会重新排。首次使用需要允许通知权限。</p>');
  }

  /* ---- 成绩单 ---- */
  function openReport() {
    var g = data.grades.slice().sort(function (a, b) { return a.date < b.date ? 1 : -1; });
    if (!g.length) { toast('先在「成绩记录」里记几条'); return; }
    var rows = g.map(function (x) {
      return [subN(x.subject), x.name || '测验', x.score, x.full || 100, Math.round(x.score / (x.full || 100) * 100), x.date];
    });
    openSheet('<h2>成绩单</h2><p class="sub">' + g.length + ' 条记录 · 平均 ' +
      (g.reduce(function (a, x) { return a + x.score / (x.full || 100) * 100; }, 0) / g.length).toFixed(1) + '</p>' +
      '<div class="preview-wrap" style="margin-top:12px"><canvas id="repCv"></canvas></div>' +
      '<div class="btnrow"><button class="btn filled" data-act="report-png">导出 PNG</button>' +
      '<button class="btn tonal" data-act="report-pdf">导出 PDF</button></div>' +
      '<div class="btnrow"><button class="btn text" data-act="close">关闭</button></div>');
    requestAnimationFrame(function () {
      var cv = document.getElementById('repCv');
      if (cv) Poster.drawReport(cv, rows, posterCfg());
    });
  }

  /* ---- 学期日历 ---- */
  function renderCalendar() {
    var marks = {};
    (data.exams || []).forEach(function (e) {
      var p = e.date.split('-');
      if (+p[0] === state.calYear && +p[1] === state.calMonth) marks[+p[2]] = e.name;
    });
    var cv = document.getElementById('calCv');
    if (!cv) return;
    Poster.drawCalendar(cv, { year: state.calYear, month: state.calMonth, marks: marks, theme: curStyle().palette });
  }
  function openCalendar() {
    var d = new Date();
    if (!state.calYear) { state.calYear = d.getFullYear(); state.calMonth = d.getMonth() + 1; }
    openSheet('<h2>学期日历</h2><p class="sub">考试日期会标在格子里</p>' +
      '<div class="preview-wrap" style="margin-top:12px"><canvas id="calCv"></canvas></div>' +
      '<div class="btnrow"><button class="btn tonal" data-act="cal-prev">上个月</button>' +
      '<button class="btn tonal" data-act="cal-next">下个月</button></div>' +
      '<div class="btnrow"><button class="btn text" data-act="cal-today">回到本月</button><button class="btn text" data-act="close">关闭</button></div>');
    requestAnimationFrame(renderCalendar);
  }

  /* ---- 课表壁纸 ---- */
  function openWallpaper() {
    openSheet('<h2>课表壁纸</h2><p class="sub">1080 × 2400，竖屏手机一拍即用</p>' +
      '<div class="preview-wrap" style="margin-top:12px"><canvas id="wpCv" style="max-height:44vh;width:auto;margin:0 auto"></canvas></div>' +
      '<div class="btnrow"><button class="btn filled" data-act="wallpaper-save">保存到相册</button><button class="btn text" data-act="close">关闭</button></div>');
    requestAnimationFrame(function () {
      var cv = document.getElementById('wpCv');
      if (cv) Poster.drawWallpaper(cv, posterCfg());
    });
  }



  /* ---- 语录 ---- */
  function quoteBar() {
    var q = S.quote || { text: LOCAL_QUOTES[0], from: '' };
    return '<button class="quote" data-act="quote-refresh"><span>' + esc(q.text) + '</span>' +
      (q.from ? '<em>— ' + esc(q.from) + '</em>' : '') +
      '<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M20 12a8 8 0 1 1-2.3-5.6"/><path d="M20 4v5h-5"/></svg></button>';
  }
  function loadQuote(force) {
    var q = S.quote;
    if (!force && q && q.at && Date.now() - q.at < 3600 * 1000) return;
    fetch('https://v1.hitokoto.cn/?c=d&c=i&c=k&encode=json')
      .then(function (r) { return r.json(); })
      .then(function (d) {
        if (!d || !d.hitokoto) throw new Error('empty');
        S.quote = { text: d.hitokoto, from: (d.from || '').slice(0, 12), at: Date.now() };
        save(); refreshQuoteDom();
      })
      .catch(function () {
        var pick = LOCAL_QUOTES[Math.floor(Math.random() * LOCAL_QUOTES.length)];
        S.quote = { text: pick, from: '青禾', at: Date.now() };
        save(); refreshQuoteDom();
      });
  }
  function refreshQuoteDom() {
    var el = document.querySelector('.quote');
    if (el) el.outerHTML = quoteBar();
  }

  /* ---- 联网：原生桥优先 ---- */
  function httpGet(url) {
    if (window.AndroidBridge && window.AndroidBridge.httpGet) {
      try { return window.AndroidBridge.httpGet(url); } catch (e) { return ''; }
    }
    return null;
  }

  /* ---- 天气（国内 vvhan，失败回退 open-meteo） ---- */
  function loadWeather() {
    var box = document.getElementById('w-body');
    if (box) box.innerHTML = '<p class="hint">正在获取…</p>';
    var city = ((document.getElementById('w-city') || {}).value || S.city || '北京').trim();

    var raw = httpGet('https://api.vvhan.com/api/weather?city=' + encodeURIComponent(city));
    if (raw) {
      try {
        var j = JSON.parse(raw);
        if (j && j.success && j.data) {
          var d = j.data;
          S.city = city;
          S.weather = { src: 'vvhan', city: j.city || city, now: d.type, low: d.low, high: d.high, tip: d.tip || d.air_tips || '', air: d.air_level || '', at: Date.now() };
          save(); renderWeatherVvhan(S.weather);
          return;
        }
      } catch (e) {}
    }
    // 回退：open-meteo（浏览器里也能跑）
    fetch('https://geocoding-api.open-meteo.com/v1/search?name=' + encodeURIComponent(city) + '&count=1&language=zh&format=json')
      .then(function (r) { return r.json(); })
      .then(function (g) {
        if (!g.results || !g.results.length) throw new Error('没找到这个城市');
        var loc = g.results[0];
        return fetch('https://api.open-meteo.com/v1/forecast?latitude=' + loc.latitude + '&longitude=' + loc.longitude +
          '&current=temperature_2m,weather_code&daily=weather_code,temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=3')
          .then(function (r2) { return r2.json(); })
          .then(function (w) {
            S.city = city;
            S.weather = { src: 'open-meteo', at: Date.now(), cur: w.current, daily: w.daily, name: loc.name };
            save(); renderWeather(S.weather);
          });
      })
      .catch(function (e) {
        var b2 = document.getElementById('w-body');
        if (b2) b2.innerHTML = '<p class="hint">获取失败（' + (e.message || '网络不通') + '）。天气需要网络，其他功能都可以离线用。</p>';
      });
  }
  function renderWeatherVvhan(w) {
    var box = document.getElementById('w-body');
    if (!box) return;
    box.innerHTML =
      '<div style="display:flex;align-items:center;gap:18px">' +
      '<div style="font-size:44px">' + weatherIcon(w.now) + '</div>' +
      '<div><div style="font-size:30px;font-weight:700">' + esc(w.now) + '</div>' +
      '<div style="font-size:13px;color:var(--md-on-surface-variant)">' + esc(w.city) + ' · ' + esc(w.low) + '° ~ ' + esc(w.high) + '°' +
      (w.air ? ' · 空气 ' + esc(w.air) : '') + '</div></div></div>' +
      (w.tip ? '<p class="hint" style="margin-top:14px">' + esc(w.tip) + '</p>' : '') +
      '<p class="hint">数据来自 vvhan 天气接口，只在点获取时联网。</p>';
  }
  function weatherIcon(t) {
    t = t || '';
    if (t.indexOf('雷') >= 0) return '⛈';
    if (t.indexOf('雪') >= 0) return '❄️';
    if (t.indexOf('雨') >= 0) return '🌧';
    if (t.indexOf('阴') >= 0) return '☁️';
    if (t.indexOf('云') >= 0) return '⛅';
    if (t.indexOf('雾') >= 0 || t.indexOf('霾') >= 0) return '🌫';
    return '☀️';
  }

  /* ---- 检查更新 ---- */
  function cmpVersion(a, b) {
    var pa = String(a).replace(/^v/, '').split('.').map(Number);
    var pb = String(b).replace(/^v/, '').split('.').map(Number);
    for (var i = 0; i < Math.max(pa.length, pb.length); i++) {
      var x = pa[i] || 0, y = pb[i] || 0;
      if (x > y) return 1;
      if (x < y) return -1;
    }
    return 0;
  }
  function parseReleaseVersion(rel) {
    // 1) 优先用 release 名称里的「vX.Y.Z」
    var m = /v?(\d+(?:\.\d+){1,2})/.exec(String(rel.name || ''));
    if (m) return m[1];
    // 2) 其次用 tag
    m = /v?(\d+(?:\.\d+){1,2})/.exec(String(rel.tag_name || ''));
    return m ? m[1] : '';
  }
  function setUpdateStatus(text) {
    var st = document.getElementById('upd-status');
    if (st) st.textContent = text;
  }
  function checkUpdate(silent) {
    if (!S.autoUpdate && silent) return;
    setUpdateStatus('正在检查…');
    var done = false;
    var finish = function (msg) { if (!done) { done = true; setUpdateStatus(msg); } };

    // 原生桥优先（绕开 WebView 跨域/无网判断）
    var raw = (window.AndroidBridge && window.AndroidBridge.httpGet) ? window.AndroidBridge.httpGet('https://api.github.com/repos/' + REPO + '/releases/latest') : '';
    var p;
    if (raw) {
      try { p = Promise.resolve(JSON.parse(raw)); }
      catch (e) { p = Promise.reject(e); }
    } else {
      p = fetch('https://api.github.com/repos/' + REPO + '/releases/latest', { headers: { 'Accept': 'application/vnd.github+json' } })
        .then(function (r) { if (!r.ok) throw new Error('HTTP ' + r.status); return r.json(); });
    }

    p.then(function (d) {
      if (!d || !d.tag_name) throw new Error('无数据');
      S.lastTag = d.tag_name;
      S.lastCheck = Date.now();
      save();
      var ver = parseReleaseVersion(d) || d.tag_name.replace(/^v/, '');
      var apk = (d.assets || []).filter(function (a) { return /\.apk$/.test(a.name) && a.size > 500000; })[0]
             || (d.assets || []).filter(function (a) { return /\.apk$/.test(a.name); })[0];
      if (!apk) throw new Error('没有安装包');
      var newer = cmpVersion(ver, APP_VERSION) > 0;
      finish(newer ? '发现新版本 v' + ver : '已是最新（v' + APP_VERSION + '）');
      if (newer) {
        showUpdate(d, apk, ver);
      } else if (!silent) {
        toast('已是最新版本 v' + APP_VERSION);
      }
    }).catch(function (e) {
      var msg = '检查失败：' + (e && e.message ? e.message : '无网络');
      finish(msg);
      if (!silent) toast(msg);
    });
  }
  var updState = null;

  function showUpdate(rel, apk, ver) {
    var latest = ver || parseReleaseVersion(rel) || (rel.tag_name || rel.name || '').replace(/^v/, '');
    var notes = (rel.body || '').replace(/\r/g, '').trim();
    if (notes.length > 1200) notes = notes.slice(0, 1200) + '…';
    updState = { url: apk.browser_download_url, name: apk.name, phase: 'ready' };
    openSheet('<div class="upd">' +
      '<div class="upd-head"><div><h2>发现新版本</h2><p class="sub">版本 ' + esc(rel.tag_name || rel.name) + '</p></div>' +
      '<button class="upd-x" data-act="close" aria-label="关闭">✕</button></div>' +
      '<div class="upd-prog" id="updProg"><div class="upd-prog-t" id="updProgText">准备下载</div>' +
      '<div class="upd-bar"><i id="updBar"></i></div></div>' +
      '<div class="upd-info"><div><span>当前版本</span><b>' + esc(APP_VERSION) + '</b></div>' +
      '<div><span>更新至</span><b>' + esc(latest) + '</b></div>' +
      '<div class="upd-file">安装包 ' + esc(apk.name) + '</div></div>' +
      '<h3>本次更新</h3><div class="upd-notes">' + esc(notes) + '</div>' +
      '<div class="upd-perm" id="updPerm" hidden></div>' +
      '<div class="upd-actions"><button class="btn tonal" id="updCancel" data-act="update-cancel">取消下载</button>' +
      '<button class="btn filled" id="updGo" data-act="update-go">下载安装</button></div></div>');
    // 不自动下载：等用户点「下载安装」再触发，避免一检查更新就开始下载安装包
    // Release 说明若只是自动生成的占位文案，改用仓库 CHANGELOG 的最新一节
    var isGeneric = notes.length < 80 || notes.indexOf('自动构建产物') >= 0 || notes.indexOf('自动构建') === 0;
    if (isGeneric) {
      fetch('https://raw.githubusercontent.com/' + REPO + '/main/CHANGELOG.md')
        .then(function (r) { return r.text(); })
        .then(function (t) {
          var parts = t.split(/^## /m);
          if (parts.length > 1) {
            var sec = parts[1].trim();
            if (sec.length > 1200) sec = sec.slice(0, 1200) + '…';
            var el = document.querySelector('.upd-notes');
            if (el) el.textContent = sec;
          }
        }).catch(function () {});
    }
  }

  function setUpdateProgress(pct, text) {
    var bar = document.getElementById('updBar');
    if (bar) bar.style.width = Math.max(0, Math.min(100, pct)) + '%';
    var t = document.getElementById('updProgText');
    if (t) t.textContent = text;
  }
  function startUpdateDownload() {
    if (!updState) return;
    updState.phase = 'downloading';
    setUpdateProgress(0, '正在下载 · 0%');
    var go = document.getElementById('updGo');
    if (go) { go.textContent = '下载中'; go.disabled = true; }
    try { window.AndroidBridge.downloadUpdate(updState.url, updState.name); }
    catch (e) { setUpdateProgress(0, '下载失败：' + e.message); }
  }
  function setPermNotice(show) {
    var el = document.getElementById('updPerm');
    if (!el) return;
    el.hidden = !show;
    if (show) {
      el.innerHTML = '系统需要「安装未知应用」权限才能继续更新。' +
        '<button class="btn text" data-act="update-perm-settings">去授权</button>' +
        '<button class="btn text" data-act="update-retry-install">我已授权，继续安装</button>';
    }
  }
  window.__qhInstallPermission = function (ok) {
    var el = document.getElementById('updPerm');
    if (!el) return;
    if (ok) {
      setPermNotice(false);
      setUpdateProgress(100, '已获得安装权限，正在安装');
    }
  };
  window.__qhUpdate = function (pct, phase, msg) {
    if (!updState) return;
    pct = pct || 0;
    if (phase === 'need-permission') {
      updState.phase = 'need-permission';
      setUpdateProgress(100, '下载完成，等待安装权限');
      var gp = document.getElementById('updGo');
      if (gp) { gp.disabled = true; gp.textContent = '等待授权'; }
      setPermNotice(true);
    } else if (phase === 'done') {
      setPermNotice(false);
      setUpdateProgress(100, '下载完成，正在安装');
      var go = document.getElementById('updGo');
      if (go) { go.disabled = true; go.textContent = '正在安装'; }
    } else if (phase === 'cancelled') {
      updState.phase = 'ready';
      setUpdateProgress(0, '已取消下载');
      var go2 = document.getElementById('updGo');
      if (go2) { go2.disabled = false; go2.textContent = '重新下载'; }
    } else if (phase === 'error') {
      updState.phase = 'ready';
      setUpdateProgress(0, '下载失败' + (msg ? '：' + msg : ''));
      var go3 = document.getElementById('updGo');
      if (go3) { go3.disabled = false; go3.textContent = '重试下载'; }
    } else {
      setUpdateProgress(pct, '正在下载 · ' + pct + '%');
    }
  };

  function openCustomStyle() {
    var cs = S.customStyle;
    var layouts = [['card', '手绘卡片'], ['table', '表格'], ['minimal', '极简'], ['elegant', '高级']];
    openSheet('<h2>自定义风格</h2><p class="sub">选版式，再挑颜色，组合出自己的课表。</p>' +
      '<div class="section-title">版式</div><div class="chiprow">' +
      layouts.map(function (l) {
        return '<button class="' + (cs.layout === l[0] ? 'on' : '') + '" data-act="cs-layout" data-v="' + l[0] + '">' + l[1] + '</button>';
      }).join('') + '</div>' +
      '<div class="section-title">颜色</div><div class="form">' +
      '<div class="line"><div><span class="flabel">背景</span><input type="color" id="cs-bg" value="' + cs.bg + '"></div>' +
      '<div><span class="flabel">卡片</span><input type="color" id="cs-card" value="' + cs.card + '"></div></div>' +
      '<div class="line"><div><span class="flabel">主题色</span><input type="color" id="cs-head" value="' + cs.head + '"></div>' +
      '<div><span class="flabel">文字</span><input type="color" id="cs-text" value="' + cs.text + '"></div></div></div>' +
      '<div class="btnrow"><button class="btn filled" data-act="cs-save">应用</button><button class="btn tonal" data-act="close">取消</button></div>');
  }

  function openStylePicker() {
    var s = '<h2>课表风格</h2><p class="sub">同一张课表，换个版式换种气质。</p><div class="chiprow" style="flex-wrap:wrap;overflow:visible;margin-top:12px">';
    Object.keys(Poster.STYLES).forEach(function (k) {
      s += '<button class="' + (S.posterStyle === k ? 'on' : '') + '" data-act="pstyle" data-v="' + k + '">' + Poster.STYLES[k].name + '</button>';
    });
    s += '</div><div class="btnrow"><button class="btn text" data-act="close">完成</button></div>';
    openSheet(s);
  }

  function openSearch() {
    openSheet('<h2>搜索课程</h2><input id="s-q" placeholder="科目 / 老师 / 教室，如「物理」「赵鹏」「302」" style="margin-top:12px">' +
      '<div id="s-res" style="margin-top:12px"></div>');
    setTimeout(function () { var i = document.getElementById('s-q'); if (i) i.focus(); }, 200);
  }
  function runSearch(q) {
    var box = document.getElementById('s-res');
    if (!box) return;
    q = (q || '').trim();
    if (!q) { box.innerHTML = '<p class="hint">输入关键词开始搜索。</p>'; return; }
    var hits = [];
    Object.keys(data.lessons).forEach(function (k) {
      var l = data.lessons[k];
      var hay = [subN(l.subject), l.teacher, l.room, l.note].join(' ');
      if (hay.indexOf(q) >= 0) hits.push({ k: k, l: l });
    });
    if (!hits.length) { box.innerHTML = '<p class="hint">没有找到「' + esc(q) + '」相关的课。</p>'; return; }
    box.innerHTML = hits.slice(0, 30).map(function (h) {
      var d = +h.k.split('-')[0], pid = h.k.split('-')[1];
      var p = PERIODS.filter(function (x) { return x.id === pid; })[0];
      return '<button class="tile" data-act="open" data-key="' + h.k + '"><div class="ico" style="background:' + subC(h.l.subject) + '22;color:' + subC(h.l.subject) + '">' + subS(h.l.subject).slice(0, 1) + '</div>' +
        '<div class="txt"><b>' + esc(subN(h.l.subject)) + ' · ' + DAYN[d] + p.label + '</b><span>' + esc(h.l.teacher || '') + ' ' + esc(h.l.room || '') + '</span></div></button>';
    }).join('');
  }

  function openStats() {
    var count = {}, total = 0;
    Object.keys(data.lessons).forEach(function (k) {
      var l = data.lessons[k];
      count[l.subject] = (count[l.subject] || 0) + 1; total++;
    });
    var arr = Object.keys(count).sort(function (a, b) { return count[b] - count[a]; });
    var s = '<h2>课时统计</h2><p class="sub">本周共 ' + total + ' 节，' + arr.length + ' 个科目</p><div style="margin-top:16px">';
    arr.forEach(function (k) {
      var pct = Math.round(count[k] / total * 100);
      s += '<div style="margin-bottom:14px"><div style="display:flex;justify-content:space-between;font-size:13px"><b>' + esc(subN(k)) + '</b><span style="color:var(--md-on-surface-variant)">' + count[k] + ' 节 · ' + pct + '%</span></div>' +
        '<div class="bar"><i style="width:' + pct + '%;background:' + subC(k) + '"></i></div></div>';
    });
    s += '</div><div class="btnrow"><button class="btn text" data-act="close">关闭</button></div>';
    openSheet(s);
  }

  var pomoTimer = null, pomoLeft = 25 * 60;
  function openPomodoro() {
    pomoLeft = 25 * 60;
    openSheet('<h2>专注计时</h2><p class="sub">25 分钟专注，结束后休息 5 分钟。</p>' +
      '<div style="text-align:center;padding:24px 0"><div id="pomo" style="font-size:56px;font-weight:700;letter-spacing:-.02em">25:00</div></div>' +
      '<div class="btnrow"><button class="btn filled" data-act="pomo-toggle" id="pomoBtn">开始</button><button class="btn tonal" data-act="pomo-reset">重置</button></div>');
  }
  function pomoTick() {
    var el = document.getElementById('pomo');
    if (!el) { clearInterval(pomoTimer); pomoTimer = null; return; }
    pomoLeft = Math.max(0, pomoLeft - 1);
    el.textContent = pad(Math.floor(pomoLeft / 60)) + ':' + pad(pomoLeft % 60);
    if (pomoLeft === 0) {
      clearInterval(pomoTimer); pomoTimer = null; buzz(300);
      if (!data.focusLog) data.focusLog = [];
      data.focusLog.push({ date: ymd(new Date()), minutes: 25 });
      save();
      toast('专注结束，已记 25 分钟');
      var b = document.getElementById('pomoBtn'); if (b) b.textContent = '开始';
    }
  }

  function openTodos() {
    var todos = data.todos || [];
    var s = '<h2>作业清单</h2><p class="sub">' + todos.filter(function (t) { return !t.done; }).length + ' 项未完成</p>';
    s += '<div class="form" style="margin-top:12px"><div class="line"><input id="td-text" placeholder="例如 数学练习册 P48">' +
      '<select id="td-sub" style="flex:0 0 110px">' + Object.keys(SUBJECTS).map(function (k) {
        return '<option value="' + k + '">' + SUBJECTS[k].name + '</option>';
      }).join('') + '</select></div>' +
      '<button class="btn filled block" data-act="todo-add">添加作业</button></div><div style="margin-top:14px">';
    if (!todos.length) s += '<p class="hint">还没有作业，加一条吧。</p>';
    todos.forEach(function (t, i) {
      s += '<div class="tile" style="cursor:default"><div class="ico" style="background:' + (t.done ? 'var(--md-surface-container-high)' : 'var(--md-primary-container)') + '">' +
        '<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" style="' + (t.done ? '' : 'opacity:.25') + '"><path d="M4 12l5 5L20 6"/></svg></div>' +
        '<div class="txt"><b style="' + (t.done ? 'text-decoration:line-through;opacity:.55' : '') + '">' + esc(t.text) + '</b></div>' +
        '<button class="btn text" data-act="todo-toggle" data-v="' + i + '">' + (t.done ? '撤销' : '完成') + '</button></div>';
    });
    s += '</div><div class="btnrow"><button class="btn text" data-act="close">关闭</button></div>';
    openSheet(s);
  }

  function openExams() {
    var s = '<h2>考试倒计时</h2><p class="sub">记下重要日期，打开就能看到还有多少天。</p>';
    var sorted = (data.exams || []).slice().sort(function (a, b) { return a.date < b.date ? -1 : 1; });
    sorted.forEach(function (e, i) {
      var days = Math.ceil((new Date(e.date + 'T00:00:00') - new Date(new Date().toDateString())) / 86400000);
      s += '<div class="tile" style="cursor:default"><div class="ico"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round">' + ICONS.flag + '</svg></div>' +
        '<div class="txt"><b>' + esc(e.name) + '</b><span>' + e.date + '</span></div>' +
        '<b style="color:var(--md-primary);white-space:nowrap">' + (days >= 0 ? days + ' 天' : '已过') + '</b></div>';
    });
    s += '<div class="form" style="margin-top:12px"><div class="line"><input id="ex-name" placeholder="考试名称">' +
      '<input id="ex-date" type="date" style="max-width:150px"></div>' +
      '<button class="btn filled block" data-act="exam-add">添加日期</button></div>' +
      '<div class="btnrow"><button class="btn text" data-act="close">关闭</button></div>';
    openSheet(s);
  }

  function openCopyText() {
    var txt = buildText();
    openSheet('<h2>复制课表</h2><p class="sub">纯文本，直接发微信或备忘录。</p>' +
      '<textarea id="copyBox" style="min-height:180px;margin-top:12px">' + esc(txt) + '</textarea>' +
      '<div class="btnrow"><button class="btn filled" data-act="copy-do">复制</button><button class="btn tonal" data-act="close">关闭</button></div>');
  }
  function buildText() {
    var lines = ['【' + S.klass + '】第 ' + weekNo() + ' 周'];
    for (var c = 1; c <= 5; c++) {
      lines.push('');
      lines.push(DAYN[c] + '：');
      PERIODS.forEach(function (p, i) {
        var l = data.lessons[c + '-' + p.id];
        if (l && !weekFiltered(l)) lines.push('  ' + p.label + ' ' + p.start + ' ' + subN(l.subject) + (l.teacher ? '（' + l.teacher + '）' : ''));
      });
    }
    return lines.join('\n');
  }

  function openBackup() {
    openSheet('<h2>备份与恢复</h2><p class="sub">换手机前导出一次，在新手机上导入。</p>' +
      '<div class="btnrow"><button class="btn filled" data-act="backup-json">导出备份文件</button>' +
      '<button class="btn tonal" data-act="restore">粘贴导入</button></div>' +
      '<div class="section-title">当前数据</div>' +
      '<p class="hint">' + Object.keys(data.lessons).length + ' 节课 · ' + (data.todos || []).length + ' 条作业 · ' + (data.exams || []).length + ' 个日期</p>');
  }

  function openAbout() {
    var crash = '';
    try { if (window.AndroidBridge && window.AndroidBridge.crashLog) crash = window.AndroidBridge.crashLog() || ''; } catch (e) {}
    openSheet('<h2>关于青禾课程表</h2><p class="sub">v' + APP_VERSION + ' · 工具箱版</p>' +
      '<div class="section-title">更新</div>' +
      '<div class="tile" style="cursor:default"><div class="ico">v</div>' +
      '<div class="txt"><b>当前版本 v' + APP_VERSION + '</b><span id="upd-status">' +
      (S.lastTag ? '线上最新 ' + esc(S.lastTag) + (S.lastCheck ? ' · ' + new Date(S.lastCheck).toLocaleString('zh-CN', { hour12: false }).slice(5, 16) : '') : '还没检查过') + '</span></div></div>' +
      '<div class="btnrow"><button class="btn filled" data-act="check-update">检查更新</button>' +
      '<button class="btn tonal" data-act="open-repo">打开仓库</button></div>' +
      '<label class="switchrow"><input type="checkbox" data-act="toggle-autoupdate"' + (S.autoUpdate ? ' checked' : '') + '><span>打开 App 时自动检查更新</span></label>' +
      '<div class="section-title">功能清单</div>' +
      '<p class="hint">今日课表 · 全周网格 · 加课改课 · 单双周 · 下一节倒计时 · 课程搜索 · 课时统计 · 作业清单 · 考试倒计时 · 专注计时 · 复制课表文本 · 海报导出（PNG / PDF / xlsx / docx / HTML / CSV / 打印）· 海报编辑 · 莫奈取色 · 深色模式 · 个人资料 · 备份恢复 · 新手引导 · 离线运行 · 34 个工具</p>' +
      '<div class="section-title">更新日志</div>' +
      '<p class="hint"><b>v3.5</b> 课程表直接在海报上改科目；更新页可查版本、打开仓库。<br><b>v3.0</b> 34 个工具、海报 9 种风格、共享课表码、学期日历。<br><b>v2.0</b> Material 3 界面、莫奈取色、启动页与新手引导。</p>' +
      (crash
        ? '<div class="section-title">上次闪退记录</div>' +
          '<textarea readonly style="min-height:150px;font:11px/1.5 ui-monospace,Menlo,monospace">' + esc(crash) + '</textarea>' +
          '<p class="hint">这段记录只存在本机。把内容发给开发者即可定位闪退。</p>' +
          '<div class="btnrow"><button class="btn tonal" data-act="crash-clear">清除记录</button><button class="btn tonal" data-act="crash-copy">复制记录</button></div>'
        : '') +
      '<div class="btnrow"><button class="btn text" data-act="close">关闭</button></div>');
  }

  var GUIDE_PAGES = [
    { art: '\u{1F4C5}', t: '今日课表一眼看清', d: '按节次从上到下排好，正在上的课高亮，下一节还会告诉你还剩几分钟。左右箭头切周次。' },
    { art: '\u{1F3A8}', t: '导出成一张漂亮的海报', d: '粉色卡通课表可以存成 PNG、PDF、Word 或 Excel，打印出来贴墙上、发给同学都行。' },
    { art: '\u{1F9F0}', t: '还有 34 个小工具', d: '搜索、统计、番茄钟、作业清单、考试倒计时、备份……在「工具」里都能找到。' }
  ];

  function openGuide(start) {
    var i = start || 0;
    if (i >= GUIDE_PAGES.length) return finishGuide();
    var p = GUIDE_PAGES[i];
    var el = document.getElementById('onboard');
    if (!el) {
      el = document.createElement('div');
      el.className = 'onboard';
      el.id = 'onboard';
      document.body.appendChild(el);
    }
    document.body.classList.add('sheet-over-native');
    document.documentElement.classList.add('sheet-over-native');
    try { if (window.AndroidBridge && window.AndroidBridge.showToolOverlay) window.AndroidBridge.showToolOverlay(true); } catch (e) {}
    el.innerHTML = '<div class="art"><div class="blob">' + p.art + '</div></div>' +
      '<h2>' + p.t + '</h2><p>' + p.d + '</p>' +
      '<div class="dots">' + GUIDE_PAGES.map(function (_, k) { return '<i class="' + (k === i ? 'on' : '') + '"></i>'; }).join('') + '</div>' +
      '<div class="btnrow"><button class="btn text" data-act="guide-skip">跳过</button>' +
      '<button class="btn filled" data-act="guide-next" data-v="' + i + '">' + (i === GUIDE_PAGES.length - 1 ? '开始使用' : '下一步') + '</button></div>';
  }

  function openWeekType() {
    openSheet('<h2>单双周</h2><p class="sub">现在是第 ' + weekNo() + ' 周 · ' + (weekNo() % 2 ? '单周' : '双周') + '</p>' +
      '<p class="hint">编辑课程时把「周次」设成仅单周或仅双周，这节只会在对应的周显示，全周网格会自动隐藏。</p>' +
      '<div class="btnrow"><button class="btn text" data-act="close">知道了</button></div>');
  }

  function openTool(k) {
    var map = { search: openSearch, stats: openStats, pomodoro: openPomodoro, todos: openTodos, exams: openExams,
      weektype: openWeekType, periods: openPeriods, subcolors: openSubColors, grades: openGrades, profiles: openProfiles, teachers: openTeachers, 'quick-panel': openQuickPanel, checkin: openCheckin, weather: openWeather, remind: openRemind, report: openReport, calendar: openCalendar, wallpaper: openWallpaper, 'swap-log': openSwapLog, progress: openProgress, template: openTemplate, 'share-code': openShareCode, 'focus-stats': openFocusStats, 'dark-theme': openDarkTheme, trend: openTrend, speak: speakTimetable, 'today-left': openTodayLeft,
      copytext: openCopyText, backup: openBackup, theme: openTheme,
      'check-update': function () { checkUpdate(false); },
      dark: function () { S.dark = !S.dark; save(); applyTheme(); render(true); },
      guide: function () { openGuide(0); }, about: openAbout, profile: openProfile };
    var fn = map[k];
    if (typeof fn !== 'function') { toast('这个工具暂时不可用'); return; }
    try { fn(); } catch (err) {
      try { console.error(err); } catch (e2) {}
      toast('工具打开失败：' + (err && err.message ? err.message : err));
    }
  }
  // 供原生界面（如 NativeTools）调用：打开指定工具
  window.__qhOpenTool = function (k) { try { openTool(k); } catch (e) {} };
  // 原生壳切到底部的网页页（全周/导出/我的）
  window.__qhSetView = function (v) {
    if (VIEWS.indexOf(v) < 0) return;
    if (!sheet.hidden) { sheet.hidden = true; scrim.hidden = true; sheet.classList.remove('closing'); scrim.classList.remove('closing'); state.editing = null; }
    state.moving = null;
    var toI = VIEWS.indexOf(v), fromI = VIEWS.indexOf(state.view);
    state.navDir = toI === fromI ? '' : (toI > fromI ? 'fwd' : 'back');
    state.view = v; render();
  };
  // 原生壳切到原生页时，只同步视图名（不重绘网页 DOM，省性能）
  window.__qhSetNativeView = function (v) {
    if (VIEWS.indexOf(v) < 0) return;
    if (!sheet.hidden) { sheet.hidden = true; scrim.hidden = true; sheet.classList.remove('closing'); scrim.classList.remove('closing'); state.editing = null; }
    state.moving = null;
    state.view = v;
  };
  // 原生壳关闭弹层时立即收起（不做退场动画，避免壳已经切换后还残留）
  window.__qhCloseOverlayNow = function () {
    if (sheet.hidden) return;
    sheet.hidden = true; scrim.hidden = true;
    sheet.classList.remove('closing'); scrim.classList.remove('closing');
    document.body.classList.remove('sheet-over-native');
    document.documentElement.classList.remove('sheet-over-native');
    state.editing = null;
    var el = document.getElementById('onboard');
    if (el) el.remove();
  };
  // 原生返回键：有弹层先关，否则交给壳处理
  window.__qhHandleBack = function () {
    if (!sheet.hidden) { closeSheet(); return true; }
    if (document.getElementById('onboard')) { finishGuide(); return true; }
    if (state.moving) { state.moving = null; render(); return true; }
    return false;
  };
  window.__qhNativeWeekAction = function (a) { try {
    if (!a) return;
    if (a === 'prev') { state.weekOffset -= 1; render(); return; }
    if (a === 'next') { state.weekOffset += 1; render(); return; }
    if (a === 'quick') { openQuickPanel(); return; }
    if (a.indexOf('open:') === 0) { openDetail(a.slice(5)); return; }
    if (a.indexOf('edit:') === 0) { openEdit(a.slice(5)); return; }
  } catch (e) {} };
  window.__qhNativeTodayAction = function (a) { try {
    if (!a) return;
    if (a === 'prev') { state.weekOffset -= 1; render(); return; }
    if (a === 'next') { state.weekOffset += 1; render(); return; }
    if (a === 'search') { openSearch(); return; }
    if (a.indexOf('open:') === 0) { var k = a.slice(5); var d = +k.split('-')[0]; if (d >= 1 && d <= 5) state.day = d; openDetail(k); buzz(6); render(true); }
    else if (a.indexOf('new:') === 0) { var d2 = +a.slice(4) || state.day; state.day = d2; openEdit(d2 + '-p1'); buzz(6); }
  } catch (e) {} };

  /* ---------------- 事件 ---------------- */
  document.addEventListener('click', function (e) {
    if (suppressNavClick) { suppressNavClick = false; return; }
    var nav = e.target.closest('[data-go]');
    if (nav) {
      var to = nav.getAttribute('data-go');
      var fromI = VIEWS.indexOf(state.view), toI = VIEWS.indexOf(to);
      state.navDir = toI === fromI ? '' : (toI > fromI ? 'fwd' : 'back');
      state.view = to; buzz(6); render(); return;
    }

    var t = e.target.closest('[data-act]');
    if (!t) return;
    var a = t.getAttribute('data-act'), key = t.getAttribute('data-key'), v = t.getAttribute('data-v');
    buzz(6);

    switch (a) {
      case 'pick': state.day = +t.getAttribute('data-day'); render(); break;
      case 'wprev': state.weekOffset -= 1; render(); break;
      case 'wnext': state.weekOffset += 1; render(); break;
      case 'open':
        if (state.moving) { doMove(state.moving, key); state.moving = null; render(); toast('已搬好'); break; }
        openDetail(key); break;
      case 'edit':
        if (state.moving) { doMove(state.moving, key); state.moving = null; render(); toast('已搬好'); break; }
        openEdit(key); break;
      case 'new': openEdit(state.day + '-p1'); break;
      case 'close': closeSheet(); break;
      case 'move-start': state.moving = key; closeSheet(); render(); toast('点一个格子放下'); break;
      case 'move-cancel': state.moving = null; render(); break;
      case 'pick-teacher': {
        var tin = document.getElementById('e-teacher');
        if (tin) tin.value = v;
        Array.prototype.forEach.call(document.querySelectorAll('#e-teacher-chips button'), function (b2) {
          b2.classList.toggle('on', b2.getAttribute('data-v') === v);
        });
        break;
      }
      case 'bind-add': {
        var sb = document.getElementById('tm-sub').value;
        var tb = document.getElementById('tm-teacher').value.trim();
        if (!tb) { toast('填一下老师名字'); break; }
        data.teacherMap[sb] = tb; save(); openTeachers(); toast('已绑定');
        break;
      }
      case 'unbind':
        delete data.teacherMap[v]; save(); openTeachers();
        break;
      case 'quote-refresh':
        loadQuote(true);
        break;
      case 'check-update': checkUpdate(false); break;
      case 'native-today':
        if (window.AndroidBridge && window.AndroidBridge.openNativeToday) window.AndroidBridge.openNativeToday();
        break;
      case 'native-tools':
        if (window.AndroidBridge && window.AndroidBridge.openNativeTools) window.AndroidBridge.openNativeTools();
        break;
      case 'open-repo':
        if (window.AndroidBridge && window.AndroidBridge.openUrl) window.AndroidBridge.openUrl('https://github.com/' + REPO);
        else window.open('https://github.com/' + REPO, '_blank');
        break;
      case 'update-go':
        if (updState) {
          if (window.AndroidBridge && window.AndroidBridge.downloadUpdate) startUpdateDownload();
          else if (window.AndroidBridge && window.AndroidBridge.openUrl) window.AndroidBridge.openUrl(updState.url);
          else window.open(updState.url, '_blank');
        }
        break;
      case 'update-perm-settings':
        if (window.AndroidBridge && window.AndroidBridge.requestInstallPermission) window.AndroidBridge.requestInstallPermission();
        else toast('当前环境不支持');
        break;
      case 'update-retry-install':
        if (window.AndroidBridge && window.AndroidBridge.retryInstall) {
          var can = window.AndroidBridge.canInstall ? window.AndroidBridge.canInstall() : true;
          if (!can) { toast('还没授权，请先去授权'); }
          else window.AndroidBridge.retryInstall();
        } else toast('当前环境不支持');
        break;
      case 'update-cancel':
        if (window.AndroidBridge && window.AndroidBridge.cancelUpdate) window.AndroidBridge.cancelUpdate();
        if (updState) { updState.phase = 'ready'; setUpdateProgress(0, '已取消下载'); }
        break;
      case 'crash-copy': {
        var cbox = document.querySelector('.sheet textarea[readonly]');
        var cok = false;
        if (cbox) {
          cbox.select(); cbox.setSelectionRange(0, 99999);
          try { cok = document.execCommand('copy'); } catch (e) {}
          if (!cok && navigator.clipboard) { navigator.clipboard.writeText(cbox.value); cok = true; }
        }
        toast(cok ? '已复制闪退记录' : '请长按文本框手动复制');
        break;
      }
      case 'crash-clear':
        try { if (window.AndroidBridge && window.AndroidBridge.clearCrashLog) window.AndroidBridge.clearCrashLog(); } catch (e) {}
        toast('已清除'); openAbout();
        break;
      case 'toggle-autoupdate':
        S.autoUpdate = !S.autoUpdate; save(); openAbout(); toast(S.autoUpdate ? '已开启自动检查' : '已关闭自动检查');
        break;
      case 'weather': openWeather(); break;
      case 'weather-fetch':
        loadWeather();
        break;
      case 'remind': openRemind(); break;
      case 'remind-save':
        S.remindOn = document.getElementById('rm-on').checked;
        S.remindMin = Math.max(1, Math.min(30, +document.getElementById('rm-min').value || 5));
        save(); pushReminders(); closeSheet();
        break;
      case 'remind-test':
        if (window.AndroidBridge && window.AndroidBridge.scheduleReminders) {
          window.AndroidBridge.scheduleReminders(JSON.stringify({ min: 0, test: true, items: [] }));
          toast('已发送测试通知');
        } else toast('这个环境不支持系统通知');
        break;
      case 'report': openReport(); break;
      case 'report-png': {
        var rcv = document.getElementById('repCv');
        if (rcv) saveFile('成绩单-' + ymd(new Date()) + '.png', 'image/png', Poster.dataUrlToBytes(rcv.toDataURL('image/png')));
        break;
      }
      case 'report-pdf': {
        var rcv2 = document.getElementById('repCv');
        if (rcv2) {
          var jpg = Poster.dataUrlToBytes(rcv2.toDataURL('image/jpeg', 0.92));
          saveFile('成绩单-' + ymd(new Date()) + '.pdf', 'application/pdf', Poster.jpegToPdf(jpg, 842, 595));
        }
        break;
      }
      case 'calendar': openCalendar(); break;
      case 'cal-prev':
        state.calMonth--; if (state.calMonth < 1) { state.calMonth = 12; state.calYear--; }
        renderCalendar(); break;
      case 'cal-next':
        state.calMonth++; if (state.calMonth > 12) { state.calMonth = 1; state.calYear++; }
        renderCalendar(); break;
      case 'cal-today': {
        var dt = new Date(); state.calYear = dt.getFullYear(); state.calMonth = dt.getMonth() + 1;
        renderCalendar(); break;
      }
      case 'wallpaper': openWallpaper(); break;
      case 'wallpaper-save': {
        var wcv = document.getElementById('wpCv');
        if (wcv) saveFile('课程表壁纸.png', 'image/png', Poster.dataUrlToBytes(wcv.toDataURL('image/png')));
        break;
      }
      case 'swap-undo': {
        var rec = (data.swapLog || [])[+v];
        if (rec) { doMove(rec.to, rec.from); data.swapLog.splice(+v, 1); save(); openSwapLog(); render(true); toast('已撤销'); }
        break;
      }
      case 'tpl-copy': {
        var nm = (document.getElementById('tpl-name').value || '').trim() || ('模板 ' + (data.profiles.length + 1));
        data.profiles.push({ name: nm, lessons: JSON.parse(JSON.stringify(data.lessons)) });
        save(); openTemplate(); toast('已保存模板');
        break;
      }
      case 'code-copy': {
        var cb = document.getElementById('codeBox');
        cb.select(); cb.setSelectionRange(0, 999999);
        var okc = false;
        try { okc = document.execCommand('copy'); } catch (e) {}
        if (!okc && navigator.clipboard) { navigator.clipboard.writeText(cb.value); okc = true; }
        toast(okc ? '课表码已复制' : '请长按文本框复制');
        break;
      }
      case 'code-import': {
        var raw2 = prompt('粘贴同学发来的课表码：');
        if (!raw2) break;
        try {
          var obj = JSON.parse(decodeURIComponent(escape(atob(raw2.trim()))));
          if (!obj.l) throw new Error('格式不对');
          var nl = {};
          Object.keys(obj.l).forEach(function (k) {
            var a = obj.l[k];
            nl[k] = { subject: a[0], teacher: a[1], room: a[2], note: a[3], week: '' };
          });
          data.lessons = nl;
          data.profiles[data.activeProfile || 0].lessons = nl;
          save(); closeSheet(); render(); toast('已导入 ' + Object.keys(nl).length + ' 节课');
        } catch (e) { toast('导入失败：' + e.message); }
        break;
      }
      case 'set-darkseed':
        S.darkSeed = v; save(); applyTheme(); openDarkTheme(); render(true);
        break;
      case 'checkin-do':
        if (!data.checkins) data.checkins = [];
        if (data.checkins.indexOf(ymd(new Date())) < 0) { data.checkins.push(ymd(new Date())); save(); }
        openCheckin(); toast('打卡成功');
        break;
      case 'quick-panel': openQuickPanel(); break;
      case 'q-day': state.quickDay = +v; openQuickPanel(); break;
      case 'set-view-mode':
        S.viewMode = v; save();
        if (document.querySelector('.qpanel')) { openQuickPanel(); state.quickDirty = true; }
        else render();
        break;
      case 'q-add-period': {
        var n = S.periods.length;
        S.periods.push({ id: 'p' + Date.now(), label: String(n), full: '第 ' + n + ' 节', start: '19:00', end: '19:45' });
        PERIODS = S.periods; save(); openQuickPanel(); state.quickDirty = true;
        toast('已添加一行');
        break;
      }
      case 'q-del-period': {
        var qi = +v;
        if (S.periods.length <= 1) { toast('至少保留一行'); break; }
        var qpid = S.periods[qi].id;
        Object.keys(data.lessons).forEach(function (kk) { if (kk.split('-')[1] === qpid) delete data.lessons[kk]; });
        S.periods.splice(qi, 1);
        PERIODS = S.periods; save(); openQuickPanel(); state.quickDirty = true;
        toast('已删除一行');
        break;
      }
      case 'q-clear-cell':
        delete data.lessons[key]; save(); openQuickPanel(); state.quickDirty = true;
        break;
      case 'per-add':
        S.periods.push({ id: 'p' + Date.now(), label: String(S.periods.length), full: '第 ' + S.periods.length + ' 节', start: '19:00', end: '19:45' });
        save(); openPeriods(); break;
      case 'per-del': {
        var i = +v;
        if (S.periods.length <= 1) { toast('至少保留一节'); break; }
        var pid = S.periods[i].id;
        Object.keys(data.lessons).forEach(function (kk) { if (kk.split('-')[1] === pid) delete data.lessons[kk]; });
        S.periods.splice(i, 1);
        save(); openPeriods(); break;
      }
      case 'per-save': {
        var inputs = document.querySelectorAll('[data-per]');
        Array.prototype.forEach.call(inputs, function (inp) {
          var idx = +inp.getAttribute('data-i'), f = inp.getAttribute('data-per');
          if (S.periods[idx]) S.periods[idx][f] = inp.value;
        });
        S.periods.forEach(function (p) { p.full = /^[0-9]+$/.test(p.label) ? '第 ' + p.label + ' 节' : p.label; });
        PERIODS = S.periods;
        save(); closeSheet(); render(); toast('节次已更新');
        break;
      }
      case 'sub-save': {
        var sc = {};
        Array.prototype.forEach.call(document.querySelectorAll('[data-sub]'), function (inp) {
          sc[inp.getAttribute('data-sub')] = inp.value;
        });
        S.subColors = sc; save(); closeSheet(); render(); toast('颜色已更新');
        break;
      }
      case 'sub-reset': S.subColors = {}; save(); openSubColors(); render(true); break;
      case 'grade-add': {
        var gs = document.getElementById('gr-score').value;
        if (!gs) { toast('填一下分数'); break; }
        data.grades.push({
          subject: document.getElementById('gr-sub').value,
          name: document.getElementById('gr-name').value.trim() || '测验',
          score: +gs,
          full: +document.getElementById('gr-full').value || 100,
          date: document.getElementById('gr-date').value || addDays(0)
        });
        save(); openGrades(); render(true); break;
      }
      case 'profile-switch': {
        var pi = +v;
        data.activeProfile = pi;
        data.lessons = data.profiles[pi].lessons;
        S.klass = data.profiles[pi].name;
        save(); closeSheet(); render(); toast('已切到 ' + data.profiles[pi].name);
        break;
      }
      case 'profile-add': {
        var nm = document.getElementById('pf-name').value.trim();
        if (!nm) { toast('起个名字'); break; }
        data.profiles.push({ name: nm, lessons: {} });
        data.activeProfile = data.profiles.length - 1;
        data.lessons = data.profiles[data.activeProfile].lessons;
        S.klass = nm;
        save(); closeSheet(); render(); toast('已新建 ' + nm);
        break;
      }
      case 'del':
        if (confirm('清空这节课？')) { delete data.lessons[key]; save(); closeSheet(); render(); }
        break;
      case 'save': {
        var nk = document.getElementById('e-day').value + '-' + document.getElementById('e-period').value;
        data.lessons[nk] = {
          subject: document.getElementById('e-subject').value,
          teacher: document.getElementById('e-teacher').value.trim(),
          room: document.getElementById('e-room').value.trim(),
          note: document.getElementById('e-note').value.trim(),
          week: document.getElementById('e-week').value
        };
        if (nk !== key) delete data.lessons[key];
        var bindEl = document.getElementById('e-bind');
        var curT = data.lessons[nk].teacher;
        if (bindEl && bindEl.checked && curT) data.teacherMap[data.lessons[nk].subject] = curT;
        save(); closeSheet(); render(); toast('已保存');
        break;
      }
      case 'search': openSearch(); break;
      case 'theme': openTheme(); break;
      case 'dark': S.dark = !S.dark; save(); applyTheme(); render(true); toast(S.dark ? '深色模式' : '浅色模式'); break;
      case 'profile': openProfile(); break;
      case 'save-profile':
        S.nickname = document.getElementById('p-nick').value.trim() || '同学';
        S.avatar = document.getElementById('p-ava').value.trim() || S.nickname.slice(0, 1);
        S.school = document.getElementById('p-school').value.trim();
        S.klass = document.getElementById('p-klass').value.trim();
        S.weekNo = Math.max(1, Math.min(40, +document.getElementById('p-week').value || 1));
        S.baseMonday = document.getElementById('p-base').value || S.baseMonday;
        save(); closeSheet(); render(); toast('已更新');
        break;
      case 'setseed': S.seed = v; save(); applyTheme(); openTheme(); render(true); break;
      case 'setdark': S.dark = v === '1'; save(); applyTheme(); openTheme(); render(true); break;

      case 'ptheme': S.posterTheme = v; save(); render(); break;
      case 'pstyle': S.posterStyle = v; save(); render(); break;
      case 'poster-set-sub':
        setPosterCell(+t.getAttribute('data-c'), +t.getAttribute('data-r'), v);
        openPosterEdit(); toast('已改成 ' + subN(v)); break;
      case 'poster-clear-sub':
        setPosterCell(+t.getAttribute('data-c'), +t.getAttribute('data-r'), null);
        openPosterEdit(); toast('已清空'); break;
      case 'poster-edit-back': openPosterEdit(); break;
      case 'custom-edit': openCustomStyle(); break;
      case 'cs-layout': S.customStyle.layout = v; save(); openCustomStyle(); break;
      case 'cs-save':
        S.customStyle = {
          layout: S.customStyle.layout,
          bg: document.getElementById('cs-bg').value,
          card: document.getElementById('cs-card').value,
          head: document.getElementById('cs-head').value,
          text: document.getElementById('cs-text').value
        };
        S.posterStyle = 'custom';
        save(); closeSheet(); render(); toast('自定义风格已应用');
        break;
      case 'style-pick': openStylePicker(); break;
      case 'ptheme-edit': S.posterTheme = v; save(); openPosterEdit(); break;
      case 'poster-edit': openPosterEdit(); break;
      case 'toggle-decor': S.posterDecor = !S.posterDecor; save(); openPosterEdit(); break;
      case 'save-poster':
        S.posterTitle = document.getElementById('q-title').value.trim() || '课 程 表';
        save(); closeSheet(); render(); toast('海报已更新');
        break;

      case 'exp-png': {
        var cv = makeCanvas();
        saveFile('课程表-' + weekNo() + '周.png', 'image/png', Poster.dataUrlToBytes(cv.toDataURL('image/png')));
        break;
      }
      case 'exp-pdf': {
        var c2 = makeCanvas();
        var jpg = Poster.dataUrlToBytes(c2.toDataURL('image/jpeg', 0.92));
        saveFile('课程表-' + weekNo() + '周.pdf', 'application/pdf', Poster.jpegToPdf(jpg, 842, 595));
        break;
      }
      case 'exp-share': {
        var sc = makeShareCard();
        saveFile('课程表分享卡.png', 'image/png', Poster.dataUrlToBytes(sc.toDataURL('image/png')));
        break;
      }
      case 'exp-xlsx':
        saveFile('课程表-' + weekNo() + '周.xlsx',
          'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet', Poster.buildXlsx(posterCfg()));
        break;
      case 'exp-docx':
        saveFile('课程表-' + weekNo() + '周.docx',
          'application/vnd.openxmlformats-officedocument.wordprocessingml.document', Poster.buildDocx(posterCfg()));
        break;
      case 'exp-doc':
        saveText('课程表-' + weekNo() + '周.doc', 'application/msword', Poster.buildDoc(posterCfg(), Poster.THEMES[S.posterTheme]));
        break;
      case 'exp-csv':
        saveText('课程表-' + weekNo() + '周.csv', 'text/csv', Poster.buildCsv(posterCfg()));
        break;
      case 'exp-html':
        saveText('课程表-' + weekNo() + '周.html', 'text/html', Poster.buildHtml(posterCfg(), Poster.THEMES[S.posterTheme]));
        break;
      case 'exp-print':
        if (window.print && !window.AndroidBridge) { window.print(); }
        else toast('手机上请用 PNG / PDF 导出后打印');
        break;

      case 'backup':
      case 'backup-json':
        saveText('课程表备份.json', 'application/json', JSON.stringify(data, null, 2));
        break;
      case 'restore':
        openSheet('<h2>导入备份</h2><p class="sub">把导出的 JSON 整段粘贴进来。</p>' +
          '<textarea id="impBox" style="min-height:160px;margin-top:12px" placeholder="粘贴 JSON"></textarea>' +
          '<div class="btnrow"><button class="btn filled" data-act="restore-do">导入</button><button class="btn tonal" data-act="close">取消</button></div>');
        break;
      case 'restore-do':
        try {
          var d = JSON.parse(document.getElementById('impBox').value);
          if (!d.lessons || !d.settings) throw new Error('格式不对');
          data = d; S = data.settings; save(); applyTheme(); closeSheet(); render(); toast('已导入');
        } catch (err) { toast('导入失败：' + err.message); }
        break;

      case 'copytext': openCopyText(); break;
      case 'copy-do': {
        var box = document.getElementById('copyBox');
        box.select(); box.setSelectionRange(0, 99999);
        var ok = false;
        try { ok = document.execCommand('copy'); } catch (e) {}
        if (!ok && navigator.clipboard) { navigator.clipboard.writeText(box.value); ok = true; }
        toast(ok ? '已复制' : '请长按文本框手动复制');
        break;
      }

      case 'stats': openStats(); break;
      case 'pomodoro': openPomodoro(); break;
      case 'pomo-toggle': {
        var btn = document.getElementById('pomoBtn');
        if (pomoTimer) { clearInterval(pomoTimer); pomoTimer = null; btn.textContent = '继续'; }
        else { pomoTimer = setInterval(pomoTick, 1000); btn.textContent = '暂停'; }
        break;
      }
      case 'pomo-reset': clearInterval(pomoTimer); pomoTimer = null; pomoLeft = 25 * 60;
        var e1 = document.getElementById('pomo'); if (e1) e1.textContent = '25:00';
        var b1 = document.getElementById('pomoBtn'); if (b1) b1.textContent = '开始';
        break;

      case 'todos': openTodos(); break;
      case 'todo-add': {
        var tx = document.getElementById('td-text').value.trim();
        var tsub = document.getElementById('td-sub');
        if (tx) {
          data.todos.push({ text: tx, done: false, subject: tsub ? tsub.value : '' });
          save(); openTodos();
        }
        break;
      }
      case 'set-progress': {
        var pk = key;
        var cur = (data.lessons[pk] || {}).progress || '';
        var v2 = prompt('这节课讲到哪了？（例如 第 3 章 P48）', cur);
        if (v2 !== null && data.lessons[pk]) {
          data.lessons[pk].progress = v2.trim();
          save(); openDetail(pk); render(true);
        }
        break;
      }
      case 'todo-toggle': {
        var i0 = +v; data.todos[i0].done = !data.todos[i0].done; save(); openTodos(); break;
      }

      case 'exams': openExams(); break;
      case 'exam-add': {
        var n = document.getElementById('ex-name').value.trim();
        var dt = document.getElementById('ex-date').value;
        if (n && dt) { data.exams.push({ name: n, date: dt }); save(); openExams(); }
        else toast('填一下名称和日期');
        break;
      }
      case 'weektype': openWeekType(); break;

      case 'guide': openGuide(0); break;
      case 'guide-next': openGuide(+v + 1); break;
      case 'guide-skip': finishGuide(); break;
      case 'about': openAbout(); break;

      case 'tool': openTool(v); break;
    }
  });

  function finishGuide() {
    S.guided = true; save();
    var el = document.getElementById('onboard');
    if (el) { el.style.opacity = '0'; el.style.transition = 'opacity .3s'; setTimeout(function () { el.remove(); }, 320); }
    document.body.classList.remove('sheet-over-native');
    document.documentElement.classList.remove('sheet-over-native');
    setTimeout(function () {
      try { if (window.AndroidBridge && window.AndroidBridge.hideToolOverlay) window.AndroidBridge.hideToolOverlay(); } catch (e) {}
    }, 220);
    render();
  }

  document.addEventListener('change', function (e) {
    var qel = e.target;
    if (qel.matches && qel.matches('[data-qsub]')) {
      var qk = qel.getAttribute('data-qsub');
      if (!qel.value) delete data.lessons[qk];
      else {
        var cur = data.lessons[qk] || { subject: qel.value, teacher: '', room: '', note: '', week: '' };
        cur.subject = qel.value; data.lessons[qk] = cur;
      }
      save(); state.quickDirty = true; toast('已更新'); return;
    }
    if (qel.matches && qel.matches('[data-qper]')) {
      var qi2 = +qel.getAttribute('data-i'), qf = qel.getAttribute('data-qper');
      if (S.periods[qi2]) {
        S.periods[qi2][qf] = qel.value;
        if (qf === 'label') S.periods[qi2].full = /^[0-9]+$/.test(qel.value) ? '第 ' + qel.value + ' 节' : qel.value;
        PERIODS = S.periods; save(); state.quickDirty = true;
      }
      return;
    }
    if (e.target.id !== 'e-subject') return;
    var sub = e.target.value;
    var tin = document.getElementById('e-teacher');
    if (tin && data.teacherMap && data.teacherMap[sub] && !tin.value.trim()) {
      tin.value = data.teacherMap[sub];
      toast('已填入 ' + data.teacherMap[sub]);
    }
    var bt = document.getElementById('e-bind-text');
    if (bt) bt.textContent = '把「' + subN(sub) + '」和这位老师记住';
    var chips = document.getElementById('e-teacher-chips');
    if (chips) chips.innerHTML = teacherChips(tin ? tin.value : '');
  });

  document.addEventListener('input', function (e) {
    if (e.target.id === 's-q') runSearch(e.target.value);
  });

  /* ---------------- 启动 ---------------- */
  function boot() {
    try { bootInner(); }
    catch (err) {
      if (window.__qhShowError) window.__qhShowError('boot: ' + (err && err.message) + '\n' + String((err && err.stack) || '').split('\n').slice(0, 4).join('\n'));
      else throw err;
    }
  }

  function bootInner() {
    if (window.AndroidBridge && window.AndroidBridge.platform) {
      try { if (window.AndroidBridge.platform() === 'android') document.body.classList.add('native-shell'); } catch (e) {}
    }
    applyTheme();
    var w = new Date().getDay(), off = todayOffset();
    if (w === 0) { state.weekOffset = off + 1; state.day = 1; }
    else if (w === 6) { state.weekOffset = off; state.day = 1; }
    else { state.weekOffset = off; state.day = w; }

    if (!document.getElementById('view')) {
      var appEl = document.getElementById('app');
      if (appEl) appEl.insertAdjacentHTML('afterbegin', '<div id="view" class="view"></div><div id="fabHost"></div>');
    }
    render();
    window.__qhBooted = true;
    initNavDrag();

    var splash = document.getElementById('splash');
    var inShell = document.body.classList.contains('native-shell');
    if (inShell && splash) { splash.remove(); splash = null; }
    if (splash) {
      setTimeout(function () {
        splash.classList.add('hide');
        setTimeout(function () {
          splash.remove();
          if (!S.guided) openGuide(0);
        }, 520);
      }, 1050);
    } else if (!S.guided) {
      setTimeout(function () { if (!S.guided && document.getElementById('view')) openGuide(0); }, 100);
    }

    loadQuote(false);
    setInterval(function () { loadQuote(true); }, 3600 * 1000);
    setTimeout(function () { checkUpdate(true); }, 2500);
    if ('serviceWorker' in navigator && location.hostname !== 'appassets.androidplatform.net') {
      navigator.serviceWorker.register('./sw.js').catch(function () {});
    }
  }

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', boot);
  else boot();

  // 兜底自愈：如果页面被外部（错误覆盖层/异常）清空，重新渲染一次
  setInterval(function () {
    var v = document.getElementById('view');
    if (v && v.childElementCount === 0) { try { render(true); } catch (e) {} }
  }, 4000);
})();
