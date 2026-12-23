// Shaper Eitaa Mini App — SDK Integration, Canvas Renderer, Controls, i18n & Storage

const I18N = {
  fa: {
    app_name: 'شیپر',
    tagline: 'بچین • تعادل • پیروزی',
    eitaa_connected: 'متصل به ایتا',
    btn_play: 'شروع بازی',
    btn_endless: 'حالت بی‌نهایت',
    btn_levels: 'مراحل',
    btn_leaderboard: 'رتبه‌بندی',
    btn_drop: '⬇ رها کن',
    btn_save: 'ذخیره',
    btn_resume: 'ادامه',
    btn_retry: 'تلاش دوباره',
    btn_home: 'خانه',
    btn_next: 'مرحله بعدی',
    title_levels: 'مراحل بازی',
    title_leaderboard: 'جدول امتیازات',
    title_settings: 'تنظیمات',
    title_paused: 'توقف',
    title_clear: 'عالی! متعادل شد',
    title_over: 'برج فرو ریخت',
    title_endless_over: 'پایان رکوردگیری',
    local_badge: 'رتبه‌بندی محلی برنامک',
    tab_endless: 'بی‌نهایت',
    tab_campaign: 'مراحل',
    label_next: 'بعدی',
    label_hold: 'ثابت نگه دار!',
    label_drag_hint: 'بکشید و نشانه بگیرید • رها کنید یا دکمه «رها کن» بزنید',
    label_player_name: 'نام بازیکن',
    setting_avatar_color: 'رنگ نشان',
    setting_language: 'زبان برنامه',
    setting_sound: 'افکت‌های صوتی',
    setting_haptics: 'لرزش لمسی',
    setting_auto_drop: 'رها کردن خودکار',
    clear_scores: 'پاک کردن امتیازها',
    new_record: 'رکورد جدید!',
    stat_stacked: 'چیده‌شده',
    stat_max_combo: 'بهترین کمبو',
    stat_height: 'ارتفاع',
    empty_lb: 'هنوز رکوردی ثبت نشده! اولین نفر باشید.',
    lvl_fmt: (n) => `مرحله ${n}`,
    wave_fmt: (n) => `موج ${n}`,
    perfect_fmt: (p) => `+${p} عالی!`,
    centered_fmt: (p) => `+${p} دقیق!`,
    wave_pop: (n) => `موج ${n}!`,
    lb_sub: (s, h, c) => `${s} قطعه • ${h}cm • ×${c}`,
    camp_sub: (n) => `${n} مرحله رد شده`,
    default_player: 'بازیکن ۱'
  },
  en: {
    app_name: 'Shaper',
    tagline: 'STACK • BALANCE • CONQUER',
    eitaa_connected: 'Connected to Eitaa',
    btn_play: 'PLAY',
    btn_endless: 'ENDLESS RUSH',
    btn_levels: 'LEVELS',
    btn_leaderboard: 'RANKS',
    btn_drop: '⬇ DROP',
    btn_save: 'SAVE',
    btn_resume: 'RESUME',
    btn_retry: 'TRY AGAIN',
    btn_home: 'HOME',
    btn_next: 'NEXT LEVEL',
    title_levels: 'Levels',
    title_leaderboard: 'Leaderboard',
    title_settings: 'Settings',
    title_paused: 'Paused',
    title_clear: 'Balanced!',
    title_over: 'Tower Fell',
    title_endless_over: 'Run Complete',
    local_badge: 'LOCAL LEADERBOARD',
    tab_endless: 'Endless',
    tab_campaign: 'Campaign',
    label_next: 'NEXT',
    label_hold: 'HOLD STEADY',
    label_drag_hint: 'Drag to aim • Release or tap DROP',
    label_player_name: 'Player Name',
    setting_avatar_color: 'Badge Color',
    setting_language: 'Language',
    setting_sound: 'Sound Effects',
    setting_haptics: 'Haptic Feedback',
    setting_auto_drop: 'Release to Drop',
    clear_scores: 'Clear Local Scores',
    new_record: 'NEW RECORD!',
    stat_stacked: 'Stacked',
    stat_max_combo: 'Best Combo',
    stat_height: 'Height',
    empty_lb: 'No records yet! Claim #1 now.',
    lvl_fmt: (n) => `LVL ${n}`,
    wave_fmt: (n) => `WAVE ${n}`,
    perfect_fmt: (p) => `+${p} PERFECT!`,
    centered_fmt: (p) => `+${p} CENTERED`,
    wave_pop: (n) => `WAVE ${n}!`,
    lb_sub: (s, h, c) => `${s} stacked • ${h}cm • ×${c}`,
    camp_sub: (n) => `${n} levels cleared`,
    default_player: 'Player 1'
  }
};

const STORAGE_KEY = 'shaper_eitaa_state_v1';
const eitaaApp = window.Eitaa && window.Eitaa.WebApp ? window.Eitaa.WebApp : null;

const store = loadStore();
const physics = new PhysicsEngine();
const sfx = new SoundFX();

function defaultStore() {
  const eitaaUser = eitaaApp && eitaaApp.initDataUnsafe ? eitaaApp.initDataUnsafe.user : null;
  const userName = eitaaUser && eitaaUser.first_name
    ? String(eitaaUser.first_name).slice(0, 18)
    : 'بازیکن ۱';
  return {
    lang: 'fa',
    playerName: userName,
    colorIdx: 0,
    sound: true,
    haptics: true,
    autoDrop: true,
    progress: { 1: { unlocked: true, stars: 0, best: 0 } },
    endlessScores: [],
    campaignScores: []
  };
}

function loadStore() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (!raw) return defaultStore();
    return Object.assign(defaultStore(), JSON.parse(raw));
  } catch {
    return defaultStore();
  }
}

