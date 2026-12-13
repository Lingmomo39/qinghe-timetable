(function () {
  'use strict';

  var LS_KEY = 'qh-timetable-v1';

  var SUBJECTS = {
    chinese:   { name: '语文',       short: '语文', bg: '#fdece8', ink: '#a03a16', bgd: '#3a2118', inkd: '#f6b49a' },
    math:      { name: '数学',       short: '数学', bg: '#e4eeff', ink: '#1f4fd8', bgd: '#17233f', inkd: '#9db9ff' },
    english:   { name: '英语',       short: '英语', bg: '#e5f6ea', ink: '#146b3a', bgd: '#16302a', inkd: '#8ee0b0' },
    physics:   { name: '物理',       short: '物理', bg: '#ece8fe', ink: '#5530b5', bgd: '#241d3d', inkd: '#c3b4ff' },
    biology:   { name: '生物',       short: '生物', bg: '#ebfbdb', ink: '#3a6b12', bgd: '#24301a', inkd: '#bfe58f' },
    politics:  { name: '道德与法治', short: '道法', bg: '#fde8f3', ink: '#9b1d63', bgd: '#35202e', inkd: '#f3a9cc' },
    history:   { name: '历史',       short: '历史', bg: '#fef1d8', ink: '#8a4b0b', bgd: '#33291a', inkd: '#f0c88a' },
    geography: { name: '地理',       short: '地理', bg: '#dff6f4', ink: '#0b6e63', bgd: '#162b2a', inkd: '#8adfd2' },
    pe:        { name: '体育',       short: '体育', bg: '#ffeddd', ink: '#9c3a0e', bgd: '#372318', inkd: '#ffc19a' },
    music:     { name: '音乐',       short: '音乐', bg: '#f1e8fd', ink: '#6b21a8', bgd: '#271d3a', inkd: '#cbaef7' },
    art:       { name: '美术',       short: '美术', bg: '#ffe6e9', ink: '#b01b3c', bgd: '#3a1a21', inkd: '#ffa9b8' },
    it:        { name: '信息科技',   short: '信息', bg: '#e0f4fb', ink: '#0b6a87', bgd: '#132b33', inkd: '#8fd9ef' },
    class:     { name: '班会',       short: '班会', bg: '#e9edf6', ink: '#3a4a6b', bgd: '#232a3a', inkd: '#b8c4dc' },
    study:     { name: '自习',       short: '自习', bg: '#f1f4f9', ink: '#64748b', bgd: '#1c2230', inkd: '#98a5bc' }
  };

  var PERIODS = [
    { id: 'p0', label: '早读', full: '早读',     start: '07:50', end: '08:15' },
    { id: 'p1', label: '1',    full: '第 1 节',  start: '08:20', end: '09:05' },
    { id: 'p2', label: '2',    full: '第 2 节',  start: '09:15', end: '10:00' },
    { id: 'p3', label: '3',    full: '第 3 节',  start: '10:30', end: '11:15' },
    { id: 'p4', label: '4',    full: '第 4 节',  start: '11:25', end: '12:10' },
    { id: 'p5', label: '5',    full: '第 5 节',  start: '14:00', end: '14:45' },
    { id: 'p6', label: '6',    full: '第 6 节',  start: '14:55', end: '15:40' },
    { id: 'p7', label: '7',    full: '第 7 节',  start: '15:50', end: '16:35' },
    { id: 'p8', label: '8',    full: '第 8 节',  start: '16:45', end: '17:30' }
  ];

  var BREAKS = { p2: '课间操 10:00 – 10:30', p4: '午休 12:10 – 14:00' };
  var DAY_NAMES = ['', '周一', '周二', '周三', '周四', '周五'];

  var SEED = {
    '1': ['chinese|王丽娟|本班教室|背诵《三峡》', 'math|陈志远|本班教室|一次函数图象', 'english|林晓|本班教室|Unit 6 阅读', 'physics|赵鹏|实验楼 302|凸透镜成像实验', 'pe|孙皓|操场|800 米测试', 'politics|周敏|本班教室|维护国家安全', 'biology|许静|生物实验室|细菌和真菌', 'history|胡兵|本班教室|抗日战争的胜利', 'study||本班教室|错题整理'],
    '2': ['english|林晓|本班教室|Unit 6 语法', 'chinese|王丽娟|本班教室|说明文阅读', 'math|陈志远|本班教室|函数图象练习', 'geography|吴倩|本班教室|中国的气候', 'physics|赵鹏|实验楼 302|习题讲评', 'it|郑凯|机房 A|Excel 函数', 'music|钱蕾|音乐教室|合唱排练', 'history|胡兵|本班教室|内战爆发', 'study||本班教室|英语单词背诵'],
    '3': ['chinese|王丽娟|本班教室|作文讲评', 'english|林晓|本班教室|听力训练', 'chinese|王丽娟|本班教室|古诗鉴赏', 'math|陈志远|本班教室|一次函数应用', 'biology|许静|生物实验室|细菌和真菌实验', 'it|郑凯|机房 A|图表制作', 'pe|孙皓|操场|篮球', 'politics|周敏|本班教室|维护国家安全', 'study||本班教室|数学作业'],
    '4': ['english|林晓|本班教室|Unit 6 写作', 'physics|赵鹏|实验楼 302|质量与密度', 'math|陈志远|本班教室|单元小测', 'chinese|王丽娟|本班教室|综合性学习', 'english|林晓|本班教室|阅读理解', 'history|胡兵|本班教室|人民解放战争', 'geography|吴倩|本班教室|长江三角洲', 'art|冯涛|美术教室|色彩构成', 'study||本班教室|物理习题'],
    '5': ['chinese|王丽娟|本班教室|文言文复习', 'chinese|王丽娟|本班教室|名著导读', 'english|林晓|本班教室|口语展示', 'math|陈志远|本班教室|周末作业讲评', 'politics|周敏|本班教室|国家利益', 'pe|孙皓|操场|体能训练', 'biology|许静|生物实验室|人类对细菌的利用', 'class|周敏|本班教室|冬季安全主题班会', 'study||本班教室|整理一周笔记']
  };

  function seedData() {
    var lessons = {};
    Object.keys(SEED).forEach(function (day) {
      SEED[day].forEach(function (row, i) {
        var f = row.split('|');
        lessons[day + '-' + PERIODS[i].id] = { subject: f[0], teacher: f[1] || '', room: f[2] || '', note: f[3] || '' };
      });
    });
    return {
      version: 1,
      school: '青禾中学',
      klass: '八年级 (2) 班',
      weekNo: 16,
      baseMonday: '2026-12-14',
      lessons: lessons
    };
  }

  var data = load();
  var state = { view: 'today', weekOffset: 0, day: 1, editing: null };
  var lastView = null;

  /* ---------- 工具 ---------- */
  function load() {
    try {
      var raw = localStorage.getItem(LS_KEY);
      if (raw) {
        var d = JSON.parse(raw);
        if (d && d.lessons && d.baseMonday) return d;
      }
    } catch (e) { /* 坏数据重新来 */ }
    return seedData();
  }
  function save() {
    try { localStorage.setItem(LS_KEY, JSON.stringify(data)); } catch (e) {}
  }
  function esc(s) {
    return String(s == null ? '' : s).replace(/[&<>"']/g, function (c) {
      return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c];
    });
  }
  function subStyle(key) {
    var s = SUBJECTS[key] || SUBJECTS.study;
    return '--sub-bg:' + s.bg + ';--sub-ink:' + s.ink + ';--sub-bgd:' + s.bgd + ';--sub-inkd:' + s.inkd + ';';
  }
  function subName(key) { return (SUBJECTS[key] || SUBJECTS.study).name; }

  function hm(t) { var p = t.split(':'); return (+p[0]) * 60 + (+p[1]); }
  function nowMin() { var d = new Date(); return d.getHours() * 60 + d.getMinutes(); }
  function todayDay() { var w = new Date().getDay(); return w === 0 ? 7 : w; }   // 1..7
  function mondayOf(date) {
    var d = new Date(date.getFullYear(), date.getMonth(), date.getDate());
    var w = d.getDay();
    d.setDate(d.getDate() - (w === 0 ? 6 : w - 1));
    return d;
  }
  function baseMonday() { return new Date(data.baseMonday + 'T00:00:00'); }
  function todayOffset() { return Math.round((mondayOf(new Date()) - baseMonday()) / 604800000); }
  function dayDate(day) {
    var d = baseMonday();
    d.setDate(d.getDate() + state.weekOffset * 7 + (day - 1));
    return d;
  }
  function md(d) { return (d.getMonth() + 1) + '/' + d.getDate(); }
  function mdCN(d) { return (d.getMonth() + 1) + ' 月 ' + d.getDate() + ' 日'; }
  function weekNo() { return data.weekNo + state.weekOffset; }

  function periodNow() {
    var m = nowMin();
    for (var i = 0; i < PERIODS.length; i++) {
      if (m >= hm(PERIODS[i].start) && m < hm(PERIODS[i].end)) return i;
    }
    return -1;
  }
  function nextPeriod() {
    var m = nowMin();
    for (var i = 0; i < PERIODS.length; i++) {
      if (m < hm(PERIODS[i].end)) return i;
    }
    return -1;
  }
  function isRealDay(day) {
    return state.weekOffset === todayOffset() && todayDay() === day;
  }

  /* ---------- 弹层 ---------- */
  var scrim = document.createElement('div');
  scrim.className = 'scrim';
  scrim.hidden = true;
  var sheet = document.createElement('div');
  sheet.className = 'sheet';
  sheet.hidden = true;
  document.body.appendChild(scrim);
  document.body.appendChild(sheet);
  scrim.addEventListener('click', closeSheet);

  function openSheet(html) {
    sheet.innerHTML = '<div class="grab"></div>' + html;
    sheet.hidden = false;
    scrim.hidden = false;
    sheet.scrollTop = 0;
  }
  function closeSheet() {
    sheet.hidden = true;
    scrim.hidden = true;
    state.editing = null;
  }

  /* ---------- 今日 ---------- */
  function renderToday() {
    var day = state.day;
    var real = isRealDay(day);
    var m = nowMin();
    var nowIdx = real ? periodNow() : -1;
    var nextIdx = real ? nextPeriod() : -1;

    var days = '';
    for (var d = 1; d <= 5; d++) {
      var dd = dayDate(d);
      days += '<button class="day' + (d === day ? ' is-on' : '') + '" data-action="pick-day" data-day="' + d + '">' +
        '<b>' + DAY_NAMES[d].slice(1) + '</b><span>' + dd.getDate() + '</span></button>';
    }

    var nextBox = '';
    if (real && nextIdx >= 0) {
      var np = PERIODS[nextIdx];
      var nl = data.lessons[day + '-' + np.id];
      var left = hm(np.start) - m;
      var doing = nextIdx === nowIdx;
      var body = np.full + ' ' + np.start + ' · ' + (nl ? subName(nl.subject) : '空课') +
        (nl && nl.room ? ' · ' + esc(nl.room) : '');
      nextBox = '<div class="next"><span class="dot"></span><p><b>' +
        (doing ? '正在上' : '下一节') + '</b> · ' + body +
        (doing ? '，还有 ' + (hm(np.end) - m) + ' 分钟下课' : (left > 0 ? '，还有 ' + left + ' 分钟' : '')) +
        '</p></div>';
    } else if (real && todayDay() > 5) {
      nextBox = '<div class="next"><span class="dot"></span><p><b>今天是周末</b> · 没有课，好好休息</p></div>';
    }

    var rows = '';
    PERIODS.forEach(function (p, i) {
      var key = day + '-' + p.id;
      var l = data.lessons[key];
      var cls = 'card';
      var tag = '';
      if (real && i < nowIdx) cls += ' is-done';
      if (real && i === nowIdx) { cls += ' is-now'; tag = '<span class="tag">进行中</span>'; }
      else if (real && i === nextIdx) { cls += ' is-now'; tag = '<span class="tag">下一节</span>'; }

      if (!l) {
        rows += '<div class="row"><div class="slot"><b>' + p.label + '</b><span>' + p.start + '</span></div>' +
          '<button class="card is-empty" data-action="edit" data-key="' + key + '">＋ 添加课程</button></div>';
      } else {
        rows += '<div class="row"><div class="slot"><b>' + p.label + '</b><span>' + p.start + '</span></div>' +
          '<button class="' + cls + '" style="' + subStyle(l.subject) + '" data-action="open" data-key="' + key + '">' +
          '<div class="c-main"><div class="c-name">' + esc(subName(l.subject)) + tag + '</div>' +
          '<div class="c-meta">' + esc(l.teacher || '—') + (l.note ? ' · ' + esc(l.note) : '') + '</div></div>' +
          (l.room ? '<span class="c-room">' + esc(l.room) + '</span>' : '') +
          '</button></div>';
      }

      if (BREAKS[p.id]) {
        rows += '<div class="break"><span>' + BREAKS[p.id] + '</span><i></i></div>';
      }
    });

    var w0 = dayDate(1), w4 = dayDate(5);
    document.getElementById('view').innerHTML =
      '<header class="appbar"><div>' +
      '<p class="eyebrow">' + esc(data.school) + ' · ' + esc(data.klass) + '</p>' +
      '<h1>第 ' + weekNo() + ' 周<small>' + mdCN(w0) + ' – ' + mdCN(w4) + '</small></h1>' +
      '</div>' +
      '<div style="display:flex;gap:8px">' +
      '<button class="iconbtn" data-action="week-prev" aria-label="上一周"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M15 5l-7 7 7 7"/></svg></button>' +
      '<button class="iconbtn" data-action="week-next" aria-label="下一周"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 5l7 7-7 7"/></svg></button>' +
      '</div></header>' +
      '<div class="days">' + days + '</div>' +
      nextBox +
      '<div class="list">' + rows + '</div>';
  }

  /* ---------- 全周 ---------- */
  function renderWeek() {
    var today = todayOffset() === state.weekOffset ? todayDay() : -1;
    var head = '<div class="hd"></div>';
    for (var d = 1; d <= 5; d++) {
      head += '<div class="hd' + (d === today ? ' is-today' : '') + '"><b>' + DAY_NAMES[d].slice(1) + '</b>' + dayDate(d).getDate() + '</div>';
    }

    var body = '';
    var nowIdx = periodNow();
    PERIODS.forEach(function (p, i) {
      body += '<div class="slotno"><b>' + p.label + '</b></div>';
      for (var d = 1; d <= 5; d++) {
        var key = d + '-' + p.id;
        var l = data.lessons[key];
        if (!l) {
          body += '<button class="cell is-empty" data-action="edit" data-key="' + key + '"><b>空</b></button>';
        } else {
          var isNow = today === d && nowIdx === i;
          body += '<button class="cell' + (isNow ? ' is-now' : '') + '" style="' + subStyle(l.subject) + '" data-action="open" data-key="' + key + '">' +
            '<b>' + esc(SUBJECTS[l.subject] ? SUBJECTS[l.subject].short : '自习') + '</b>' +
            '<span>' + esc((l.teacher || '').slice(0, 1) || '—') + '</span></button>';
        }
      }
      if (BREAKS[p.id]) {
        body += '<div class="break" style="grid-column:1/-1"><i></i><span>' + BREAKS[p.id] + '</span><i></i></div>';
      }
    });

    var w0 = dayDate(1), w4 = dayDate(5);
    document.getElementById('view').innerHTML =
      '<header class="appbar"><div>' +
      '<p class="eyebrow">' + esc(data.klass) + '</p>' +
      '<h1>第 ' + weekNo() + ' 周<small>' + md(w0) + ' – ' + md(w4) + '</small></h1>' +
      '</div><div style="display:flex;gap:8px">' +
      '<button class="iconbtn" data-action="week-prev" aria-label="上一周"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M15 5l-7 7 7 7"/></svg></button>' +
      '<button class="iconbtn" data-action="week-next" aria-label="下一周"><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 5l7 7-7 7"/></svg></button>' +
      '</div></header>' +
      '<div class="grid">' + head + body + '</div>' +
      '<p class="hint">点任意格子可以查看或修改这节课。</p>';
  }

  /* ---------- 设置 ---------- */
  function renderSettings() {
    document.getElementById('view').innerHTML =
      '<header class="appbar"><div><p class="eyebrow">课程表</p><h1>设置<small>改完自动保存</small></h1></div></header>' +
      '<div class="group">' +
      '<div class="field"><label for="f-school">学校</label><input id="f-school" data-field="school" value="' + esc(data.school) + '"></div>' +
      '<div class="field"><label for="f-klass">班级</label><input id="f-klass" data-field="klass" value="' + esc(data.klass) + '"></div>' +
      '<div class="field"><label for="f-week">本周是</label><input id="f-week" data-field="weekNo" type="number" min="1" max="30" value="' + data.weekNo + '"><span style="color:var(--muted);font-size:14px">周</span></div>' +
      '<div class="field"><label for="f-base">该周周一</label><input id="f-base" data-field="baseMonday" type="date" value="' + esc(data.baseMonday) + '"></div>' +
      '</div>' +
      '<h3 class="h3">数据</h3>' +
      '<div class="btnrow"><button class="btn" data-action="export">导出备份</button><button class="btn" data-action="import">导入备份</button></div>' +
      '<div class="btnrow"><button class="btn danger" data-action="reset">恢复示例课表</button></div>' +
      '<p class="hint">课表存在这台手机里，离线也能看。换手机前先导出备份。</p>' +
      '<h3 class="h3">关于</h3>' +
      '<p class="hint">青禾课程表 1.0 · 节次时间可在“今日”页长按课程修改说明，节次时间表改的是 app.js 里的 PERIODS。</p>';
  }

  /* ---------- 详情 / 编辑 ---------- */
  function openDetail(key) {
    var l = data.lessons[key];
    if (!l) { openEdit(key); return; }
    var parts = key.split('-');
    var day = +parts[0];
    var pid = parts[1];
    var p = PERIODS.filter(function (x) { return x.id === pid; })[0];
    var d = dayDate(day);
    openSheet(
      '<h2 style="color:' + (SUBJECTS[l.subject] || SUBJECTS.study).ink + '">' + esc(subName(l.subject)) + '</h2>' +
      '<p class="sub">' + DAY_NAMES[day] + ' ' + md(d) + ' · ' + p.full + ' · ' + p.start + ' – ' + p.end + '</p>' +
      '<dl class="kv">' +
      '<div><dt>老师</dt><dd>' + esc(l.teacher || '—') + '</dd></div>' +
      '<div><dt>教室</dt><dd>' + esc(l.room || '—') + '</dd></div>' +
      '<div><dt>内容</dt><dd>' + esc(l.note || '—') + '</dd></div>' +
      '</dl>' +
      '<div class="btnrow"><button class="btn primary" data-action="edit" data-key="' + key + '">编辑这节课</button></div>' +
      '<div class="btnrow"><button class="btn danger" data-action="del" data-key="' + key + '">清空</button><button class="btn" data-action="close">关闭</button></div>'
    );
  }

  function openEdit(key) {
    var parts = key.split('-');
    var day = +parts[0];
    var pid = parts[1];
    var l = data.lessons[key] || { subject: '', teacher: '', room: '', note: '' };
    var opts = Object.keys(SUBJECTS).map(function (k) {
      return '<option value="' + k + '"' + (k === l.subject ? ' selected' : '') + '>' + SUBJECTS[k].name + '</option>';
    }).join('');
    var pOpts = PERIODS.map(function (p) {
      return '<option value="' + p.id + '"' + (p.id === pid ? ' selected' : '') + '>' + p.full + '（' + p.start + '）</option>';
    }).join('');
    var dOpts = [1, 2, 3, 4, 5].map(function (d) {
      return '<option value="' + d + '"' + (d === day ? ' selected' : '') + '>' + DAY_NAMES[d] + '</option>';
    }).join('');

    openSheet(
      '<h2>' + (data.lessons[key] ? '编辑课程' : '添加课程') + '</h2>' +
      '<div class="form" id="editForm">' +
      '<div class="line"><div><span class="flabel">星期</span><select id="e-day">' + dOpts + '</select></div>' +
      '<div><span class="flabel">节次</span><select id="e-period">' + pOpts + '</select></div></div>' +
      '<div><span class="flabel">科目</span><select id="e-subject">' + opts + '</select></div>' +
      '<div><span class="flabel">老师</span><input id="e-teacher" value="' + esc(l.teacher) + '" placeholder="例如 王丽娟"></div>' +
      '<div><span class="flabel">教室</span><input id="e-room" value="' + esc(l.room) + '" placeholder="例如 实验楼 302"></div>' +
      '<div><span class="flabel">内容 / 备注</span><input id="e-note" value="' + esc(l.note) + '" placeholder="例如 凸透镜成像实验"></div>' +
      '</div>' +
      '<div class="btnrow"><button class="btn primary" data-action="save" data-key="' + key + '">保存</button>' +
      '<button class="btn" data-action="close">取消</button></div>'
    );
  }

  /* ---------- 渲染入口 ---------- */
  function render() {
    if (state.view === 'today') renderToday();
    else if (state.view === 'week') renderWeek();
    else renderSettings();
    Array.prototype.forEach.call(document.querySelectorAll('.tab'), function (t) {
      t.classList.toggle('is-on', t.getAttribute('data-go') === state.view);
    });
    if (lastView !== state.view) {
      lastView = state.view;
      if (window.scrollTo) window.scrollTo(0, 0);
    }
  }

  /* ---------- 事件 ---------- */
  document.addEventListener('click', function (e) {
    var go = e.target.closest('[data-go]');
    if (go) {
      state.view = go.getAttribute('data-go');
      render();
      return;
    }
    var t = e.target.closest('[data-action]');
    if (!t) return;
    var a = t.getAttribute('data-action');
    var key = t.getAttribute('data-key');

    if (a === 'pick-day') { state.day = +t.getAttribute('data-day'); render(); }
    else if (a === 'week-prev') { state.weekOffset -= 1; render(); }
    else if (a === 'week-next') { state.weekOffset += 1; render(); }
    else if (a === 'open') { openDetail(key); }
    else if (a === 'edit') { openEdit(key); }
    else if (a === 'close') { closeSheet(); }
    else if (a === 'del') {
      if (confirm('清空这节课？')) { delete data.lessons[key]; save(); closeSheet(); render(); }
    }
    else if (a === 'save') {
      var day = document.getElementById('e-day').value;
      var pid = document.getElementById('e-period').value;
      var nk = day + '-' + pid;
      data.lessons[nk] = {
        subject: document.getElementById('e-subject').value,
        teacher: document.getElementById('e-teacher').value.trim(),
        room: document.getElementById('e-room').value.trim(),
        note: document.getElementById('e-note').value.trim()
      };
      if (nk !== key) delete data.lessons[key];
      save(); closeSheet(); render();
    }
    else if (a === 'export') {
      openSheet(
        '<h2>导出备份</h2><p class="sub">复制下面的内容保存好，换手机用。</p>' +
        '<textarea id="exportBox" readonly>' + esc(JSON.stringify(data, null, 2)) + '</textarea>' +
        '<div class="btnrow"><button class="btn primary" data-action="copy">复制</button><button class="btn" data-action="close">关闭</button></div>'
      );
    }
    else if (a === 'copy') {
      var box = document.getElementById('exportBox');
      box.select(); box.setSelectionRange(0, 99999);
      var ok = false;
      try { ok = document.execCommand('copy'); } catch (e) {}
      if (!ok && navigator.clipboard) {
        navigator.clipboard.writeText(box.value); ok = true;
      }
      alert(ok ? '已复制' : '请长按文本框手动复制');
    }
    else if (a === 'import') {
      openSheet(
        '<h2>导入备份</h2><p class="sub">把导出的内容整段粘贴进来。</p>' +
        '<textarea id="importBox" placeholder="粘贴 JSON"></textarea>' +
        '<div class="btnrow"><button class="btn primary" data-action="do-import">导入</button><button class="btn" data-action="close">取消</button></div>'
      );
    }
    else if (a === 'do-import') {
      try {
        var raw = document.getElementById('importBox').value;
        var d = JSON.parse(raw);
        if (!d || !d.lessons || !d.baseMonday) throw new Error('格式不对');
        data = d; save(); closeSheet(); render(); alert('已导入');
      } catch (err) { alert('导入失败：' + err.message); }
    }
    else if (a === 'reset') {
      if (confirm('恢复成示例课表？现在的改动会丢掉。')) {
        data = seedData(); save(); render();
      }
    }
  });

  document.addEventListener('input', function (e) {
    var f = e.target.getAttribute && e.target.getAttribute('data-field');
    if (!f) return;
    if (f === 'weekNo') data.weekNo = Math.max(1, Math.min(30, +e.target.value || 1));
    else data[f] = e.target.value;
    save();
  });

  /* ---------- 启动 ---------- */
  (function boot() {
    var w = new Date().getDay();          // 0 周日
    var off = todayOffset();
    if (w === 0) { state.weekOffset = off + 1; state.day = 1; }
    else if (w === 6) { state.weekOffset = off; state.day = 1; }
    else { state.weekOffset = off; state.day = w; }
    render();
    if ('serviceWorker' in navigator && location.hostname !== 'appassets.androidplatform.net') {
      navigator.serviceWorker.register('./sw.js').catch(function () {});
    }
  })();
})();
