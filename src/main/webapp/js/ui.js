 
window.UF = window.UF || {};
(function (UF) {
  const ICONS = {
    home: '<path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><polyline points="9 22 9 12 15 12 15 22"/>',
    search: '<circle cx="11" cy="11" r="8"/><line x1="21" y1="21" x2="16.65" y2="16.65"/>',
    plus: '<circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="16"/><line x1="8" y1="12" x2="16" y2="12"/>',
    check: '<path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><polyline points="22 4 12 14.01 9 11.01"/>',
    zap: '<polygon points="13 2 3 14 12 14 11 22 21 10 12 10 13 2"/>',
    code: '<polyline points="16 18 22 12 16 6"/><polyline points="8 6 2 12 8 18"/>',
    info: '<circle cx="12" cy="12" r="10"/><line x1="12" y1="16" x2="12" y2="12"/><line x1="12" y1="8" x2="12.01" y2="8"/>',
    trash: '<polyline points="3 6 5 6 21 6"/><path d="M19 6l-1 14a2 2 0 0 1-2 2H8a2 2 0 0 1-2-2L5 6"/><path d="M10 11v6M14 11v6"/><path d="M9 6V4a1 1 0 0 1 1-1h4a1 1 0 0 1 1 1v2"/>',
    edit: '<path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/><path d="M18.5 2.5a2.12 2.12 0 0 1 3 3L12 15l-4 1 1-4z"/>',
    menu: '<line x1="3" y1="12" x2="21" y2="12"/><line x1="3" y1="6" x2="21" y2="6"/><line x1="3" y1="18" x2="21" y2="18"/>',
    pin: '<path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/>',
    calendar: '<rect x="3" y="4" width="18" height="18" rx="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/>',
    tag: '<path d="M20.59 13.41l-7.17 7.17a2 2 0 0 1-2.83 0L2 12V2h10l8.59 8.59a2 2 0 0 1 0 2.82z"/><line x1="7" y1="7" x2="7.01" y2="7"/>',
    user: '<path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/>',
    mail: '<path d="M4 4h16a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z"/><polyline points="22,6 12,13 2,6"/>',
    phone: '<path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6A19.79 19.79 0 0 1 2.12 4.18 2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72c.13.96.36 1.9.7 2.81a2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45c.91.34 1.85.57 2.81.7A2 2 0 0 1 22 16.92z"/>',
    list: '<line x1="8" y1="6" x2="21" y2="6"/><line x1="8" y1="12" x2="21" y2="12"/><line x1="8" y1="18" x2="21" y2="18"/><line x1="3" y1="6" x2="3.01" y2="6"/><line x1="3" y1="12" x2="3.01" y2="12"/><line x1="3" y1="18" x2="3.01" y2="18"/>',
    alert: '<path d="M10.29 3.86L1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0z"/><line x1="12" y1="9" x2="12" y2="13"/><line x1="12" y1="17" x2="12.01" y2="17"/>',
    clock: '<circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/>',
    box: '<path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"/><polyline points="3.27 6.96 12 12.01 20.73 6.96"/><line x1="12" y1="22.08" x2="12" y2="12"/>'
  };

  UF.icon = function (name, size) {
    size = size || 18;
    return '<svg width="' + size + '" height="' + size + '" viewBox="0 0 24 24" fill="none" stroke="currentColor" ' +
      'stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">' + (ICONS[name] || '') + '</svg>';
  };

   
  UF.esc = function (s) {
    return String(s == null ? '' : s).replace(/[&<>"']/g, function (c) {
      return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c];
    });
  };

  UF.TYPE_LABEL = { LOST: 'Perdu', FOUND: 'Trouvé' };
  UF.STATUS_LABEL = { OPEN: 'Ouverte', MATCHED: 'Correspondance', RESOLVED: 'Résolue' };
  UF.LEVEL_LABEL = { HIGH: 'Élevée', MEDIUM: 'Moyenne', LOW: 'Faible' };

  UF.typeBadge = function (t) { return '<span class="badge b-' + t.toLowerCase() + '">' + UF.TYPE_LABEL[t] + '</span>'; };
  UF.statusBadge = function (s) { return '<span class="badge b-' + s.toLowerCase() + '">' + UF.STATUS_LABEL[s] + '</span>'; };
  UF.levelBadge = function (l) { return '<span class="badge b-' + l.toLowerCase() + '">Probabilité ' + UF.LEVEL_LABEL[l].toLowerCase() + '</span>'; };

  UF.date = function (iso) {
    if (!iso) return '';
    const p = String(iso).substring(0, 10).split('-');
    return p.length === 3 ? p[2] + '/' + p[1] + '/' + p[0] : iso;
  };
  UF.todayIso = function () {
    const d = new Date();
    return d.getFullYear() + '-' + String(d.getMonth() + 1).padStart(2, '0') + '-' + String(d.getDate()).padStart(2, '0');
  };

  UF.hydrateIcons = function (root) {
    (root || document).querySelectorAll('[data-icon]').forEach(function (el) {
      if (!el.dataset.done) { el.innerHTML = UF.icon(el.dataset.icon, Number(el.dataset.size) || 18); el.dataset.done = '1'; }
    });
  };

  UF.loading = function (msg) { return '<div class="state"><div class="spinner"></div><div>' + UF.esc(msg || 'Chargement…') + '</div></div>'; };
  UF.empty = function (title, text, actionHtml) {
    return '<div class="state">' + UF.icon('box', 40) + '<h3>' + UF.esc(title) + '</h3><div>' + UF.esc(text || '') + '</div>' +
      (actionHtml ? '<div style="margin-top:16px">' + actionHtml + '</div>' : '') + '</div>';
  };
  UF.errorState = function (title, text, retryId) {
    return '<div class="state error">' + UF.icon('alert', 40) + '<h3>' + UF.esc(title) + '</h3><div>' + UF.esc(text || '') + '</div>' +
      (retryId ? '<div style="margin-top:16px"><button class="btn" id="' + retryId + '">Réessayer</button></div>' : '') + '</div>';
  };

  UF.toast = function (message, kind) {
    const box = document.getElementById('toasts');
    const el = document.createElement('div');
    el.className = 'toast ' + (kind || 'info');
    el.textContent = message;
    box.appendChild(el);
    setTimeout(function () { el.remove(); }, kind === 'error' ? 6000 : 3800);
  };

  UF.confirm = function (opts) {
    return new Promise(function (resolve) {
      const ov = document.createElement('div');
      ov.className = 'overlay';
      ov.innerHTML = '<div class="modal" role="dialog" aria-modal="true"><h3>' + UF.esc(opts.title) + '</h3><p>' + UF.esc(opts.message) + '</p>' +
        '<div class="btn-row"><button class="btn" data-r="0">Annuler</button>' +
        '<button class="btn ' + (opts.danger ? 'btn-danger-solid' : 'btn-primary') + '" data-r="1">' + UF.esc(opts.confirmText || 'Confirmer') + '</button></div></div>';
      function done(v) { ov.remove(); document.removeEventListener('keydown', onKey); resolve(v); }
      function onKey(e) { if (e.key === 'Escape') done(false); }
      ov.addEventListener('click', function (e) {
        if (e.target === ov) done(false);
        const b = e.target.closest('[data-r]');
        if (b) done(b.dataset.r === '1');
      });
      document.addEventListener('keydown', onKey);
      document.body.appendChild(ov);
      ov.querySelector('[data-r="0"]').focus();
    });
  };

  UF.busy = async function (btn, fn) {
    const old = btn.innerHTML;
    btn.disabled = true;
    btn.innerHTML = '<span class="spinner inline-spin"></span> ' + btn.textContent.trim();
    try { return await fn(); } finally { btn.disabled = false; btn.innerHTML = old; UF.hydrateIcons(btn); }
  };

  UF.metaLine = function (icon, text) { return '<div>' + UF.icon(icon, 15) + '<span>' + UF.esc(text) + '</span></div>'; };
})(window.UF);