function saveStore() {
  try { localStorage.setItem(STORAGE_KEY, JSON.stringify(store)); } catch {}
}

function t(k) { return I18N[store.lang][k] ?? k; }

function haptic(type = 'light') {
  if (!store.haptics) return;
  try {
    if (eitaaApp?.HapticFeedback?.impactOccurred) {
      eitaaApp.HapticFeedback.impactOccurred(type);
      return;
    }
    if (navigator.vibrate) navigator.vibrate(type === 'heavy' ? 35 : 14);
  } catch {}
}

// Init Eitaa SDK cleanly
if (eitaaApp) {
  try {
    eitaaApp.ready?.();
    eitaaApp.expand?.();
    eitaaApp.enableClosingConfirmation?.();
    const u = eitaaApp.initDataUnsafe?.user;
    if (u?.first_name && (!localStorage.getItem(STORAGE_KEY))) {
      store.playerName = String(u.first_name).slice(0, 18);
      saveStore();
    }
    document.getElementById('eitaa-badge').classList.remove('hidden');
  } catch {}
}

// App Navigation & Back Button Integration
let currentScreen = 'home';
let lbTab = 'endless';

function showScreen(name) {
  currentScreen = name;
  document.querySelectorAll('.screen').forEach(el => el.classList.remove('active'));
  document.getElementById(`screen-${name}`).classList.add('active');
  if (eitaaApp?.BackButton) {
    if (name === 'home') eitaaApp.BackButton.hide?.();
    else eitaaApp.BackButton.show?.();
  }
  if (name === 'home') refreshHome();
  if (name === 'levels') renderLevels();
  if (name === 'leaderboard') renderLeaderboard();
  if (name === 'game') resizeCanvas();
}

if (eitaaApp?.BackButton?.onClick) {
  eitaaApp.BackButton.onClick(() => {
    if (!document.getElementById('settings-modal').classList.contains('hidden')) {
      closeSettings();
    } else if (currentScreen === 'game' && (game.phase === 'AIMING' || game.phase === 'SETTLING' || game.phase === 'HOLD')) {
      togglePause();
    } else if (currentScreen !== 'home') {
      showScreen('home');
    }
  });
}

function applyI18n() {
  document.documentElement.lang = store.lang;
  document.documentElement.dir = store.lang === 'fa' ? 'rtl' : 'ltr';
  document.title = store.lang === 'fa' ? 'شیپر | Shaper' : 'Shaper | شیپر';
  document.querySelectorAll('[data-i18n]').forEach(el => {
    const key = el.getAttribute('data-i18n');
    const v = t(key);
    if (typeof v === 'string') el.textContent = v;
  });
  document.getElementById('btn-lang-toggle').textContent = store.lang === 'fa' ? 'EN' : 'فا';
  document.querySelectorAll('[data-lang]').forEach(btn => {
    btn.classList.toggle('active', btn.dataset.lang === store.lang);
  });
  sfx.enabled = store.sound;
  refreshHome();
  if (currentScreen === 'levels') renderLevels();
  if (currentScreen === 'leaderboard') renderLeaderboard();
}

function getNextLevelNum() {
  for (const l of LEVELS) {
    const p = store.progress[l.number];
    if ((!p && l.number === 1) || (p?.unlocked && (p.stars || 0) === 0)) return l.number;
  }
  return LEVELS.filter(l => l.number === 1 || store.progress[l.number]?.unlocked).pop()?.number || 1;
}

function refreshHome() {
  document.getElementById('home-player-name').textContent = store.playerName;
  document.getElementById('player-dot').style.background = AVATAR_PALETTE[store.colorIdx] || '#00E5FF';
  const totalStars = LEVELS.reduce((acc, l) => acc + (store.progress[l.number]?.stars || 0), 0);
  const starsTxt = `${totalStars} / ${LEVELS.length * 3}`;
  document.getElementById('home-stars').textContent = starsTxt;
  document.getElementById('levels-total-stars').textContent = starsTxt;
  const bestEnd = store.endlessScores.length ? Math.max(...store.endlessScores.map(s => s.score)) : 0;
  document.getElementById('home-best').textContent = bestEnd;
  const nextLvl = getNextLevelNum();
  document.getElementById('btn-play-label').textContent = `${t('btn_play')} • ${I18N[store.lang].lvl_fmt(nextLvl)}`;
}

function renderLevels() {
  const grid = document.getElementById('levels-grid');
  grid.innerHTML = '';
  for (const l of LEVELS) {
    const p = store.progress[l.number] || { unlocked: l.number === 1, stars: 0, best: 0 };
    const btn = document.createElement('button');
    btn.className = `level-tile${p.unlocked ? '' : ' locked'}`;
    btn.type = 'button';
    if (!p.unlocked) {
      btn.innerHTML = `<span></span><span style="font-size:24px">🔒</span><span class="lvl-name">${l.number}</span>`;
    } else {
      const icons = [
        l.mode.includes('SEESAW') ? '⚖️' : '',
        l.wind ? '💨' : '',
        l.mode === 'SWAYING' ? '↔️' : '',
        l.width < 4.5 ? '🎯' : ''
      ].join(' ').trim() || `${l.shapes.length}■`;
      const stars = '★'.repeat(p.stars || 0) + '☆'.repeat(3 - (p.stars || 0));
      btn.innerHTML = `
        <span class="lvl-mode">${icons}</span>
        <div>
          <div class="lvl-num">${l.number}</div>
          <div class="lvl-name">${store.lang === 'fa' ? l.fa : l.en}</div>
        </div>
        <span class="lvl-stars">${stars}</span>`;
      btn.onclick = () => startLevel(l.number);
    }
    grid.appendChild(btn);
  }
}

