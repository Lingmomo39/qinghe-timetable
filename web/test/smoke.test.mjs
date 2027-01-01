/* 青禾课程表单文件 HTML 冒烟测试
 * 用法：cd web && npm test
 * 用 jsdom 加载成品，注入 Canvas 2D 桩，检查启动、五页签、36 工具、
 * 数据持久化、两套外观、每日一句同源、海报格点换算与导出格式。
 */
import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import { fileURLToPath } from 'node:url';
import { JSDOM, VirtualConsole } from 'jsdom';

const root = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const html = fs.readFileSync(path.join(root, 'dist', 'qinghe-timetable-6.6.0.html'), 'utf8');
const LS = 'qh-timetable-v3';

const canvasStub = () => ({
  fillStyle: '', strokeStyle: '', lineWidth: 1, font: '', textAlign: '', textBaseline: '', globalAlpha: 1,
  shadowColor: '', shadowBlur: 0, shadowOffsetY: 0, lineJoin: '',
  clearRect() {}, fillRect() {}, strokeRect() {}, beginPath() {}, moveTo() {}, lineTo() {},
  arc() {}, arcTo() {}, closePath() {}, fill() {}, stroke() {}, save() {}, restore() {},
  fillText() {}, setLineDash() {}, translate() {}, scale() {}, rotate() {},
  createLinearGradient: () => ({ addColorStop() {} }),
  createRadialGradient: () => ({ addColorStop() {} })
});

function boot(storage) {
  const errors = [];
  const vc = new VirtualConsole();
  vc.on('jsdomError', (e) => errors.push(e.message));
  vc.on('error', (m) => errors.push(String(m)));
  const dom = new JSDOM(html, {
    runScripts: 'dangerously',
    url: 'https://localhost/',
    pretendToBeVisual: true,
    virtualConsole: vc,
    beforeParse(win) {
      win.HTMLCanvasElement.prototype.getContext = canvasStub;
      win.HTMLCanvasElement.prototype.toDataURL = () => 'data:image/png;base64,iVBORw0KGgo=';
      win.requestAnimationFrame = (cb) => setTimeout(cb, 0);
      win.scrollTo = () => {};
      win.print = () => { win.__printed = true; };
      win.open = () => null;
      win.fetch = () => Promise.reject(new Error('offline test'));
      if (typeof TextEncoder !== 'undefined') { win.TextEncoder = TextEncoder; win.TextDecoder = TextDecoder; }
      if (storage) win.localStorage.setItem(LS, storage);
    }
  });
  // jsdom 在 body 末尾脚本执行时 readyState 仍为 loading，DOMContentLoaded 在下一拍才触发
  if (!dom.window.__qhBooted) {
    dom.window.document.dispatchEvent(new dom.window.Event('DOMContentLoaded'));
  }
  const { window } = dom;
  const click = (el) => {
    assert.ok(el, '元素存在');
    el.dispatchEvent(new window.MouseEvent('click', { bubbles: true }));
  };
  const byAct = (act, val, attr = 'data-v') => {
    const q = `[data-act="${act}"]` + (val !== undefined ? `[${attr}="${val}"]` : '');
    return window.document.querySelector(q);
  };
  const tap = (act, val, attr = 'data-v') => click(byAct(act, val, attr));
  const stored = () => JSON.parse(window.localStorage.getItem(LS) || '{}');
  return { dom, window, errors, click, byAct, tap, stored, close: () => dom.window.close() };
}

function checkNoErrors(app, label) {
  assert.deepEqual(app.errors, [], `${label} 不应有脚本异常`);
  assert.ok(!app.window.document.querySelector('[style*="z-index:99999"]'), `${label} 不应出现启动失败覆盖层`);
}

let passed = 0;
const tests = [];
function test(name, fn) {
  tests.push([name, fn]);
}
async function run() {
  for (const [name, fn] of tests) {
    await fn();
    passed++;
    console.log('  ✓', name);
  }
}

const app = boot();
const { window } = app;
const doc = window.document;

test('启动后显示今日页且无错误', () => {
  checkNoErrors(app, '启动');
  assert.ok(window.__qhBooted);
  assert.ok(doc.querySelector('#view').textContent.includes('第 '));
  assert.ok(doc.querySelector('.quote-card'));
  assert.equal(doc.documentElement.getAttribute('data-ui'), 'standard');
  assert.equal(doc.documentElement.getAttribute('data-dark'), '0');
  assert.equal(doc.querySelectorAll('.nav').length, 5);
  assert.ok(doc.querySelector('#fabHost .fab'));
});

