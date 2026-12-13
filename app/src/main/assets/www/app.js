(function () {
  'use strict';

  var LS = 'qh-timetable-v3';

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
  if (!S.subColors) S.subColors = {};
  if (!data.teacherMap) data.teacherMap = {};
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
    Monet.apply(S.seed, S.dark);
    document.documentElement.setAttribute('data-dark', S.dark ? '1' : '0');
    var meta = document.querySelector('meta[name=theme-color]');
    if (meta) meta.setAttribute('content', S.dark ? '#101418' : '#f8f9fd');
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
  }
  function closeSheet() {
    if (sheet.hidden) return;
    sheet.classList.add('closing');
    scrim.classList.add('closing');
    setTimeout(function () {
      sheet.hidden = true; scrim.hidden = true;
      sheet.classList.remove('closing');
      scrim.classList.remove('closing');
      state.editing = null;
    }, 200);
  }
  var snackTimer;
  function toast(msg) {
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
          '<div class="meta">' + esc(l.teacher || '—') + (l.note ? ' · ' + esc(l.note) : '') + '</div></div>' +
          (l.room ? '<span class="room">' + esc(l.room) + '</span>' : '') + '</button>';
      }
      s += '</div>';
      if (BREAKS[p.id]) s += '<div class="break"><i></i><span>' + BREAKS[p.id] + '</span><i></i></div>';
    });
    s += '</div>';
    return s;
  }

  function vWeek() {
    var today = todayOffset() === state.weekOffset ? todayDay() : -1;
    var nowIdx = periodNow();
    var s = '<header class="appbar"><div class="title"><p class="eyebrow">全周视图</p>' +
      '<h1>第 ' + weekNo() + ' 周<small>' + md(dayDate(1)) + ' – ' + md(dayDate(5)) + ' · ' +
      (state.weekOffset % 2 === 0 ? '单周' : '双周') + '</small></h1></div>' +
      '<button class="iconbtn" data-act="wprev"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M15 5l-7 7 7 7"/></svg></button>' +
      '<button class="iconbtn" data-act="wnext"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 5l7 7-7 7"/></svg></button>' +
      '</header><div class="grid"><div class="hd"></div>';
    for (var d = 1; d <= 5; d++) s += '<div class="hd' + (d === today ? ' on' : '') + '"><b>' + DAYN[d].slice(1) + '</b>' + dayDate(d).getDate() + '</div>';
    PERIODS.forEach(function (p, i) {
      s += '<div class="slotno"><b>' + p.label + '</b></div>';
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
      theme: st.palette || 'sakura', decor: st.decor !== false, week: weekNo(), grid: buildGrid()
    };
  }

  function vExport() {
    var s = '<header class="appbar"><div class="title"><p class="eyebrow">导出与分享</p><h1>课表海报<small>9 种风格 · 9 种格式</small></h1></div>' +
      '<button class="iconbtn" data-act="poster-edit"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M4 20h16"/><path d="M14.5 4.5l5 5L9 20H4v-5L14.5 4.5z"/></svg></button></header>';
    s += '<div class="preview-wrap"><canvas id="posterCv"></canvas></div>';
    s += '<div class="chiprow" style="margin-top:12px">';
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
    { k: 'today-left', t: '还要上几节', d: '距离放学还有多久', i: 'timer' }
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
    var s = '<header class="appbar"><div class="title"><p class="eyebrow">工具箱</p><h1>21 个工具<small>全在本机跑，不联网</small></h1></div></header>';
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
    s += '<div class="stat"><div><b>' + cnt + '</b><span>本周课程</span></div><div><b>' + data.todos.filter(function (t) { return !t.done; }).length + '</b><span>待办作业</span></div><div><b>' + data.exams.length + '</b><span>重要日期</span></div></div>';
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
      { act: 'about', t: '关于与更新日志', d: 'v2.0 · 工具箱版' }
    ];
    s += '<div class="section-title">设置</div>';
    rows.forEach(function (r) {
      s += '<button class="tile" data-act="tool" data-v="' + r.act + '"><div class="ico"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">' + (ICONS[r.act] || ICONS.info) + '</svg></div>' +
        '<div class="txt"><b>' + r.t + '</b><span>' + r.d + '</span></div>' +
        '<svg class="arrow" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round"><path d="M9 5l7 7-7 7"/></svg></button>';
    });
    return s;
  }

  /* ---------------- 渲染 ---------------- */
  var lastView = null;
  function render(keepScroll) {
    var html = state.view === 'today' ? vToday() : state.view === 'week' ? vWeek() :
      state.view === 'export' ? vExport() : state.view === 'tools' ? vTools() : vMe();
    var view = document.getElementById('view');
    view.innerHTML = '<div class="page ' + (state.navDir || '') + '">' + html + '</div>';
    state.navDir = '';

    Array.prototype.forEach.call(document.querySelectorAll('.nav'), function (n) {
      n.classList.toggle('on', n.getAttribute('data-go') === state.view);
    });
    updateNavIndicator();

    var fab = document.getElementById('fabHost');
    if (state.view === 'today' || state.view === 'week') {
      fab.innerHTML = '<button class="fab" data-act="new"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round"><path d="M12 5v14M5 12h14"/></svg>加课</button>';
    } else fab.innerHTML = '';

    if (window.AndroidBridge && window.AndroidBridge.updateWidget) {
      try { window.AndroidBridge.updateWidget(widgetPayload()); } catch (e) {}
    }
    if (state.view === 'export') requestAnimationFrame(drawPreview);
    if (!keepScroll && lastView !== state.view) window.scrollTo(0, 0);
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
  }

  function drawPreview() {
    var cv = document.getElementById('posterCv');
    if (!cv) return;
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
    return drawCanvas(document.createElement('canvas'));
  }

  /* ---------------- 弹层内容 ---------------- */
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
      '<div><dt>周次</dt><dd>' + (l.week === 'odd' ? '仅单周' : l.week === 'even' ? '仅双周' : '每周') + '</dd></div></dl>' +
      '<div class="btnrow"><button class="btn filled" data-act="edit" data-key="' + key + '">编辑这节课</button></div>' +
      '<div class="btnrow"><button class="btn tonal" data-act="move-start" data-key="' + key + '">搬到别的格子</button></div>' +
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

  function openPosterEdit() {
    openSheet('<h2>海报编辑</h2><p class="sub">改完点保存，导出页会立刻更新。</p>' +
      '<div class="preview-wrap"><canvas id="editCv"></canvas></div>' +
      '<div class="form" style="margin-top:14px">' +
      '<div><span class="flabel">标题</span><input id="q-title" value="' + esc(S.posterTitle) + '"></div>' +
      '<div><span class="flabel">底部说明</span><input id="q-edit-foot" value="' + esc(S.school + ' · ' + S.klass) + '"></div>' +
      '<div><span class="flabel">画风</span><div class="chiprow">' +
      Object.keys(Poster.THEMES).map(function (k) {
        return '<button class="' + (S.posterTheme === k ? 'on' : '') + '" data-act="ptheme-edit" data-v="' + k + '">' + Poster.THEMES[k].name + '</button>';
      }).join('') + '</div></div>' +
      '<div class="line"><button class="btn tonal" data-act="toggle-decor">装饰：' + (S.posterDecor ? '开' : '关') + '</button></div>' +
      '</div><div class="btnrow"><button class="btn filled" data-act="save-poster">保存</button><button class="btn tonal" data-act="close">取消</button></div>');
    requestAnimationFrame(function () {
      var cv = document.getElementById('editCv');
      if (cv) Poster.draw(cv, posterCfg());
    });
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
    save();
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
    try { return JSON.stringify({ title: head, body: body }); } catch (e) { return ''; }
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
    if (pomoLeft === 0) { clearInterval(pomoTimer); pomoTimer = null; buzz(300); toast('专注结束，休息一下'); var b = document.getElementById('pomoBtn'); if (b) b.textContent = '开始'; }
  }

  function openTodos() {
    var s = '<h2>作业清单</h2><p class="sub">' + data.todos.filter(function (t) { return !t.done; }).length + ' 项未完成</p>';
    s += '<div class="form" style="margin-top:12px"><div class="line"><input id="td-text" placeholder="例如 数学练习册 P48"></div>' +
      '<button class="btn filled block" data-act="todo-add">添加作业</button></div><div style="margin-top:14px">';
    if (!data.todos.length) s += '<p class="hint">还没有作业，加一条吧。</p>';
    data.todos.forEach(function (t, i) {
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
    var sorted = data.exams.slice().sort(function (a, b) { return a.date < b.date ? -1 : 1; });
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
      '<p class="hint">' + Object.keys(data.lessons).length + ' 节课 · ' + data.todos.length + ' 条作业 · ' + data.exams.length + ' 个日期</p>');
  }

  function openAbout() {
    openSheet('<h2>关于青禾课程表</h2><p class="sub">v2.0 工具箱版</p>' +
      '<div class="section-title">功能清单</div>' +
      '<p class="hint">今日课表 · 全周网格 · 加课改课 · 单双周 · 下一节倒计时 · 课程搜索 · 课时统计 · 作业清单 · 考试倒计时 · 专注计时 · 复制课表文本 · 珍珠海报导出（PNG / PDF / Word / Excel / HTML / 打印）· 海报编辑 · 莫奈取色 · 深色模式 · 个人资料 · 备份恢复 · 新手引导 · 离线运行</p>' +
      '<div class="section-title">更新日志</div>' +
      '<p class="hint"><b>v2.0</b> 全新 Material 3 界面、莫奈取色、启动页与新手引导、海报导出与编辑、12 个工具。<br><b>v1.0</b> 首个版本：课表浏览与编辑。</p>' +
      '<div class="btnrow"><button class="btn text" data-act="close">关闭</button></div>');
  }

  var GUIDE_PAGES = [
    { art: '\u{1F4C5}', t: '今日课表一眼看清', d: '按节次从上到下排好，正在上的课高亮，下一节还会告诉你还剩几分钟。左右箭头切周次。' },
    { art: '\u{1F3A8}', t: '导出成一张漂亮的海报', d: '粉色卡通课表可以存成 PNG、PDF、Word 或 Excel，打印出来贴墙上、发给同学都行。' },
    { art: '\u{1F9F0}', t: '还有 12 个小工具', d: '搜索、统计、番茄钟、作业清单、考试倒计时、备份……在「工具」里都能找到。' }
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

  /* ---------------- 事件 ---------------- */
  document.addEventListener('pointerdown', function (e) {
    var t = e.target.closest('.btn,.iconbtn,.lcard,.tile,.tool,.day,.nav,.cell,.chiprow button');
    if (!t || t.dataset.noripple) return;
    var r = t.getBoundingClientRect();
    var sp = document.createElement('span');
    sp.className = 'ripple';
    var d = Math.max(r.width, r.height) * 2;
    sp.style.width = sp.style.height = d + 'px';
    sp.style.left = (e.clientX - r.left - d / 2) + 'px';
    sp.style.top = (e.clientY - r.top - d / 2) + 'px';
    if (getComputedStyle(t).position === 'static') t.style.position = 'relative';
    t.appendChild(sp);
    setTimeout(function () { sp.remove(); }, 600);
  });

  document.addEventListener('click', function (e) {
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
      case 'checkin-do':
        if (!data.checkins) data.checkins = [];
        if (data.checkins.indexOf(ymd(new Date())) < 0) { data.checkins.push(ymd(new Date())); save(); }
        openCheckin(); toast('打卡成功');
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
        if (tx) { data.todos.push({ text: tx, done: false }); save(); openTodos(); }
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

      case 'tool': {
        var map = { search: openSearch, stats: openStats, pomodoro: openPomodoro, todos: openTodos, exams: openExams,
          weektype: openWeekType, periods: openPeriods, subcolors: openSubColors, grades: openGrades, profiles: openProfiles, teachers: openTeachers, checkin: openCheckin, trend: openTrend, speak: speakTimetable, 'today-left': openTodayLeft,
          copytext: openCopyText, backup: openBackup, theme: openTheme,
          dark: function () { S.dark = !S.dark; save(); applyTheme(); render(true); },
          guide: function () { openGuide(0); }, about: openAbout, profile: openProfile };
        if (map[v]) map[v]();
        break;
      }
    }
  });

  function finishGuide() {
    S.guided = true; save();
    var el = document.getElementById('onboard');
    if (el) { el.style.opacity = '0'; el.style.transition = 'opacity .3s'; setTimeout(function () { el.remove(); }, 320); }
    render();
  }

  document.addEventListener('change', function (e) {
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
    applyTheme();
    var w = new Date().getDay(), off = todayOffset();
    if (w === 0) { state.weekOffset = off + 1; state.day = 1; }
    else if (w === 6) { state.weekOffset = off; state.day = 1; }
    else { state.weekOffset = off; state.day = w; }

    render();

    var splash = document.getElementById('splash');
    setTimeout(function () {
      splash.classList.add('hide');
      setTimeout(function () {
        splash.remove();
        if (!S.guided) openGuide(0);
      }, 520);
    }, 1050);

    if ('serviceWorker' in navigator && location.hostname !== 'appassets.androidplatform.net') {
      navigator.serviceWorker.register('./sw.js').catch(function () {});
    }
  }

  if (document.readyState === 'loading') document.addEventListener('DOMContentLoaded', boot);
  else boot();
})();