function renderLeaderboard() {
  const list = document.getElementById('leaderboard-list');
  list.innerHTML = '';
  const items = lbTab === 'endless'
    ? [...store.endlessScores].sort((a, b) => b.score - a.score).slice(0, 30)
    : Object.values(store.campaignScores.reduce((map, e) => {
        const key = e.name.toLowerCase();
        if (!map[key]) map[key] = { name: e.name, colorIdx: e.colorIdx, byLvl: {} };
        const prev = map[key].byLvl[e.lvl] || { score: 0, stars: 0 };
        map[key].byLvl[e.lvl] = { score: Math.max(prev.score, e.score), stars: Math.max(prev.stars, e.stars) };
        return map;
      }, {})).map(p => ({
        name: p.name, colorIdx: p.colorIdx,
        cleared: Object.keys(p.byLvl).length,
        stars: Object.values(p.byLvl).reduce((a, b) => a + b.stars, 0),
        score: Object.values(p.byLvl).reduce((a, b) => a + b.score, 0)
      })).sort((a, b) => b.stars - a.stars || b.score - a.score);

  if (!items.length) {
    const empty = document.createElement('div');
    empty.className = 'empty-state';
    const icon = document.createElement('div');
    icon.style.fontSize = '44px';
    icon.textContent = '🏆';
    const p = document.createElement('p');
    p.textContent = t('empty_lb');
    empty.append(icon, p);
    list.appendChild(empty);
    return;
  }

  items.forEach((it, idx) => {
    const row = document.createElement('div');
    const isMe = it.name.toLowerCase() === store.playerName.toLowerCase();
    row.className = `lb-row${isMe ? ' me' : ''}`;
    const sub = lbTab === 'endless'
      ? I18N[store.lang].lb_sub(it.stacked, it.height, it.maxCombo)
      : `${I18N[store.lang].camp_sub(it.cleared)} • ⭐${it.stars}`;

    const rankEl = document.createElement('div');
    rankEl.className = 'lb-rank';
    rankEl.textContent = `#${idx + 1}`;

    const avatarEl = document.createElement('div');
    avatarEl.className = 'lb-avatar';
    avatarEl.style.background = AVATAR_PALETTE[it.colorIdx] || '#00E5FF';
    avatarEl.textContent = (it.name[0] || 'P').toUpperCase();

    const infoEl = document.createElement('div');
    infoEl.className = 'lb-info';
    const nameEl = document.createElement('div');
    nameEl.className = 'lb-name';
    nameEl.textContent = it.name;
    const subEl = document.createElement('div');
    subEl.className = 'lb-sub';
    subEl.textContent = sub;
    infoEl.append(nameEl, subEl);

    const scoreEl = document.createElement('div');
    scoreEl.className = 'lb-score';
    scoreEl.textContent = String(it.score);

    row.append(rankEl, avatarEl, infoEl, scoreEl);
    list.appendChild(row);
  });
}

// GAME LOOP & STATE
const canvas = document.getElementById('game-canvas');
const ctx = canvas.getContext('2d');
let cw = 390, ch = 780, pxPerUnit = 40, centerX = 195, baseScreenY = 500;

const game = {
  mode: 'CAMPAIGN',
  cfg: LEVELS[0],
  phase: 'IDLE',
  prePause: 'AIMING',
  queue: [],
  active: null,
  activeX: 0, targetX: 0, activeY: 5.6, activeAngle: 0, targetAngle: 0,
  score: 0, combo: 0, maxCombo: 0, stacked: 0, total: 0,
  holdRem: 3, lastTick: -1, camY: 2.6, shake: 0, settleCd: 0, lastDropMs: 0,
  wave: 1, time: 0, particles: [], floats: [], streaks: [], done: false
};

for (let i = 0; i < 14; i++) {
  game.streaks.push({ x: (Math.random() - 0.5) * 12, y: Math.random() * 11 - 1, len: 1 + Math.random() * 1.6, spd: 4 + Math.random() * 4, a: 0.25 + Math.random() * 0.4 });
}

physics.onCollision = (ev) => {
  if (ev.speed > 1.35) {
    const heavy = SHAPE_DEFS[ev.a.kind].heavy || SHAPE_DEFS[ev.b.kind].heavy;
    const bouncy = SHAPE_DEFS[ev.a.kind].bouncy || SHAPE_DEFS[ev.b.kind].bouncy;
    sfx.impact(ev.speed, heavy, bouncy);
    if (ev.speed > 4.2) { haptic(heavy ? 'heavy' : 'medium'); game.shake = Math.max(game.shake, Math.min(0.32, (ev.speed - 3.5) * 0.045)); }
    const col = SHAPE_DEFS[!ev.a.isPlatform ? ev.a.kind : ev.b.kind].c1;
    spawnParticles(ev.p.x, ev.p.y, col, Math.min(12, Math.max(4, Math.floor(ev.speed * 1.6))));
  }
  if (ev.first && game.phase !== 'OVER' && game.phase !== 'CLEAR') {
    const b = (!ev.a.isPlatform && !ev.a.isStatic && ev.a.hasLanded) ? ev.a : ((!ev.b.isPlatform && !ev.b.isStatic && ev.b.hasLanded) ? ev.b : null);
    if (b) {
      const fast = (Date.now() - game.lastDropMs) < 2800;
      const precise = Math.abs(b.x - physics.platform.x) < 0.65;
      game.combo += 1; game.maxCombo = Math.max(game.maxCombo, game.combo);
      const earned = Math.round((SHAPE_DEFS[b.kind].pts + (precise ? 60 : 0) + (fast ? 50 : 0)) * (1 + Math.min(6, game.combo - 1) * 0.18));
      game.score += earned; game.stacked += 1;
      const lbl = (precise && game.combo >= 3) ? I18N[store.lang].perfect_fmt(earned) : precise ? I18N[store.lang].centered_fmt(earned) : (game.combo >= 2 ? `+${earned} ×${game.combo}` : `+${earned}`);
      game.floats.push({ text: lbl, x: Math.max(-3, Math.min(3, b.x)), y: b.y + 0.85, color: precise ? '#FFC93C' : game.combo >= 3 ? '#2CEAA3' : '#00E5FF', life: 1.05, max: 1.05 });
      if (game.combo >= 2) sfx.combo(game.combo);
    }
  }
};