test('五页签切换正常', () => {
  for (const v of ['week', 'export', 'tools', 'me', 'today']) {
    app.click(doc.querySelector(`.nav[data-go="${v}"]`));
    assert.ok(doc.querySelector('.nav.on').getAttribute('data-go') === v, `切到 ${v}`);
    assert.ok(doc.querySelector('#view').textContent.trim().length > 20, `${v} 内容非空`);
  }
  checkNoErrors(app, '五页签');
});

test('工具页 37 个工具全部可打开', () => {
  app.click(doc.querySelector('.nav[data-go="tools"]'));
  const tools = Array.from(doc.querySelectorAll('[data-act="tool"]'));
  assert.equal(tools.length, 37, '工具数量与网页 TOOLS 一致');
  for (const el of tools) {
    const k = el.getAttribute('data-v');
    doc.querySelector('.sheet').hidden = true;
    doc.querySelector('.scrim').hidden = true;
    doc.body.style.overflow = '';
    const fresh = doc.querySelector(`[data-act="tool"][data-v="${k}"]`);
    assert.ok(fresh, `工具 ${k} 存在`);
    app.click(fresh);
    if (k === 'dark' || k === 'guide' || k === 'speak' || k === 'check-update' || k === 'report') {
      // 深色模式直接切换；引导用全屏层；朗读/检查更新/成绩单（无成绩记录时仅 toast）无弹层
      if (k === 'guide') assert.ok(doc.getElementById('onboard'), '引导层出现');
      else assert.ok(['0', '1'].includes(doc.documentElement.getAttribute('data-dark')));
      const onboard = doc.getElementById('onboard');
      if (onboard) onboard.remove();
      continue;
    }
    assert.equal(doc.querySelector('.sheet').hidden, false, `工具 ${k} 打开弹层`);
    assert.ok(doc.querySelector('.sheet').textContent.trim().length > 2, `工具 ${k} 有内容`);
  }
  // 工具遍历把深色切开了，切回浅色，保持后续测试基线
  if (doc.documentElement.getAttribute('data-dark') === '1') {
    doc.querySelector('.sheet').hidden = true;
    app.click(doc.querySelector('[data-act="tool"][data-v="dark"]'));
  }
  checkNoErrors(app, '工具遍历');
});

test('改课与加课会写入 localStorage 并刷新', () => {
  app.click(doc.querySelector('.nav[data-go="today"]'));
  const onboard = doc.getElementById('onboard');
  if (onboard) onboard.remove();
  const before = app.stored();
  const slot = doc.querySelector('[data-act="open"]');
  assert.ok(slot);
  app.click(slot);
  // 课程详情 -> 点「编辑这节课」打开编辑表单
  app.tap('edit', slot.getAttribute('data-key'), 'data-key');
  const sub = doc.getElementById('e-subject');
  assert.ok(sub);
  sub.value = 'physics';
  sub.dispatchEvent(new window.Event('change', { bubbles: true }));
  doc.getElementById('e-teacher').value = '测试老师';
  doc.getElementById('e-room').value = '测试教室';
  app.tap('save', slot.getAttribute('data-key'), 'data-key');
  const key = slot.getAttribute('data-key');
  assert.equal(app.stored().lessons[key].subject, 'physics');
  assert.equal(app.stored().lessons[key].teacher, '测试老师');
  assert.ok(before.settings.glassUi === false);
  checkNoErrors(app, '改课');
});

test('每日一句：今日页卡片与弹层同源，换一句同步', () => {
  const q1 = doc.querySelector('.quote-card .q-text').textContent;
  // closeSheet 的退场定时器尚未执行，直接复位弹层状态
  doc.querySelector('.sheet').hidden = true;
  doc.querySelector('.scrim').hidden = true;
  doc.querySelector('.sheet').classList.remove('closing');
  doc.querySelector('.scrim').classList.remove('closing');
  doc.body.style.overflow = '';
  const quoteBtn = doc.querySelector('.quote-card');
  assert.ok(quoteBtn, '今日页引文卡存在');
  app.click(quoteBtn);
  assert.ok(doc.getElementById('dqText').textContent.includes(q1), '弹层与卡片一致');
  app.tap('quote-next');
  const q2 = doc.querySelector('.quote-card .q-text').textContent;
  assert.notEqual(q1, q2, '换一句后变化');
  assert.ok(doc.getElementById('dqText').textContent.includes(q2), '弹层同步更新');
  assert.equal(app.stored().settings.dailyQuoteOffset, 1);
  checkNoErrors(app, '每日一句');
});

