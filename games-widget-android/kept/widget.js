// Daily games: Boreen, Wordle and today's Guardian quick crossword, as 3 tiles in one row.
const M = Modifier, C = MaterialTheme.colorScheme;
const K = { ground: C.primaryContainer, ink: C.onPrimaryContainer, soft: C.onPrimaryContainer };

// DATES (from start.js)
const DAY = 86400000;
const dayAt = (year, month, day) => Date.UTC(year, month - 1, day) / DAY;
const FORMATS = new Map(), formatOf = (locale, options) => { const key = locale + JSON.stringify(options); if (!FORMATS.has(key)) FORMATS.set(key, new Intl.DateTimeFormat(locale, options)); return FORMATS.get(key); };
const dayOf = (when, zone) => {
  if (typeof when === "string" && /^\d{4}-\d{2}-\d{2}([T ][\d:.]+)?$/.test(when)) return dayAt(+when.slice(0, 4), +when.slice(5, 7), +when.slice(8, 10));
  if (typeof when === "number" && Math.abs(when) < 1e7) return when;
  const date = new Date(typeof when === "number" && when >= 1e9 && when < 4e9 ? when * 1000 : when ?? NaN), p = {};
  if (isNaN(date)) return NaN;
  for (const { type, value } of formatOf("en-US", { timeZone: zone, year: "numeric", month: "numeric", day: "numeric" }).formatToParts(date)) p[type] = +value;
  return dayAt(p.year, p.month, p.day);
};
const partsOf = day => { const d = new Date(day * DAY); return { year: d.getUTCFullYear(), month: d.getUTCMonth() + 1, n: d.getUTCDate(), weekday: d.getUTCDay() }; };
const midnights = (now, n = 3) => Array.from({ length: n }, (_, i) => { const d = new Date(now); return { at: new Date(d.getFullYear(), d.getMonth(), d.getDate() + i + 1).getTime() + 1000, state: {} }; });

// PUZZLE NUMBERS, worked out from the date.
// Boreen: daily, Journey #36 on Mon 14 Dec 2026. Wordle: daily, #0 on 19 Jun 2021.
// Guardian quick: Mon to Sat, none on Sundays or Christmas Day; No 17,656 on Mon 7 Dec 2026.
const BOREEN_REF = dayAt(2026, 12, 14), WORDLE_REF = dayAt(2021, 6, 19), QUICK_REF = dayAt(2026, 12, 7), QUICK_NO = 17656;
const noQuick = day => { const p = partsOf(day); return p.weekday === 0 || (p.month === 12 && p.n === 25); };
const quickNo = today => {
  let day = today, n = QUICK_NO;
  while (noQuick(day)) day--;   // Sunday: Saturday's puzzle is the latest
  for (let d = QUICK_REF + 1; d <= day; d++) if (!noQuick(d)) n++;
  for (let d = QUICK_REF; d > day; d--) if (!noQuick(d)) n--;
  return n;
};

const say = (text, size, weight, color, m = M, more) => Text(String(text), m, { fontSize: size, fontWeight: weight, color, letterSpacing: 0, maxLines: 1, overflow: TextOverflow.Ellipsis, ...more });
const wordleMark = (s, tint) => Canvas(M.size(s), { viewport: [20, 20] }, d => [1, 7.5, 14].forEach(x => d.drawRoundRect({ color: tint, topLeft: Offset(x, 7.5), size: Size(5, 5), cornerRadius: CornerRadius(1.2) })));
const mark = (g, ink) => g.icon ? Icon(g.icon, M.size(20), { tint: ink }) : wordleMark(20, ink);

widget = {
  initialState: {},
  refreshMinutes: 720,
  timeline(ctx) { return midnights(ctx.now); },
  render(ctx) {
    const W = ctx.width, H = ctx.height, today = dayOf(ctx.now, ctx.timeZone), fs = Math.min(ctx.fontScale, 1.3);
    const num = n => "#" + n.toLocaleString(ctx.locale);
    const q = quickNo(today);
    const games = [
      { name: "Boreen", short: "Boreen", meta: num(today - BOREEN_REF + 36), url: "https://boreen.co.uk/", icon: "signpost", fill: C.primary, ink: C.onPrimary },
      { name: "Wordle", short: "Wordle", meta: num(today - WORDLE_REF), url: "https://www.nytimes.com/games/wordle/index.html", icon: null, fill: C.tertiary, ink: C.onTertiary },
      { name: "Crossword", short: "Quick", meta: num(q), url: "https://www.theguardian.com/crosswords/quick/" + q, icon: "grid", fill: C.secondary, ink: C.onSecondary },
    ];
    const pad = 16, gap = 6, big = ctx.size === "large";
    games[0].about = "Today's journey"; games[1].about = "Guess the word"; games[2].about = "Guardian quick";
    const across = W - 2 * pad >= 210;   // 3 tiles side by side from about 250 wide
    const tileW = across ? (W - 2 * pad - 2 * gap) / 3 : W - 2 * pad;
    const showLabel = across ? H >= 160 : H >= 230;
    const room = H - 2 * pad - (showLabel ? 28 : 0);
    const tileH = across ? room : (room - 2 * gap) / 3;
    const nameOf = g => (tileW - 16 >= g.name.length * 9 * fs + (across ? 0 : 28) ? g.name : g.short);

    const tile = g => {
      const base = M.weight(1).clip(RoundedCornerShape(16)).background(g.fill).clickable(openUrl(g.url));
      const words = Column({ horizontalAlignment: across ? Alignment.CenterHorizontally : Alignment.Start, verticalArrangement: Arrangement.spacedBy(2) },
        say(nameOf(g), 15, FontWeight.SemiBold, g.ink),
        tileH >= 44 * fs ? say(g.meta, 13, FontWeight.Normal, g.ink, M, { fontFeatureSettings: "tnum" }) : null,
        big ? say(g.about, 13, FontWeight.Normal, g.ink, M, { maxLines: 2, textAlign: TextAlign.Center }) : null);
      if (across) {
        const iconOnTop = tileH >= 76 * fs;
        return Column(base.fillMaxHeight().padding({ horizontal: 6, vertical: 8 }), { horizontalAlignment: Alignment.CenterHorizontally, verticalArrangement: Arrangement.spacedBy(6, Alignment.CenterVertically) },
          iconOnTop ? mark(g, g.ink) : null, words);
      }
      return Row(base.fillMaxWidth().padding({ horizontal: 12 }), { verticalAlignment: Alignment.CenterVertically, horizontalArrangement: Arrangement.spacedBy(8) },
        W >= 150 ? mark(g, g.ink) : null, words);
    };

    const tiles = across
      ? Row(M.fillMaxWidth().weight(1), { horizontalArrangement: Arrangement.spacedBy(gap) }, games.map(tile))
      : Column(M.fillMaxWidth().weight(1), { verticalArrangement: Arrangement.spacedBy(gap) }, games.map(tile));
    return Surface({ color: K.ground, contentColor: K.ink },
      Column(M.fillMaxSize().padding(pad),
        showLabel ? Row(M.fillMaxWidth().height(28).padding({ start: 4, end: 4, top: 4 }), { verticalAlignment: Alignment.Top },
          say("Daily games", 15, FontWeight.Normal, K.soft, M.weight(1)),
          big ? say(formatOf(ctx.locale, { weekday: "short", day: "numeric", month: "short", timeZone: "UTC" }).format(new Date(today * DAY)), 15, FontWeight.Normal, K.soft) : null) : null,
        tiles));
  },
};