physics.onFell = (b) => {
  if (game.phase !== 'OVER' && game.phase !== 'CLEAR') triggerGameOver(b.x, b.y);
};

function resizeCanvas() {
  const dpr = Math.min(2, window.devicePixelRatio || 1);
  cw = canvas.clientWidth || window.innerWidth;
  ch = canvas.clientHeight || window.innerHeight;
  canvas.width = Math.round(cw * dpr);
  canvas.height = Math.round(ch * dpr);
  ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
  pxPerUnit = Math.min(cw / 9.6, ch / 12.2);
  centerX = cw * 0.5;
  baseScreenY = ch * 0.64;
}

window.addEventListener('resize', () => { if (currentScreen === 'game') resizeCanvas(); });

function startLevel(num) {
  const cfg = LEVELS.find(l => l.number === num) || LEVELS[0];
  game.mode = 'CAMPAIGN'; game.cfg = cfg; game.queue = [...cfg.shapes]; game.total = cfg.shapes.length;
  resetGameWorld();
  showScreen('game');
  pullNext();
}

function startEndless() {
  game.mode = 'ENDLESS'; game.cfg = { number: 0, width: 5.2, mode: 'STATIC', hold: 0 };
  game.queue = [0, 1, 2, 3].map(nextEndlessShape); game.total = 0; game.wave = 1;
  resetGameWorld();
  showScreen('game');
  pullNext();
}

function resetGameWorld() {
  physics.reset(game.cfg);
  game.score = 0; game.combo = 0; game.maxCombo = 0; game.stacked = 0;
  game.activeX = 0; game.targetX = 0; game.activeAngle = 0; game.targetAngle = 0;
  game.camY = 2.6; game.shake = 0; game.particles = []; game.floats = []; game.done = false;
  document.getElementById('overlay-modal').classList.add('hidden');
  document.getElementById('hold-overlay').classList.add('hidden');
  updateHud();
}

function pullNext() {
  game.active = game.queue.shift() || null;
  if (game.mode === 'ENDLESS') {
    while (game.queue.length < 4) game.queue.push(nextEndlessShape(game.stacked + game.queue.length + 1));
    const nw = Math.floor(game.stacked / 5) + 1;
    if (nw !== game.wave) {
      game.wave = nw;
      game.floats.push({ text: I18N[store.lang].wave_pop(nw), x: 0, y: physics.highestY() + 2.2, color: '#FFC93C', life: 1.2, max: 1.2 });
      sfx.combo(nw + 1);
    }
    physics.windStr = nw < 2 ? 0 : Math.min(4.8, (nw - 1) * 0.85);
    physics.windInt = Math.max(2.8, 5.0 - nw * 0.25);
    if (nw >= 4 && physics.mode === 'STATIC') { physics.mode = 'SWAYING'; physics.swayAmp = 1.2; physics.swaySpd = 0.9; }
    else if (nw >= 6) { physics.swayAmp = Math.min(1.9, 1.2 + (nw - 4) * 0.14); physics.swaySpd = Math.min(1.45, 0.9 + (nw - 4) * 0.08); }
  }
  if (game.active) {
    game.activeY = Math.max(5.6, physics.highestY() + 3.1);
    game.activeX = 0; game.targetX = 0; game.activeAngle = 0; game.targetAngle = 0;
    game.phase = 'AIMING';
  } else {
    game.phase = 'HOLD';
    game.holdRem = game.cfg.hold;
    game.lastTick = Math.ceil(game.holdRem) + 1;
  }
  updateHud();
}

function dropActive() {
  if (game.phase !== 'AIMING' || !game.active) return;
  const sy = Math.max(game.activeY, physics.highestY() + 2.4);
  physics.spawn(game.active, game.activeX, sy, game.activeAngle);
  game.lastDropMs = Date.now();
  spawnParticles(game.activeX, sy - 0.2, SHAPE_DEFS[game.active].c1, 5);
  game.active = null;
  game.phase = 'SETTLING';
  game.settleCd = 0.45;
  sfx.drop(); haptic('light');
  updateHud();
}

function rotateActive(deg) {
  if (game.phase !== 'AIMING' || !game.active) return;
  game.targetAngle += (deg * Math.PI) / 180;
  sfx.rotate(); haptic('light');
}

function togglePause() {
  if (game.phase === 'PAUSED') {
    game.phase = game.prePause;
    document.getElementById('overlay-modal').classList.add('hidden');
  } else if (game.phase === 'AIMING' || game.phase === 'SETTLING' || game.phase === 'HOLD') {
    game.prePause = game.phase;
    game.phase = 'PAUSED';
    openOverlay({ title: t('title_paused'), buttons: [
      { label: t('btn_resume'), cls: 'primary-btn cyan', onClick: togglePause },
      { label: t('btn_retry'), cls: 'secondary-btn', onClick: () => game.mode === 'ENDLESS' ? startEndless() : startLevel(game.cfg.number) },
      { label: t('btn_home'), cls: 'secondary-btn', onClick: () => showScreen('home') }
    ]});
  }
}

