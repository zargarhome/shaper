// Shaper Eitaa Mini App — 2D Rigid-Body Physics Engine, Levels & Procedural Web Audio

const AVATAR_PALETTE = ['#00E5FF', '#FF5E62', '#FFC93C', '#2CEAA3', '#A855F7', '#FF4D94'];

const SHAPE_DEFS = {
  SQUARE:     { w: 1.15, h: 1.15, density: 1.0,  friction: 0.62, rest: 0.08, c1: '#FF5E62', c2: '#C9343C', pts: 100 },
  RECT_WIDE:  { w: 2.6,  h: 0.56, density: 0.78, friction: 0.68, rest: 0.06, c1: '#00E5FF', c2: '#00A3C4', pts: 130 },
  RECT_TALL:  { w: 0.74, h: 1.95, density: 0.95, friction: 0.60, rest: 0.07, c1: '#38BDF8', c2: '#0284C7', pts: 150 },
  TRIANGLE:   { w: 1.38, h: 1.22, density: 0.92, friction: 0.56, rest: 0.08, c1: '#2CEAA3', c2: '#119F6D', pts: 160 },
  HEXAGON:    { w: 1.32, h: 1.16, density: 1.15, friction: 0.50, rest: 0.10, c1: '#A855F7', c2: '#6B21A8', pts: 175 },
  DIAMOND:    { w: 1.18, h: 1.18, density: 1.05, friction: 0.58, rest: 0.09, c1: '#FF4D94', c2: '#B81E61', pts: 185 },
  HEAVY_GOLD: { w: 1.16, h: 1.02, density: 2.65, friction: 0.74, rest: 0.03, c1: '#FFC93C', c2: '#D9900B', pts: 220, heavy: true },
  BOUNCY_PAD: { w: 1.48, h: 0.70, density: 0.85, friction: 0.88, rest: 0.56, c1: '#FF4D94', c2: '#B81E61', pts: 170, bouncy: true },
  ORB:        { w: 1.06, h: 1.06, density: 1.75, friction: 0.34, rest: 0.24, c1: '#FFC93C', c2: '#C9343C', pts: 240, circle: true }
};

function getLocalVerts(kind) {
  const d = SHAPE_DEFS[kind];
  const hw = d.w * 0.5, hh = d.h * 0.5;
  if (kind === 'TRIANGLE') {
    return [{ x: -hw, y: -hh * 0.72 }, { x: hw, y: -hh * 0.72 }, { x: 0, y: hh * 1.18 }];
  }
  if (kind === 'HEXAGON') {
    return Array.from({ length: 6 }, (_, i) => {
      const a = (i * Math.PI) / 3;
      return { x: Math.cos(a) * hw, y: Math.sin(a) * hh * 1.02 };
    });
  }
  if (kind === 'DIAMOND') {
    return [{ x: 0, y: -hh * 1.06 }, { x: hw * 1.06, y: 0 }, { x: 0, y: hh * 1.06 }, { x: -hw * 1.06, y: 0 }];
  }
  if (d.circle) return [];
  return [{ x: -hw, y: -hh }, { x: hw, y: -hh }, { x: hw, y: hh }, { x: -hw, y: hh }];
}

