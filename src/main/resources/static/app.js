const $ = s => document.querySelector(s), $$ = s => document.querySelectorAll(s);
const names = { TODO: 'À faire', DOING: 'En cours', DONE: 'Terminée' };
const cats = { DEV: 'Développement', SAST: 'SAST', SCA: 'Dépendances', SECRETS: 'Secrets', PIPELINE: 'Pipeline', DOCKER: 'Docker' };
const prios = { LOW: 'Faible', MEDIUM: 'Moyenne', HIGH: 'Élevée' };
const paths = { shield: 'M12 3l8 3v6c0 5-4 8-8 9-4-1-8-4-8-9V6zM9 12l2 2 4-4', grid: 'M4 4h7v7H4zM13 4h7v7h-7zM4 13h7v7H4zM13 13h7v7h-7z',
  list: 'M8 6h12M8 12h12M8 18h12M4 6h.01M4 12h.01M4 18h.01', plus: 'M12 8v8M8 12h8M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18z',
  user: 'M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8zM4 21c0-4 4-6 8-6s8 2 8 6', gear: 'M4 7h10M18 7h2M4 17h4M12 17h8M14 5v4M8 15v4',
  moon: 'M20 14A8 8 0 0 1 10 4a8 8 0 1 0 10 10z', out: 'M10 4H5v16h5M14 8l4 4-4 4M18 12H9', check: 'M5 12l5 5 9-10', clock: 'M12 7v5l3 2M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18z', alert: 'M12 4l9 16H3zM12 10v4M12 17h.01' };
let auth = null, me = null, editId = null, tasks = [], filter = ''; // en mémoire seulement

function el(tag, text = '', cls = '') { const e = document.createElement(tag); e.textContent = text; if (cls) e.className = cls; return e; } // anti-XSS
function svg(tag, attrs, text = '') {
  const e = document.createElementNS('http://www.w3.org/2000/svg', tag);
  for (const k in attrs) e.setAttribute(k, attrs[k]);
  e.textContent = text; return e;
}
function icon(name) {
  const s = svg('svg', { viewBox: '0 0 24 24', class: 'ic', 'aria-hidden': 'true' });
  s.append(svg('path', { d: paths[name] })); return s;
}
$$('[data-icon]').forEach(e => e.prepend(icon(e.dataset.icon)));
for (const [field, list, first] of [['category', cats, 'DEV'], ['priority', prios, 'MEDIUM'], ['status', names, 'TODO']])
  for (const [value, text] of Object.entries(list)) {
    const label = el('label', ''), input = el('input');
    input.type = 'radio'; input.name = field; input.value = value; input.defaultChecked = value === first;
    label.append(input, text); $('#f-' + field).append(label);
  }
async function api(path, method = 'GET', body) {
  const r = await fetch('/api' + path, { method, credentials: 'omit',
    headers: { Authorization: auth, 'Content-Type': 'application/json' }, body: body && JSON.stringify(body) });
  const errors = { 400: 'Données invalides.', 401: 'Identifiant ou mot de passe incorrect.', 403: 'Accès refusé.', 404: 'Introuvable.', 409: 'Identifiant déjà pris.' };
  if (!r.ok) throw new Error(errors[r.status] || 'Erreur du serveur.');
  return r.status === 204 ? null : r.json();
}
const run = async f => { $('#msg').textContent = ''; try { await f(); } catch (e) { $('#msg').textContent = e.message; } };
const basic = (u, p) => 'Basic ' + btoa(String.fromCharCode(...new TextEncoder().encode(u + ':' + p)));
function ask(text) { // confirmation avant toute suppression
  const d = $('#confirm'); $('#c-text').textContent = text; d.returnValue = ''; d.showModal();
  return new Promise(ok => d.addEventListener('close', () => ok(d.returnValue === 'yes'), { once: true }));
}
function view(id) {
  $$('.content > section').forEach(s => { s.hidden = s.id !== id; });
  $$('[data-view]').forEach(b => b.toggleAttribute('aria-current', b.dataset.view === id));
}
function openForm(t) {
  const f = $('#task'); f.reset(); editId = t ? t.id : null;
  if (t) for (const k of ['title', 'description', 'category', 'priority', 'status']) f.elements[k].value = t[k] || '';
  $('#form-title').textContent = t ? 'Modifier la tâche' : 'Nouvelle tâche'; view('form');
}
const count = (field, v) => tasks.filter(t => t[field] === v).length;
const td = node => { const c = el('td'); c.append(node); return c; };
const pill = (map, v) => td(el('span', map[v], 'pill ' + v));
const day = d => new Date(d).toLocaleDateString('fr-FR');