function triggerLevelClear() {
  if (game.done) return; game.done = true; game.phase = 'CLEAR';
  const heightCm = Math.max(0, Math.round(physics.highestY() * 25));
  game.score += heightCm * 2 + 250;
  const stars = game.score >= game.cfg.s3 ? 3 : game.score >= game.cfg.s2 ? 2 : 1;
  const prev = store.progress[game.cfg.number] || { unlocked: true, stars: 0, best: 0 };
  const isNew = game.score > (prev.best || 0);
  store.progress[game.cfg.number] = { unlocked: true, stars: Math.max(stars, prev.stars || 0), best: Math.max(game.score, prev.best || 0) };
  if (game.cfg.number < LEVELS.length) {
    store.progress[game.cfg.number + 1] = store.progress[game.cfg.number + 1] || { unlocked: true, stars: 0, best: 0 };
    store.progress[game.cfg.number + 1].unlocked = true;
  }
  store.campaignScores.push({ name: store.playerName, colorIdx: store.colorIdx, lvl: game.cfg.number, score: game.score, stars });
  saveStore();
  sfx.win(); haptic('heavy');
  openOverlay({
    title: t('title_clear'), score: game.score, stars, isNew, heightCm,
    buttons: [
      { label: t('btn_next'), cls: 'primary-btn cyan', onClick: () => game.cfg.number < LEVELS.length ? startLevel(game.cfg.number + 1) : startEndless() },
      { label: t('btn_retry'), cls: 'secondary-btn', onClick: () => startLevel(game.cfg.number) },
      { label: t('btn_home'), cls: 'secondary-btn', onClick: () => showScreen('home') }
    ]
  });
}

function triggerGameOver(fx, fy) {
  if (game.done) return; game.done = true; game.phase = 'OVER'; game.active = null;
  game.shake = 0.45;
  spawnParticles(fx, Math.max(-2.6, fy), '#FF4B6E', 18);
  sfx.fail(); haptic('heavy');
  const heightCm = Math.max(0, Math.round(physics.highestY() * 25));
  let isNew = false;
  if (game.mode === 'ENDLESS' && game.score > 0) {
    const prevBest = store.endlessScores.length ? Math.max(...store.endlessScores.map(s => s.score)) : 0;
    isNew = game.score > prevBest;
    store.endlessScores.push({ name: store.playerName, colorIdx: store.colorIdx, score: game.score, stacked: game.stacked, height: heightCm, maxCombo: Math.max(1, game.maxCombo) });
    saveStore();
  }
  openOverlay({
    title: game.mode === 'ENDLESS' ? t('title_endless_over') : t('title_over'), score: game.score, isNew, heightCm,
    buttons: [
      { label: t('btn_retry'), cls: 'primary-btn cyan', onClick: () => game.mode === 'ENDLESS' ? startEndless() : startLevel(game.cfg.number) },
      { label: t('btn_leaderboard'), cls: 'secondary-btn amber', onClick: () => showScreen('leaderboard') },
      { label: t('btn_home'), cls: 'secondary-btn', onClick: () => showScreen('home') }
    ]
  });
}

function openOverlay({ title, score, stars, isNew, heightCm, buttons }) {
  document.getElementById('overlay-modal').classList.remove('hidden');
  document.getElementById('overlay-title').textContent = title;
  document.getElementById('overlay-record').classList.toggle('hidden', !isNew);
  const stEl = document.getElementById('overlay-stars');
  if (stars) { stEl.classList.remove('hidden'); stEl.textContent = '★'.repeat(stars) + '☆'.repeat(3 - stars); }
  else stEl.classList.add('hidden');
  const scEl = document.getElementById('overlay-score');
  if (score !== undefined) { scEl.classList.remove('hidden'); scEl.textContent = score; }
  else scEl.classList.add('hidden');
  const stats = document.getElementById('overlay-stats');
  if (heightCm !== undefined) {
    stats.classList.remove('hidden');
    document.getElementById('ov-stacked').textContent = game.stacked;
    document.getElementById('ov-combo').textContent = `×${Math.max(1, game.maxCombo)}`;
    document.getElementById('ov-height').textContent = `${heightCm}cm`;
  } else stats.classList.add('hidden');
  const box = document.getElementById('overlay-buttons');
  box.innerHTML = '';
  buttons.forEach(b => {
    const el = document.createElement('button');
    el.type = 'button'; el.className = b.cls; el.textContent = b.label; el.onclick = b.onClick;
    box.appendChild(el);
  });
}

function spawnParticles(x, y, color, count) {
  for (let i = 0; i < count; i++) {
    const a = Math.random() * Math.PI * 2, spd = 1.2 + Math.random() * 3.8, life = 0.35 + Math.random() * 0.35;
    game.particles.push({ x, y, vx: Math.cos(a) * spd, vy: Math.sin(a) * spd + 1.2, s: 0.08 + Math.random() * 0.09, color, life, max: life });
  }
  if (game.particles.length > 80) game.particles = game.particles.slice(-80);
}

function updateHud() {
  document.getElementById('hud-score').textContent = game.score;
  document.getElementById('hud-mode-badge').textContent = game.mode === 'ENDLESS' ? I18N[store.lang].wave_fmt(game.wave) : I18N[store.lang].lvl_fmt(game.cfg.number);
  const cb = document.getElementById('hud-combo-badge');
  cb.classList.toggle('hidden', game.combo < 2);
  cb.textContent = `×${game.combo}`;
  document.getElementById('hud-progress-badge').textContent = game.mode === 'CAMPAIGN' ? `${game.stacked}/${game.total}` : `${Math.max(0, Math.round(physics.highestY() * 25))}cm`;
  document.getElementById('btn-drop').disabled = game.phase !== 'AIMING';
  document.getElementById('drag-hint').classList.toggle('hidden', !(game.phase === 'AIMING' && game.stacked === 0));
  document.getElementById('btn-sound').textContent = store.sound ? '🔊' : '🔇';

  const wb = document.getElementById('hud-wind-badge');
  if (Math.abs(physics.wind) > 0.25) {
    wb.classList.remove('hidden');
    wb.textContent = `💨 ${physics.wind > 0 ? '→' : '←'} ${(Math.abs(physics.wind)).toFixed(1)}`;
  } else wb.classList.add('hidden');

  const nextSlice = game.queue.slice(0, 3);
  const queueKey = nextSlice.join(',');
  if (queueKey !== game.lastQueueKey) {
    game.lastQueueKey = queueKey;
    const nextBox = document.getElementById('hud-next-icons');
    nextBox.innerHTML = '';
    nextSlice.forEach(k => {
      const mc = document.createElement('canvas'); mc.width = 24; mc.height = 24;
      const mx = mc.getContext('2d');
      const d = SHAPE_DEFS[k];
      const sc = 16 / Math.max(d.w, d.h);
      drawShape(mx, k, 12, 12, 0, sc, d.w, d.h, getLocalVerts(k), false, 0);
      nextBox.appendChild(mc);
    });
  }
}