const LEVELS = [
  { number: 1,  fa: 'اولین تعادل',    en: 'First Balance',  width: 5.6, mode: 'STATIC',      hold: 2.5, s2: 650,  s3: 950,  shapes: ['RECT_WIDE','SQUARE','SQUARE','RECT_WIDE','TRIANGLE'] },
  { number: 2,  fa: 'ستون‌های دوقلو',  en: 'Twin Pillars',   width: 5.2, mode: 'STATIC',      hold: 2.8, s2: 900,  s3: 1300, shapes: ['RECT_TALL','RECT_TALL','RECT_WIDE','SQUARE','HEXAGON','TRIANGLE'] },
  { number: 3,  fa: 'وزنه طلایی',      en: 'Golden Weight',  width: 5.0, mode: 'STATIC',      hold: 3.0, s2: 1100, s3: 1550, shapes: ['RECT_WIDE','HEAVY_GOLD','SQUARE','RECT_TALL','HEAVY_GOLD','TRIANGLE'] },
  { number: 4,  fa: 'الاکلنگ',         en: 'The Seesaw',     width: 5.6, mode: 'SEESAW',      hold: 3.0, s2: 1150, s3: 1650, stiff: 3.8, shapes: ['SQUARE','SQUARE','RECT_WIDE','HEXAGON','HEAVY_GOLD','TRIANGLE'] },
  { number: 5,  fa: 'دره نسیم',        en: 'Breeze Valley',  width: 5.0, mode: 'STATIC',      hold: 3.0, s2: 1350, s3: 1850, wind: 2.6, windInt: 4.6, shapes: ['RECT_WIDE','SQUARE','RECT_TALL','RECT_WIDE','HEXAGON','SQUARE','TRIANGLE'] },
  { number: 6,  fa: 'لبه باریک',       en: 'Narrow Ledge',   width: 3.6, mode: 'STATIC',      hold: 3.0, s2: 1400, s3: 1950, shapes: ['HEAVY_GOLD','RECT_WIDE','RECT_TALL','RECT_TALL','SQUARE','DIAMOND','TRIANGLE'] },
  { number: 7,  fa: 'لاستیک و جواهر',  en: 'Rubber & Gems',  width: 4.8, mode: 'STATIC',      hold: 3.0, s2: 1550, s3: 2150, shapes: ['BOUNCY_PAD','HEXAGON','RECT_WIDE','BOUNCY_PAD','HEXAGON','SQUARE','DIAMOND','TRIANGLE'] },
  { number: 8,  fa: 'سکوی متحرک',      en: 'Swaying Stage',  width: 4.6, mode: 'SWAYING',     hold: 3.2, s2: 1650, s3: 2300, swayAmp: 1.45, swaySpd: 1.05, shapes: ['RECT_WIDE','SQUARE','HEAVY_GOLD','RECT_WIDE','RECT_TALL','HEXAGON','DIAMOND','TRIANGLE'] },
  { number: 9,  fa: 'الاکلنگ سنگین',   en: 'Heavy Seesaw',   width: 5.4, mode: 'SEESAW',      hold: 3.2, s2: 1900, s3: 2600, stiff: 3.2, shapes: ['HEAVY_GOLD','HEAVY_GOLD','RECT_WIDE','RECT_TALL','RECT_TALL','HEXAGON','BOUNCY_PAD','DIAMOND','TRIANGLE'] },
  { number: 10, fa: 'تندباد',          en: 'Gale Force',     width: 4.3, mode: 'SWAYING',     hold: 3.4, s2: 2050, s3: 2850, swayAmp: 1.6, swaySpd: 1.25, wind: 4.1, windInt: 3.8, shapes: ['HEAVY_GOLD','RECT_WIDE','SQUARE','RECT_TALL','HEXAGON','RECT_WIDE','BOUNCY_PAD','DIAMOND','TRIANGLE'] },
  { number: 11, fa: 'گهواره مداری',    en: 'Orbital Cradle', width: 5.0, mode: 'STATIC',      hold: 3.4, s2: 2250, s3: 3100, shapes: ['RECT_WIDE','SQUARE','SQUARE','ORB','RECT_WIDE','HEXAGON','ORB','HEAVY_GOLD','DIAMOND','TRIANGLE'] },
  { number: 12, fa: 'ارگ بزرگ',        en: 'Grand Citadel',  width: 4.7, mode: 'SEESAW_WIND', hold: 3.8, s2: 2800, s3: 3850, stiff: 3.4, wind: 3.6, windInt: 4.2, shapes: ['HEAVY_GOLD','RECT_WIDE','RECT_TALL','RECT_TALL','RECT_WIDE','BOUNCY_PAD','HEXAGON','ORB','DIAMOND','SQUARE','HEAVY_GOLD','TRIANGLE'] }
];

function nextEndlessShape(count) {
  if (count === 0) return 'RECT_WIDE';
  if (count < 4) return ['SQUARE', 'RECT_WIDE', 'HEXAGON'][Math.floor(Math.random() * 3)];
  if (count < 8) return ['SQUARE', 'RECT_WIDE', 'RECT_TALL', 'TRIANGLE', 'HEXAGON', 'HEAVY_GOLD'][Math.floor(Math.random() * 6)];
  const r = Math.random() * 100;
  if (r < 15) return 'RECT_WIDE';
  if (r < 30) return 'SQUARE';
  if (r < 44) return 'RECT_TALL';
  if (r < 56) return 'HEXAGON';
  if (r < 68) return 'HEAVY_GOLD';
  if (r < 80) return 'TRIANGLE';
  if (r < 88) return 'BOUNCY_PAD';
  if (r < 95) return 'DIAMOND';
  return 'ORB';
}