function bars(target, labels, field) {
  const max = Math.max(1, ...Object.keys(labels).map(k => count(field, k)));
  $(target).replaceChildren(...Object.entries(labels).map(([k, text]) => {
    const row = el('label', text, 'bar ' + k), p = el('progress');
    p.max = max; p.value = count(field, k); row.append(el('b', count(field, k)), p); return row;
  }));
}
function dashboard() {
  const open = tasks.filter(t => t.status !== 'DONE'), high = open.filter(t => t.priority === 'HIGH').length;
  const hour = new Date().getHours();
  $('#hello').textContent = (hour < 12 ? 'Bonjour, ' : hour < 18 ? 'Bon après-midi, ' : 'Bonsoir, ') + me.name;
  $('#summary').textContent = open.length + ' tâche(s) ouverte(s), dont ' + high + ' de priorité élevée.';
  $('#today').textContent = new Date().toLocaleDateString('fr-FR', { weekday: 'long', day: 'numeric', month: 'long' });
  $('#stats').replaceChildren(...[['list', tasks.length, 'Total', ''], ['alert', high, 'Priorité élevée', 'red'], ['clock', count('status', 'DOING'), 'En cours', 'amber'], ['check', count('status', 'DONE'), 'Terminées', 'green']].map(([i, n, text, color]) => {
    const card = el('div', '', 'card stat ' + color), box = el('div'); box.append(el('b', n), el('span', text)); card.append(icon(i), box); return card;
  }));
  const g = svg('svg', { viewBox: '0 0 120 120', role: 'img', 'aria-label': 'Répartition par statut' });
  const ring = a => svg('circle', { cx: 60, cy: 60, r: 48, pathLength: 100, ...a });
  g.append(ring({ class: 'ring' }));
  let start = 0;
  for (const s in names) {
    const part = tasks.length ? 100 * count('status', s) / tasks.length : 0;
    if (part) g.append(ring({ class: 'seg ' + s, 'stroke-dasharray': part + ' 100', 'stroke-dashoffset': -start, transform: 'rotate(-90 60 60)' }));
    start += part;
  }
  g.append(svg('text', { x: 60, y: 68, 'text-anchor': 'middle' }, tasks.length));
  $('#donut').replaceChildren(g);
  $('#legend').replaceChildren(...Object.entries(names).map(([s, text]) => { const li = el('li', text, s); li.append(el('b', count('status', s))); return li; }));
  bars('#prio-bars', prios, 'priority'); bars('#cat-bars', cats, 'category');
  const days = [...Array(7)].map((_, i) => { const d = new Date(); d.setDate(d.getDate() - 6 + i); return d; });
  const totals = days.map(d => tasks.filter(t => day(t.createdAt) === day(d)).length), max = Math.max(1, ...totals);
  const w = svg('svg', { viewBox: '0 0 280 130', role: 'img', 'aria-label': 'Tâches créées sur 7 jours' });
  days.forEach((d, i) => {
    const h = 3 + 85 * totals[i] / max, x = 8 + i * 40;
    w.append(svg('rect', { x, y: 105 - h, width: 24, height: h, rx: 3 }), svg('text', { x: x + 12, y: 99 - h, 'text-anchor': 'middle' }, totals[i]),
      svg('text', { x: x + 12, y: 122, 'text-anchor': 'middle' }, d.toLocaleDateString('fr-FR', { weekday: 'short' })));
  });
  $('#week').replaceChildren(w);
  $('#recent').replaceChildren(...[...tasks].sort((a, b) => b.id - a.id).slice(0, 5).map(t => {
    const tr = el('tr'); tr.append(el('td', '#' + t.id), el('td', t.title), pill(prios, t.priority), pill(names, t.status), el('td', day(t.createdAt))); return tr;
  }));
}
function rows() {
  $('#chips').replaceChildren(...[['', 'Tous'], ...Object.entries(names)].map(([k, text]) => {
    const b = el('button', text, filter === k ? 'chip on' : 'chip'); b.type = 'button';
    b.append(el('b', k ? count('status', k) : tasks.length)); b.onclick = () => { filter = k; rows(); }; return b;
  }));
  const found = tasks.filter(t => !filter || t.status === filter);
  $('#rows').replaceChildren(...found.map(t => {
    const tr = el('tr'), actions = el('td'), edit = el('button', 'Modifier', 'ghost'), del = el('button', 'Supprimer', 'ghost red');
    edit.onclick = () => openForm(t);
    del.onclick = () => run(async () => {
      if (!await ask('Supprimer « ' + t.title + ' » ? Cette action est définitive.')) return;
      await api('/tasks/' + t.id, 'DELETE'); await load();
    });
    actions.append(edit); if (me.role === 'ADMIN') actions.append(del);
    tr.append(el('td', '#' + t.id), el('td', t.title), el('td', cats[t.category]), pill(prios, t.priority), pill(names, t.status), actions); return tr;
  }));
  if (!found.length) { const c = el('td', 'Aucune tâche ici.'); c.colSpan = 6; $('#rows').append(el('tr')); $('#rows').lastChild.append(c); }
}
async function load() { tasks = await api('/tasks'); dashboard(); rows(); }
function identity() {
  $('#who').textContent = me.name; $('#role').textContent = me.role === 'ADMIN' ? 'Administrateur' : 'Utilisateur';
  $('#initial').textContent = me.name[0].toUpperCase();
}
function showProfile(p) {
  const f = $('#profile-form').elements, keys = ['fullName', 'email', 'phone', 'city'];
  keys.forEach(k => { f[k].value = p[k]; });
  const name = p.fullName || p.username, filled = keys.filter(k => p[k]).length;
  $('#p-name').textContent = name; $('#p-user').textContent = '@' + p.username; $('#avatar').textContent = name[0].toUpperCase();
  $('#account').elements.username.value = p.username;
  $('#p-bar').value = filled; $('#p-pct').textContent = filled * 25 + ' %';
}
$('#login').onsubmit = e => { e.preventDefault(); run(async () => {
  const d = new FormData(e.target); auth = basic(d.get('u'), d.get('p'));
  me = await api('/me'); document.body.classList.toggle('is-admin', me.role === 'ADMIN');
  identity(); showProfile(await api('/profile')); await load();
  e.target.reset(); $('#gate').hidden = true; $('#app').hidden = false; view('dash');
}); };
$$('[data-view]').forEach(b => { b.onclick = () => b.dataset.view === 'form' ? openForm() : view(b.dataset.view); });
$('#new').onclick = () => openForm();
$('#cancel').onclick = () => view('tasks');
$('#task').onsubmit = e => { e.preventDefault(); run(async () => {
  await api('/tasks' + (editId ? '/' + editId : ''), editId ? 'PUT' : 'POST', Object.fromEntries(new FormData(e.target)));
  await load(); view('tasks');
}); };
$('#profile-form').onsubmit = e => { e.preventDefault(); run(async () => {
  showProfile(await api('/profile', 'PUT', Object.fromEntries(new FormData(e.target))));
}); };
$('#account').onsubmit = e => { e.preventDefault(); run(async () => {
  const d = Object.fromEntries(new FormData(e.target));
  me.name = (await api('/account', 'PUT', d)).name;
  auth = basic(me.name, d.newPassword || d.currentPassword);
  e.target.reset(); identity(); showProfile(await api('/profile'));
}); };
$('#purge').onclick = () => run(async () => {
  const done = tasks.filter(t => t.status === 'DONE');
  if (!done.length) throw new Error('Aucune tâche terminée.');
  if (!await ask('Supprimer ' + done.length + ' tâche(s) terminée(s) ?')) return;
  for (const t of done) await api('/tasks/' + t.id, 'DELETE');
  await load();
});
$('#menu').onclick = () => document.body.classList.toggle('mini');
$('#theme').onclick = () => document.body.classList.toggle('dark');
$('#logout').onclick = () => location.reload();