function drawShape(c, kind, sx, sy, angleRad, ppu, w, h, verts, ghost, flash) {
  const d = SHAPE_DEFS[kind];
  c.save();
  c.translate(sx, sy);
  c.rotate(-angleRad);
  if (d.circle) {
    const r = w * 0.5 * ppu;
    const g = c.createRadialGradient(-r * 0.3, -r * 0.3, r * 0.1, 0, 0, r * 1.3);
    g.addColorStop(0, '#ffffffcc'); g.addColorStop(0.35, d.c1); g.addColorStop(1, d.c2);
    c.beginPath(); c.arc(0, 0, r, 0, Math.PI * 2); c.fillStyle = g; c.fill();
    c.strokeStyle = ghost ? '#fff' : 'rgba(255,255,255,0.45)'; c.lineWidth = 2.5; c.stroke();
    c.restore(); return;
  }
  c.beginPath();
  verts.forEach((v, i) => {
    const px = v.x * ppu, py = -v.y * ppu;
    if (i === 0) c.moveTo(px, py); else c.lineTo(px, py);
  });
  c.closePath();
  const g = c.createLinearGradient(0, -h * 0.5 * ppu, 0, h * 0.5 * ppu);
  g.addColorStop(0, d.c1); g.addColorStop(1, d.c2);
  c.fillStyle = g; c.fill();
  c.strokeStyle = ghost ? '#ffffff' : 'rgba(255,255,255,0.48)'; c.lineWidth = ghost ? 2.8 : 2.2; c.lineJoin = 'round'; c.stroke();
  if (d.heavy) {
    c.beginPath(); c.arc(0, 0, Math.max(4, ppu * 0.16), 0, Math.PI * 2);
    c.strokeStyle = 'rgba(255,255,255,0.5)'; c.lineWidth = 2; c.stroke();
  }
  if (flash > 0.04) {
    c.fillStyle = `rgba(255,255,255,${flash * 0.45})`; c.fill();
  }
  c.restore();
}