// Vector helpers
const dot = (a, b) => a.x * b.x + a.y * b.y;
const cross = (a, b) => a.x * b.y - a.y * b.x;
const add = (a, b) => ({ x: a.x + b.x, y: a.y + b.y });
const sub = (a, b) => ({ x: a.x - b.x, y: a.y - b.y });
const mul = (a, s) => ({ x: a.x * s, y: a.y * s });
const lenSq = (a) => a.x * a.x + a.y * a.y;
const norm = (a) => {
  const l = Math.hypot(a.x, a.y);
  return l > 1e-6 ? { x: a.x / l, y: a.y / l } : { x: 0, y: 1 };
};

function polyArea(verts) {
  let sum = 0;
  for (let i = 0; i < verts.length; i++) {
    const a = verts[i], b = verts[(i + 1) % verts.length];
    sum += a.x * b.y - b.x * a.y;
  }
  return Math.abs(sum) * 0.5;
}

class PhysicsEngine {
  constructor() {
    this.bodies = [];
    this.nextId = 1;
    this.fixedDt = 1 / 120;
    this.acc = 0;
    this.gravity = -14.8;
    this.platThick = 0.44;
    this.onCollision = null;
    this.onFell = null;
  }

  reset(cfg) {
    this.bodies = [];
    this.nextId = 1;
    this.acc = 0;
    this.elapsed = 0;
    this.mode = cfg.mode || 'STATIC';
    this.platW = cfg.width || 5.2;
    this.platX = 0;
    this.platY = 0;
    this.platAngle = 0;
    this.platOmega = 0;
    this.swayAmp = cfg.swayAmp || 0;
    this.swaySpd = cfg.swaySpd || 0;
    this.stiff = cfg.stiff || 3.6;
    this.windStr = cfg.wind || 0;
    this.windInt = Math.max(2.2, cfg.windInt || 5.0);
    this.wind = 0;

    const hw = this.platW * 0.5, hh = this.platThick * 0.5;
    this.platform = {
      id: 0, kind: 'RECT_WIDE', isPlatform: true, isStatic: true,
      x: 0, y: -hh, angle: 0, vx: 0, vy: 0, omega: 0,
      w: this.platW, h: this.platThick, radius: 0,
      invMass: 0, invInertia: 0, mass: 0, friction: 0.78, rest: 0.05,
      verts: [{ x: -hw, y: -hh }, { x: hw, y: -hh }, { x: hw, y: hh }, { x: -hw, y: hh }]
    };
    this.bodies.push(this.platform);
  }

  spawn(kind, x, y, angle) {
    const d = SHAPE_DEFS[kind];
    const verts = getLocalVerts(kind);
    const radius = d.circle ? d.w * 0.5 : 0;
    const area = d.circle ? Math.PI * radius * radius : polyArea(verts);
    const mass = Math.max(0.4, area * d.density);
    const inertia = d.circle ? 0.5 * mass * radius * radius : mass * (d.w * d.w + d.h * d.h) / 10.5;
    const b = {
      id: this.nextId++, kind, isPlatform: false, isStatic: false,
      x, y, angle, vx: 0, vy: -0.6, omega: 0,
      w: d.w, h: d.h, radius, mass, invMass: 1 / mass, invInertia: 1 / inertia,
      friction: d.friction, rest: d.rest, verts,
      hasLanded: false, fallen: false, flash: 0
    };
    this.bodies.push(b);
    return b;
  }

  worldVerts(b) {
    const c = Math.cos(b.angle), s = Math.sin(b.angle);
    return b.verts.map(v => ({ x: b.x + v.x * c - v.y * s, y: b.y + v.x * s + v.y * c }));
  }

  maxY(b) {
    if (b.radius > 0) return b.y + b.radius;
    const c = Math.cos(b.angle), s = Math.sin(b.angle);
    let m = -1e9;
    for (const v of b.verts) m = Math.max(m, b.y + v.x * s + v.y * c);
    return m;
  }

  step(rawDt) {
    this.acc += Math.min(0.045, Math.max(0, rawDt));
    while (this.acc >= this.fixedDt) {
      this.fixedStep(this.fixedDt);
      this.acc -= this.fixedDt;
    }
  }