test('液态玻璃外观开关即时生效并保存', () => {
  app.click(doc.querySelector('.nav[data-go="me"]'));
  const toggle = doc.getElementById('glassUiToggle');
  assert.ok(toggle);
  assert.equal(toggle.checked, false);
  toggle.checked = true;
  toggle.dispatchEvent(new window.Event('change', { bubbles: true }));
  assert.equal(doc.documentElement.getAttribute('data-ui'), 'glass');
  assert.equal(app.stored().settings.glassUi, true);
  assert.equal(doc.getElementById('glassUiToggle').checked, true);
  checkNoErrors(app, '玻璃开关');
});

test('海报网格几何对全部 9 种画风一致，且点格子可改科目', async () => {
  const Poster = window.Poster;
  assert.equal(Object.keys(Poster.STYLES).length, 9);
  for (const k of Object.keys(Poster.STYLES)) {
    const g = Poster.gridGeometry({ style: k, custom: { layout: 'card' } });
    assert.equal(g.length, 6, `${k} 几何数组`);
    assert.ok(g[4] > 150 && g[5] > 60, `${k} 单元格尺寸`);
  }
  // 卡片布局：周一第 1 节中心点换算 (c=0, r=0)
  const g = Poster.gridGeometry({ style: 'sakura' });
  const c = Math.floor((g[0] + g[1] + g[4] * 0.5 - g[0] - g[1]) / g[4]);
  const r = Math.floor((g[2] + g[3] + g[5] * 0.5 - g[2] - g[3]) / g[5]);
  assert.equal(c, 0); assert.equal(r, 0);
  app.click(doc.querySelector('.nav[data-go="export"]'));
  app.tap('poster-edit');
  const cv = doc.getElementById('editCv');
  assert.ok(cv);
  // openPosterEdit 里的绑定走 requestAnimationFrame，jsdom 的 rAF 是 setTimeout(0)
  await new Promise((resolve) => setTimeout(resolve, 10));
  const rect = { left: 0, top: 0, width: 1600, height: 1200 };
  cv.getBoundingClientRect = () => rect;
  const geo = Poster.gridGeometry({ style: 'sakura' }, cv.width, cv.height);
  cv.dispatchEvent(new window.MouseEvent('click', {
    bubbles: true,
    clientX: geo[0] + geo[1] + geo[4] * 2.5,
    clientY: geo[2] + geo[3] + geo[5] * 3.5
  }));
  // 点格子后 openSheet 会重建弹层内容，「改科目」标题出现即代表命中
  assert.ok(doc.querySelector('.sheet').textContent.includes('周三 第 4 节'), '命中周三第 4 节');
  app.tap('poster-set-sub', 'math');
  const period4 = app.stored().settings.periods[4].id;
  assert.equal(app.stored().lessons['3-' + period4].subject, 'math');
  checkNoErrors(app, '海报改课');
});

test('所有导出格式可生成正确字节', () => {
  const Poster = window.Poster;
  const cfg = { title: '课 程 表', footer: '青禾中学 · 八年级 (2) 班 · 第 16 周', week: 16,
    theme: 'sakura', style: 'sakura', decor: true,
    grid: Array.from({ length: 5 }, () => Array.from({ length: 8 }, () => '语文')),
    periods: app.stored().settings.periods };
  const th = Poster.themeOf(cfg);
  assert.equal(th.name, '樱花粉');
  const xlsx = Poster.buildXlsx(cfg);
  const docx = Poster.buildDocx(cfg);
  assert.equal(String.fromCharCode(...xlsx.slice(0, 2)), 'PK');
  assert.equal(String.fromCharCode(...docx.slice(0, 2)), 'PK');
  const csv = Poster.buildCsv(cfg);
  assert.ok(csv.includes('第一节') && csv.includes('第八节'));
  const htmlOut = Poster.buildHtml(cfg, th);
  assert.ok(htmlOut.includes('<table>') && htmlOut.includes('星期一'));
  const docOut = Poster.buildDoc(cfg, th);
  assert.ok(docOut.includes('<h1'));
  const pdf = Poster.jpegToPdf(Uint8Array.from([0xff, 0xd8, 0xff, 0xd9]), 1600, 1200, 842, 595);
  assert.ok(String.fromCharCode(...pdf.slice(0, 5)) === '%PDF-');
  const qr = window.QR.build('测试二维码');
  assert.ok(qr.size >= 21);
  checkNoErrors(app, '导出字节');
});