function renderCanvas() {
  const toS = (wx, wy) => ({
    x: centerX + wx * pxPerUnit + (game.shake > 0.01 ? Math.sin(game.time * 90) * game.shake * pxPerUnit * 0.35 : 0),
    y: baseScreenY - (wy - game.camY) * pxPerUnit + (game.shake > 0.01 ? Math.cos(game.time * 75) * game.shake * pxPerUnit * 0.25 : 0)
  });

  // Sky
  const bg = ctx.createLinearGradient(0, 0, 0, ch);
  bg.addColorStop(0, '#0A0F21'); bg.addColorStop(0.55, '#101936'); bg.addColorStop(1, '#19244D');
  ctx.fillStyle = bg; ctx.fillRect(0, 0, cw, ch);

  const glow = toS(0, 1.2);
  const rg = ctx.createRadialGradient(glow.x, glow.y, 10, glow.x, glow.y, cw * 0.85);
  rg.addColorStop(0, game.phase === 'HOLD' ? 'rgba(44,234,163,0.24)' : 'rgba(0,229,255,0.13)');
  rg.addColorStop(1, 'transparent');
  ctx.fillStyle = rg; ctx.fillRect(0, 0, cw, ch);

  // Wind streaks
  if (Math.abs(physics.wind) > 0.25) {
    ctx.strokeStyle = `rgba(0,229,255,${Math.min(0.65, Math.abs(physics.wind) * 0.14)})`;
    ctx.lineWidth = 2.5;
    game.streaks.forEach(s => {
      const p = toS(s.x, s.y + game.camY - 2.6);
      ctx.beginPath(); ctx.moveTo(p.x, p.y); ctx.lineTo(p.x + s.len * pxPerUnit * (physics.wind >= 0 ? 1 : -1), p.y); ctx.stroke();
    });
  }

  // Abyss danger line
  const ab = toS(0, -2.5);
  ctx.save(); ctx.setLineDash([12, 8]); ctx.strokeStyle = 'rgba(255,75,110,0.45)'; ctx.lineWidth = 2;
  ctx.beginPath(); ctx.moveTo(0, ab.y); ctx.lineTo(cw, ab.y); ctx.stroke(); ctx.restore();

  // Drop guide
  if (game.active && game.phase === 'AIMING') {
    const landY = physics.landingY(game.activeX, game.active, game.activeAngle);
    const p1 = toS(game.activeX, game.activeY), p2 = toS(game.activeX, landY);
    ctx.save(); ctx.setLineDash([10, 8]); ctx.strokeStyle = SHAPE_DEFS[game.active].c1; ctx.globalAlpha = 0.6; ctx.lineWidth = 2.5;
    ctx.beginPath(); ctx.moveTo(p1.x, p1.y); ctx.lineTo(p2.x, p2.y); ctx.stroke(); ctx.restore();
    ctx.beginPath(); ctx.arc(p2.x, p2.y, pxPerUnit * 0.12, 0, Math.PI * 2);
    ctx.fillStyle = SHAPE_DEFS[game.active].c1; ctx.fill();
    drawShape(ctx, game.active, p1.x, p1.y, game.activeAngle, pxPerUnit, SHAPE_DEFS[game.active].w, SHAPE_DEFS[game.active].h, getLocalVerts(game.active), true, 0);
  }

  // Pedestal base / seesaw fulcrum
  const pc = toS(physics.platform.x, physics.platform.y);
  if (physics.mode === 'SEESAW' || physics.mode === 'SEESAW_WIND') {
    ctx.beginPath();
    ctx.moveTo(pc.x, pc.y + pxPerUnit * 0.14);
    ctx.lineTo(pc.x - pxPerUnit * 0.62, pc.y + pxPerUnit * 1.1);
    ctx.lineTo(pc.x + pxPerUnit * 0.62, pc.y + pxPerUnit * 1.1);
    ctx.closePath(); ctx.fillStyle = 'rgba(0,229,255,0.55)'; ctx.fill();
    ctx.beginPath(); ctx.arc(pc.x, pc.y + pxPerUnit * 0.16, pxPerUnit * 0.12, 0, Math.PI * 2); ctx.fillStyle = '#FFC93C'; ctx.fill();
  } else {
    const colW = Math.max(30, physics.platW * 0.25 * pxPerUnit);
    const cg = ctx.createLinearGradient(0, pc.y, 0, ch);
    cg.addColorStop(0, '#1E3A6E'); cg.addColorStop(1, 'transparent');
    ctx.fillStyle = cg; ctx.fillRect(pc.x - colW * 0.5, pc.y + pxPerUnit * 0.16, colW, ch - pc.y);
  }

  // Bodies
  for (const b of physics.bodies) {
    if (b.fallen) continue;
    const p = toS(b.x, b.y);
    if (b.isPlatform) {
      ctx.save(); ctx.translate(p.x, p.y); ctx.rotate(-b.angle);
      const w = b.w * pxPerUnit, h = b.h * pxPerUnit;
      const gCol = game.phase === 'HOLD' ? '#2CEAA3' : '#00E5FF';
      ctx.fillStyle = '#1E3A6E'; ctx.strokeStyle = gCol; ctx.lineWidth = 2.4;
      const x = -w * 0.5, y = -h * 0.5, r = Math.min(h * 0.36, w * 0.5, h * 0.5);
      ctx.beginPath();
      if (typeof ctx.roundRect === 'function') {
        ctx.roundRect(x, y, w, h, r);
      } else {
        ctx.moveTo(x + r, y);
        ctx.lineTo(x + w - r, y);
        ctx.quadraticCurveTo(x + w, y, x + w, y + r);
        ctx.lineTo(x + w, y + h - r);
        ctx.quadraticCurveTo(x + w, y + h, x + w - r, y + h);
        ctx.lineTo(x + r, y + h);
        ctx.quadraticCurveTo(x, y + h, x, y + h - r);
        ctx.lineTo(x, y + r);
        ctx.quadraticCurveTo(x, y, x + r, y);
        ctx.closePath();
      }
      ctx.fill(); ctx.stroke();
      ctx.fillStyle = gCol; ctx.fillRect(-w * 0.48, -h * 0.46, w * 0.96, h * 0.28);
      ctx.restore();
    } else {
      drawShape(ctx, b.kind, p.x, p.y, b.angle, pxPerUnit, b.w, b.h, b.verts, false, b.flash);
    }
  }

  // Particles
  for (const pt of game.particles) {
    const p = toS(pt.x, pt.y), a = Math.max(0, pt.life / pt.max);
    ctx.globalAlpha = a; ctx.fillStyle = pt.color;
    ctx.beginPath(); ctx.arc(p.x, p.y, pt.s * pxPerUnit * (0.4 + 0.6 * a), 0, Math.PI * 2); ctx.fill();
  }
  ctx.globalAlpha = 1;

  // Floating popups
  ctx.textAlign = 'center';
  ctx.font = `800 ${Math.max(18, Math.round(pxPerUnit * 0.44))}px Vazirmatn, Fredoka, sans-serif`;
  for (const f of game.floats) {
    const p = toS(f.x, f.y), a = Math.max(0, f.life / f.max);
    ctx.globalAlpha = a;
    ctx.lineWidth = 5; ctx.strokeStyle = '#0A0F21'; ctx.strokeText(f.text, p.x, p.y);
    ctx.fillStyle = f.color; ctx.fillText(f.text, p.x, p.y);
  }
  ctx.globalAlpha = 1;
}