  fixedStep(dt) {
    this.elapsed += dt;
    if (this.windStr > 0.05) {
      const cyc = this.elapsed / this.windInt;
      const dirWave = Math.sin(cyc * Math.PI * 0.9);
      const pulse = Math.max(0, Math.sin(cyc * Math.PI * 2.0));
      this.wind = this.windStr * dirWave * (0.35 + 0.65 * pulse);
    } else {
      this.wind = 0;
    }

    if (this.mode === 'SWAYING' && this.swayAmp > 0.05) {
      const prev = this.platX;
      this.platX = this.swayAmp * Math.sin(this.elapsed * this.swaySpd);
      this.platform.x = this.platX;
      this.platform.vx = (this.platX - prev) / dt;
    } else {
      this.platform.vx = 0;
    }

    const isSeesaw = this.mode === 'SEESAW' || this.mode === 'SEESAW_WIND';
    let torque = 0;
    for (const b of this.bodies) {
      if (b.isStatic || b.fallen) continue;
      b.vy += this.gravity * dt;
      if (Math.abs(this.wind) > 0.05 && b.y > 0.05) {
        const area = b.h * 0.7 + b.w * 0.3;
        const sf = b.hasLanded ? 0.24 : 1.0;
        b.vx += this.wind * area * sf * b.invMass * dt;
      }
      b.vx *= b.hasLanded ? 0.9965 : 0.9985;
      b.vy *= b.hasLanded ? 0.9965 : 0.9985;
      b.omega *= b.hasLanded ? 0.985 : 0.996;
      if (isSeesaw && b.hasLanded && b.y > -0.2 && b.y < 10) {
        const rx = b.x - this.platform.x;
        if (Math.abs(rx) <= this.platW * 0.62) torque -= rx * b.mass * 2.15;
      }
      if (b.flash > 0) b.flash = Math.max(0, b.flash - dt * 4.5);
    }

    if (isSeesaw) {
      const acc = (torque - this.platAngle * this.stiff * 10 - this.platOmega * 11.5) / 14;
      this.platOmega += acc * dt;
      this.platAngle += this.platOmega * dt;
      const lim = 0.46;
      if (this.platAngle > lim) { this.platAngle = lim; if (this.platOmega > 0) this.platOmega *= -0.15; }
      if (this.platAngle < -lim) { this.platAngle = -lim; if (this.platOmega < 0) this.platOmega *= -0.15; }
      this.platform.angle = this.platAngle;
      this.platform.omega = this.platOmega;
      const hh = this.platThick * 0.5;
      this.platform.y = -hh * Math.cos(this.platAngle);
      this.platform.x = this.platX + hh * Math.sin(this.platAngle);
    }

    const manifolds = [];
    for (let i = 0; i < this.bodies.length; i++) {
      const a = this.bodies[i]; if (a.fallen) continue;
      for (let j = i + 1; j < this.bodies.length; j++) {
        const b = this.bodies[j]; if (b.fallen) continue;
        if (a.isStatic && b.isStatic) continue;
        const m = this.detect(a, b);
        if (m && m.contacts.length > 0) manifolds.push(m);
      }
    }

    for (const m of manifolds) {
      const a = m.a, b = m.b, c = m.contacts[0].p;
      const rA = sub(c, a), rB = sub(c, b);
      const vA = { x: a.vx - a.omega * rA.y, y: a.vy + a.omega * rA.x };
      const vB = { x: b.vx - b.omega * rB.y, y: b.vy + b.omega * rB.x };
      const closing = -dot(sub(vB, vA), m.n);
      const fA = !a.isStatic && !a.hasLanded;
      const fB = !b.isStatic && !b.hasLanded;
      if (fA) a.hasLanded = true;
      if (fB) b.hasLanded = true;
      if (closing > 1.35 || fA || fB) {
        if (closing > 1.35) {
          const fl = Math.min(1, Math.max(0.25, closing / 8));
          if (!a.isStatic) a.flash = Math.max(a.flash, fl);
          if (!b.isStatic) b.flash = Math.max(b.flash, fl);
        }
        this.onCollision?.({ a, b, p: c, speed: Math.max(0.8, closing), first: fA || fB });
      }
    }

    for (let it = 0; it < 12; it++) {
      for (const m of manifolds) this.resolve(m);
    }

    for (const b of this.bodies) {
      if (b.isStatic || b.fallen) continue;
      if (b.hasLanded && (b.vx * b.vx + b.vy * b.vy) < 0.004 && Math.abs(b.omega) < 0.015) {
        b.vx *= 0.85; b.vy *= 0.85; b.omega *= 0.8;
      }
      b.x += b.vx * dt;
      b.y += b.vy * dt;
      b.angle += b.omega * dt;
      if (b.y < -3.8 || Math.abs(b.x) > 10.5) {
        b.fallen = true;
        this.onFell?.(b);
      }
    }

    for (const m of manifolds) this.posCorr(m);
  }