test('导出页选择格式并确认不会报错', () => {
  const kind = doc.querySelector('input[name="expKind"][value="xlsx"]');
  assert.ok(kind);
  kind.checked = true;
  kind.dispatchEvent(new window.Event('change', { bubbles: true }));
  app.tap('exp-confirm');
  checkNoErrors(app, '确认导出');
});

test('刷新后设置与数据保持（玻璃风格与每日一句偏移）', () => {
  const saved = app.stored();
  app.close();
  const app2 = boot(JSON.stringify(saved));
  assert.equal(app2.window.document.documentElement.getAttribute('data-ui'), 'glass');
  assert.equal(JSON.parse(app2.window.localStorage.getItem(LS)).settings.dailyQuoteOffset, 1);
  assert.equal(JSON.parse(app2.window.localStorage.getItem(LS)).settings.glassUi, true);
  checkNoErrors(app2, '刷新');
  app2.close();
});

test('导入当前 App 备份结构（含 v6.6 字段）并可回导', () => {
  const backup = {
    settings: {
      seed: '#e07a5f', dark: true, darkSeed: '#4a63c8', glassUi: true,
      dailyQuoteOffset: 7, regularFont: true, school: '实验附中', klass: '九年级 (1) 班',
      posterStyle: 'minimal', periods: [
        { id: 'p0', label: '早读', full: '早读', start: '07:50', end: '08:15' },
        { id: 'p1', label: '1', full: '第 1 节', start: '08:20', end: '09:05' }
      ], subColors: { math: '#123456' }
    },
    lessons: { '1-p1': { subject: 'math', teacher: '王老师', room: '301', note: '', week: 'odd', progress: '第 2 章' } },
    profiles: [{ name: '九年级 (1) 班', lessons: { '1-p1': { subject: 'math', teacher: '王老师', room: '301', note: '', week: 'odd', progress: '第 2 章' } } }],
    activeProfile: 0, todos: [{ text: '作业', done: false, subject: 'math' }],
    exams: [{ name: '月考', date: '2027-01-10' }], grades: [{ subject: 'math', name: '月考', score: 92, full: 100, date: '2027-01-10' }],
    checkins: ['2027-01-01'], focusLog: [{ date: '2027-01-01', minutes: 25 }], swapLog: [], teacherMap: { math: '王老师' }, holidays: {},
    unknownField: '保留'
  };
  const a = boot(JSON.stringify(backup));
  assert.equal(a.window.document.documentElement.getAttribute('data-ui'), 'glass');
  assert.equal(a.window.document.documentElement.getAttribute('data-dark'), '1');
  assert.equal(a.window.document.documentElement.getAttribute('data-regular-font'), '1');
  assert.ok(a.window.document.querySelector('#view').textContent.includes('实验附中'));
  assert.equal(a.stored().settings.dailyQuoteOffset, 7);
  assert.equal(a.stored().unknownField, '保留');
  assert.equal(a.stored().settings.periods.length, 2);
  assert.equal(a.stored().settings.subColors.math, '#123456');
  checkNoErrors(a, '导入备份');
  a.close();
});

test('localStorage 不可用时仍能运行', () => {
  const errors = [];
  const vc = new VirtualConsole();
  vc.on('jsdomError', (e) => errors.push(e.message));
  const dom = new JSDOM(html, {
    runScripts: 'dangerously', url: 'https://localhost/', pretendToBeVisual: true, virtualConsole: vc,
    beforeParse(win) {
      win.HTMLCanvasElement.prototype.getContext = canvasStub;
      win.requestAnimationFrame = (cb) => setTimeout(cb, 0);
      win.scrollTo = () => {};
      win.fetch = () => Promise.reject(new Error('offline test'));
      Object.defineProperty(win, 'localStorage', { get() { throw new Error('denied'); } });
    }
  });
  dom.window.document.dispatchEvent(new dom.window.Event('DOMContentLoaded'));
  assert.equal(dom.window.document.querySelector('#view').textContent.includes('第 '), true);
  assert.deepEqual(errors, []);
  dom.window.close();
});

run().then(() => console.log(`\n全部 ${passed} 项冒烟测试通过`));