let lastFrame = performance.now();
function loop(now) {
  const dt = Math.min(0.04, (now - lastFrame) / 1000);
  lastFrame = now;
  if (currentScreen === 'game') {
    game.time += dt;
    if (game.phase !== 'PAUSED') {
      game.activeX += (game.targetX - game.activeX) * Math.min(1, dt * 18);
      game.activeAngle += (game.targetAngle - game.activeAngle) * Math.min(1, dt * 16);
      if (game.phase !== 'CLEAR') physics.step(dt);
      if (game.phase === 'SETTLING') {
        game.settleCd -= dt;
        if (!physics.hasFalling() && (game.settleCd <= 0 || (physics.isStable() && game.settleCd <= 0.2))) pullNext();
      } else if (game.phase === 'AIMING') {
        game.activeY += (Math.max(5.6, physics.highestY() + 3.1) - game.activeY) * Math.min(1, dt * 5);
      } else if (game.phase === 'HOLD') {
        game.holdRem = Math.max(0, game.holdRem - dt);
        const holdEl = document.getElementById('hold-overlay');
        holdEl.classList.remove('hidden');
        document.getElementById('hold-seconds').textContent = game.holdRem.toFixed(1);
        const ratio = game.holdRem / Math.max(0.1, game.cfg.hold);
        document.getElementById('hold-progress-circle').setAttribute('stroke-dashoffset', String(326.7 * (1 - ratio)));
        const tick = Math.floor(game.holdRem) + 1;
        if (tick !== game.lastTick && game.holdRem > 0 && tick <= 3) { game.lastTick = tick; sfx.tick(tick === 1); }
        if (game.holdRem <= 0) { holdEl.classList.add('hidden'); triggerLevelClear(); }
      }
      game.camY += (Math.max(2.6, physics.highestY() * 0.65 + 2.2) - game.camY) * Math.min(1, dt * 3.2);
      game.shake = Math.max(0, game.shake - dt * 1.4);
      game.particles = game.particles.filter(p => { p.life -= dt; p.x += p.vx * dt; p.y += p.vy * dt; p.vy -= 9.2 * dt; return p.life > 0; });
      game.floats = game.floats.filter(f => { f.life -= dt; f.y += dt * 1.1; return f.life > 0; });
      if (Math.abs(physics.wind) > 0.25) {
        const dir = physics.wind >= 0 ? 1 : -1;
        game.streaks.forEach(s => { s.x += dir * (s.spd + Math.abs(physics.wind) * 1.8) * dt; if (s.x > 7.5) s.x = -7.5; if (s.x < -7.5) s.x = 7.5; });
      }
      updateHud();
    }
    renderCanvas();
  }
  requestAnimationFrame(loop);
}

// Smooth Pointer Drag Aiming
let dragging = false;
canvas.addEventListener('pointerdown', (e) => {
  if (game.phase !== 'AIMING') return;
  dragging = true;
  sfx.ensure();
  const rect = canvas.getBoundingClientRect();
  game.targetX = Math.max(-3.9, Math.min(3.9, (e.clientX - rect.left - centerX) / pxPerUnit));
});
window.addEventListener('pointermove', (e) => {
  if (!dragging || game.phase !== 'AIMING') return;
  const rect = canvas.getBoundingClientRect();
  game.targetX = Math.max(-3.9, Math.min(3.9, (e.clientX - rect.left - centerX) / pxPerUnit));
});
window.addEventListener('pointerup', () => {
  if (!dragging) return;
  dragging = false;
  if (store.autoDrop && game.phase === 'AIMING') dropActive();
});

// Settings Modal
function openSettings() {
  document.getElementById('settings-modal').classList.remove('hidden');
  document.getElementById('input-player-name').value = store.playerName;
  document.getElementById('toggle-sound').checked = store.sound;
  document.getElementById('toggle-haptics').checked = store.haptics;
  document.getElementById('toggle-auto-drop').checked = store.autoDrop;
  const sw = document.getElementById('avatar-swatches'); sw.innerHTML = '';
  AVATAR_PALETTE.forEach((col, idx) => {
    const el = document.createElement('button');
    el.type = 'button'; el.className = `swatch${idx === store.colorIdx ? ' active' : ''}`;
    el.style.background = col;
    el.onclick = () => { store.colorIdx = idx; openSettings(); };
    sw.appendChild(el);
  });
}
function closeSettings() { document.getElementById('settings-modal').classList.add('hidden'); }

// Wire buttons
document.getElementById('btn-play').onclick = () => startLevel(getNextLevelNum());
document.getElementById('btn-endless').onclick = () => startEndless();
document.getElementById('btn-levels').onclick = () => showScreen('levels');
document.getElementById('btn-leaderboard').onclick = () => showScreen('leaderboard');
document.getElementById('btn-open-settings').onclick = openSettings;
document.getElementById('btn-player-chip').onclick = openSettings;
document.getElementById('btn-add-player').onclick = openSettings;
document.getElementById('btn-close-settings').onclick = closeSettings;
document.getElementById('btn-pause').onclick = togglePause;
document.getElementById('btn-drop').onclick = dropActive;
document.getElementById('btn-rotate-left').onclick = () => rotateActive(15);
document.getElementById('btn-rotate-right').onclick = () => rotateActive(-15);
document.getElementById('btn-sound').onclick = () => { store.sound = !store.sound; sfx.enabled = store.sound; saveStore(); updateHud(); };
document.getElementById('btn-lang-toggle').onclick = () => { store.lang = store.lang === 'fa' ? 'en' : 'fa'; saveStore(); applyI18n(); };
document.getElementById('tab-endless').onclick = (e) => { lbTab = 'endless'; e.target.classList.add('active'); document.getElementById('tab-campaign').classList.remove('active'); renderLeaderboard(); };
document.getElementById('tab-campaign').onclick = (e) => { lbTab = 'campaign'; e.target.classList.add('active'); document.getElementById('tab-endless').classList.remove('active'); renderLeaderboard(); };
document.querySelectorAll('[data-nav]').forEach(b => b.onclick = () => showScreen(b.dataset.nav));
document.querySelectorAll('[data-lang]').forEach(b => b.onclick = () => { store.lang = b.dataset.lang; saveStore(); applyI18n(); });
document.getElementById('btn-save-settings').onclick = () => {
  const n = document.getElementById('input-player-name').value.trim().slice(0, 18);
  store.playerName = n || t('default_player');
  store.sound = document.getElementById('toggle-sound').checked;
  store.haptics = document.getElementById('toggle-haptics').checked;
  store.autoDrop = document.getElementById('toggle-auto-drop').checked;
  sfx.enabled = store.sound;
  saveStore();
  applyI18n();
  closeSettings();
};
document.getElementById('btn-clear-scores').onclick = () => {
  store.endlessScores = []; store.campaignScores = []; saveStore();
  if (currentScreen === 'leaderboard') renderLeaderboard();
  refreshHome();
};

applyI18n();
resizeCanvas();
requestAnimationFrame(loop);