  resolve(m) {
    const a = m.a, b = m.b, n = m.n, cnt = m.contacts.length;
    const eBase = Math.max(a.rest, b.rest);
    const mu = Math.sqrt(a.friction * b.friction);
    for (const c of m.contacts) {
      const rA = sub(c.p, a), rB = sub(c.p, b);
      const vA = { x: a.vx - a.omega * rA.y, y: a.vy + a.omega * rA.x };
      const vB = { x: b.vx - b.omega * rB.y, y: b.vy + b.omega * rB.x };
      const rv = sub(vB, vA);
      const vn = dot(rv, n);
      if (vn > 0) continue;
      const e = Math.abs(vn) < 1.25 ? 0 : eBase;
      const rAn = cross(rA, n), rBn = cross(rB, n);
      const invSum = a.invMass + b.invMass + rAn * rAn * a.invInertia + rBn * rBn * b.invInertia;
      if (invSum < 1e-8) continue;
      const j = (-(1 + e) * vn) / invSum / cnt;
      const imp = mul(n, j);
      if (!a.isStatic) { a.vx -= imp.x * a.invMass; a.vy -= imp.y * a.invMass; a.omega -= cross(rA, imp) * a.invInertia; }
      if (!b.isStatic) { b.vx += imp.x * b.invMass; b.vy += imp.y * b.invMass; b.omega += cross(rB, imp) * b.invInertia; }

      const vA2 = { x: a.vx - a.omega * rA.y, y: a.vy + a.omega * rA.x };
      const vB2 = { x: b.vx - b.omega * rB.y, y: b.vy + b.omega * rB.x };
      const rv2 = sub(vB2, vA2);
      const tRaw = sub(rv2, mul(n, dot(rv2, n)));
      const tLen = Math.hypot(tRaw.x, tRaw.y);
      if (tLen > 1e-5) {
        const t = mul(tRaw, 1 / tLen);
        const rAt = cross(rA, t), rBt = cross(rB, t);
        const invT = a.invMass + b.invMass + rAt * rAt * a.invInertia + rBt * rBt * b.invInertia;
        let jt = -dot(rv2, t) / invT / cnt;
        jt = Math.max(-j * mu, Math.min(j * mu, jt));
        const fImp = mul(t, jt);
        if (!a.isStatic) { a.vx -= fImp.x * a.invMass; a.vy -= fImp.y * a.invMass; a.omega -= cross(rA, fImp) * a.invInertia; }
        if (!b.isStatic) { b.vx += fImp.x * b.invMass; b.vy += fImp.y * b.invMass; b.omega += cross(rB, fImp) * b.invInertia; }
      }
    }
  }

  posCorr(m) {
    const a = m.a, b = m.b, invSum = a.invMass + b.invMass;
    if (invSum < 1e-8) return;
    let maxPen = 0;
    for (const c of m.contacts) maxPen = Math.max(maxPen, c.pen);
    const mag = Math.max(maxPen - 0.008, 0) / invSum * 0.42;
    const corr = mul(m.n, mag);
    if (!a.isStatic) { a.x -= corr.x * a.invMass; a.y -= corr.y * a.invMass; }
    if (!b.isStatic) { b.x += corr.x * b.invMass; b.y += corr.y * b.invMass; }
  }

  detect(a, b) {
    if (a.radius > 0 && b.radius > 0) return this.circleCircle(a, b);
    if (a.radius > 0) return this.circlePoly(a, b);
    if (b.radius > 0) {
      const m = this.circlePoly(b, a);
      return m ? { a, b, n: mul(m.n, -1), contacts: m.contacts } : null;
    }
    return this.polyPoly(a, b);
  }

  circleCircle(a, b) {
    const d = sub(b, a), dSq = lenSq(d), rSum = a.radius + b.radius;
    if (dSq >= rSum * rSum) return null;
    const dist = Math.sqrt(dSq), n = dist > 1e-5 ? mul(d, 1 / dist) : { x: 0, y: 1 };
    const pen = rSum - dist;
    return { a, b, n, contacts: [{ p: add(a, mul(n, a.radius - pen * 0.5)), pen }] };
  }

  circlePoly(c, poly) {
    const verts = this.worldVerts(poly);
    let bestSq = 1e18, bestPt = { x: c.x, y: c.y }, inside = true, minEd = -1e18, bestN = { x: 0, y: 1 };
    for (let i = 0; i < verts.length; i++) {
      const v1 = verts[i], v2 = verts[(i + 1) % verts.length];
      const e = sub(v2, v1), n = norm({ x: e.y, y: -e.x });
      const dist = dot(sub(c, v1), n);
      if (dist > 0) inside = false;
      if (dist > minEd) { minEd = dist; bestN = n; }
      const eLenSq = lenSq(e);
      const t = Math.max(0, Math.min(1, eLenSq > 1e-6 ? dot(sub(c, v1), e) / eLenSq : 0));
      const cl = add(v1, mul(e, t));
      const dSq = lenSq(sub(c, cl));
      if (dSq < bestSq) { bestSq = dSq; bestPt = cl; }
    }
    if (inside) {
      const n = mul(bestN, -1), pen = c.radius - minEd;
      return { a: c, b: poly, n, contacts: [{ p: add(c, mul(n, c.radius - pen * 0.5)), pen }] };
    }
    if (bestSq >= c.radius * c.radius) return null;
    const dist = Math.sqrt(bestSq);
    const n = dist > 1e-5 ? mul(sub(bestPt, c), 1 / dist) : mul(bestN, -1);
    return { a: c, b: poly, n, contacts: [{ p: bestPt, pen: c.radius - dist }] };
  }

  leastPen(va, vb) {
    let best = 1e18, edgeIdx = 0, bestN = { x: 0, y: 1 };
    for (let i = 0; i < va.length; i++) {
      const v1 = va[i], v2 = va[(i + 1) % va.length];
      const e = sub(v2, v1), n = norm({ x: e.y, y: -e.x });
      let minB = 1e18;
      for (const p of vb) minB = Math.min(minB, dot(sub(p, v1), n));
      const ov = -minB;
      if (ov <= 0) return null;
      if (ov < best) { best = ov; edgeIdx = i; bestN = n; }
    }
    return { ov: best, idx: edgeIdx, n: bestN };
  }

  clip(pts, n, off) {
    const out = [];
    const d0 = dot(n, pts[0]) - off, d1 = dot(n, pts[1]) - off;
    if (d0 <= 0) out.push(pts[0]);
    if (d1 <= 0) out.push(pts[1]);
    if (d0 * d1 < 0) {
      const t = d0 / (d0 - d1);
      out.push(add(pts[0], mul(sub(pts[1], pts[0]), t)));
    }
    return out;
  }

  polyPoly(a, b) {
    const va = this.worldVerts(a), vb = this.worldVerts(b);
    const sA = this.leastPen(va, vb); if (!sA) return null;
    const sB = this.leastPen(vb, va); if (!sB) return null;
    let flip = false, ref = va, inc = vb, idx = sA.idx, rn = sA.n;
    if (sB.ov + 0.002 < sA.ov) { flip = true; ref = vb; inc = va; idx = sB.idx; rn = sB.n; }
    const v1 = ref[idx], v2 = ref[(idx + 1) % ref.length];
    const side = norm(sub(v2, v1));
    let minD = 1e18, iIdx = 0;
    for (let i = 0; i < inc.length; i++) {
      const e = sub(inc[(i + 1) % inc.length], inc[i]);
      const d = dot(norm({ x: e.y, y: -e.x }), rn);
      if (d < minD) { minD = d; iIdx = i; }
    }
    let clipped = this.clip([inc[iIdx], inc[(iIdx + 1) % inc.length]], mul(side, -1), -dot(v1, side));
    if (clipped.length < 2) return null;
    clipped = this.clip(clipped, side, dot(v2, side));
    if (clipped.length < 2) return null;
    const rOff = dot(rn, v1), contacts = [];
    for (const p of clipped) {
      const sep = dot(rn, p) - rOff;
      if (sep <= 0.01) contacts.push({ p, pen: -sep });
    }
    if (!contacts.length) return null;
    return { a, b, n: flip ? mul(rn, -1) : rn, contacts };
  }

  highestY() {
    let best = 0;
    for (const b of this.bodies) if (!b.isStatic && !b.fallen && b.hasLanded) best = Math.max(best, this.maxY(b));
    return best;
  }

  isStable() {
    for (const b of this.bodies) {
      if (b.isStatic || b.fallen) continue;
      if (!b.hasLanded) return false;
      if (Math.hypot(b.vx, b.vy) > 0.72 || Math.abs(b.omega) > 0.85) return false;
    }
    return true;
  }

  hasFalling() {
    return this.bodies.some(b => !b.isStatic && !b.fallen && !b.hasLanded);
  }

  landingY(dropX, kind, angle) {
    const d = SHAPE_DEFS[kind], verts = getLocalVerts(kind);
    const c = Math.cos(angle), s = Math.sin(angle);
    const hw = d.circle ? d.w * 0.5 : Math.max(...verts.map(v => Math.abs(v.x * c - v.y * s)));
    const minX = dropX - hw * 0.72, maxX = dropX + hw * 0.72;
    let hi = this.platform.y + this.platThick * 0.5;
    if (maxX < this.platform.x - this.platW * 0.5 || minX > this.platform.x + this.platW * 0.5) hi = -2.8;
    else if (Math.abs(this.platAngle) > 0.01) {
      const rx = Math.max(-this.platW * 0.5, Math.min(this.platW * 0.5, dropX - this.platform.x));
      hi += rx * Math.sin(this.platAngle);
    }
    for (const b of this.bodies) {
      if (b.isStatic || b.fallen || !b.hasLanded) continue;
      const bc = Math.cos(b.angle), bs = Math.sin(b.angle);
      const bw = b.radius > 0 ? b.radius : Math.max(...b.verts.map(v => Math.abs(v.x * bc - v.y * bs)));
      if (maxX >= b.x - bw && minX <= b.x + bw) hi = Math.max(hi, this.maxY(b));
    }
    return hi;
  }
}

// Lightweight Web Audio API Synthesizer
class SoundFX {
  constructor() {
    this.enabled = true;
    this.ctx = null;
  }
  ensure() {
    if (!this.ctx && typeof (window.AudioContext || window.webkitAudioContext) === 'function') {
      this.ctx = new (window.AudioContext || window.webkitAudioContext)();
    }
    if (this.ctx && this.ctx.state === 'suspended') this.ctx.resume().catch(() => {});
  }
  tone(f1, f2, dur, vol = 0.16, type = 'sine') {
    if (!this.enabled) return;
    this.ensure(); if (!this.ctx) return;
    const now = this.ctx.currentTime;
    const osc = this.ctx.createOscillator();
    const g = this.ctx.createGain();
    osc.type = type;
    osc.frequency.setValueAtTime(f1, now);
    osc.frequency.exponentialRampToValueAtTime(Math.max(40, f2), now + dur);
    g.gain.setValueAtTime(vol, now);
    g.gain.exponentialRampToValueAtTime(0.001, now + dur);
    osc.connect(g); g.connect(this.ctx.destination);
    osc.start(now); osc.stop(now + dur + 0.02);
  }
  rotate() { this.tone(520, 680, 0.05, 0.09); }
  drop() { this.tone(390, 190, 0.09, 0.14, 'triangle'); }
  impact(spd, heavy, bouncy) {
    const v = Math.min(0.22, Math.max(0.05, spd / 28));
    if (bouncy) this.tone(210, 470, 0.11, v);
    else if (heavy) this.tone(120, 65, 0.14, v * 1.15, 'triangle');
    else this.tone(250, 120, 0.06, v, 'triangle');
  }
  combo(n) { const b = 440 * Math.pow(2, Math.min(10, n - 1) / 12); this.tone(b, b * 1.25, 0.14, 0.14); }
  tick(finalTick) { this.tone(finalTick ? 960 : 660, finalTick ? 960 : 660, 0.07, 0.12); }
  win() { [523, 659, 784, 1046].forEach((f, i) => setTimeout(() => this.tone(f, f * 1.02, i === 3 ? 0.28 : 0.12, 0.16), i * 95)); }
  fail() { this.tone(290, 130, 0.22, 0.18, 'triangle'); setTimeout(() => this.tone(170, 80, 0.26, 0.16, 'triangle'), 140); }
}
