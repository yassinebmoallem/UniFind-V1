 
(function (UF) {
  UF.views = UF.views || {};

  function statCard(icon, cls, value, label) {
    return '<div class="card stat"><div class="ico ' + cls + '">' + UF.icon(icon, 22) + '</div><div><div class="num">' +
      value + '</div><div class="lbl">' + label + '</div></div></div>';
  }

  function recentItem(r) {
    return '<a class="list-item" href="#/report/' + r.id + '">' + UF.typeBadge(r.type) +
      '<div class="grow"><div class="t">' + UF.esc(r.title) + '</div><div class="small">' + UF.esc(r.location) + ' · ' + UF.date(r.incidentDate) + '</div></div>' +
      UF.statusBadge(r.status) + '</a>';
  }

  UF.views.dashboard = async function (ctx) {
    const s = await UF.api.stats();
    if (!ctx.alive()) return;

    const cats = Object.keys(s.byCategory || {});
    const max = cats.length ? Math.max.apply(null, cats.map(function (c) { return s.byCategory[c]; })) : 1;
    const rate = s.total ? Math.round(100 * s.resolved / s.total) : 0;
    const top = cats.length ? cats[0] : null;

    let summary = '';
    if (s.total === 0) {
      summary = '<p class="small">Aucune annonce pour le moment.</p>';
    } else {
      summary = '<p style="margin-top:0">' + '<b>' + s.open + '</b> annonce(s) ouverte(s) en attente de correspondance, <b>' + s.matched +
        '</b> correspondance(s) identifiée(s) et <b>' + s.resolved + '</b> annonce(s) résolue(s) (' + rate + ' %).' +
        (top ? ' Catégorie la plus fréquente : <b>' + UF.esc(top) + '</b>.' : '') + '</p>' +
        cats.map(function (c) {
          return '<div class="bar-row"><div class="top"><span>' + UF.esc(c) + '</span><b>' + s.byCategory[c] + '</b></div>' +
            '<div class="bar"><i style="width:' + Math.round(100 * s.byCategory[c] / max) + '%"></i></div></div>';
        }).join('');
    }

    ctx.root.innerHTML =
      '<div class="page-head"><div><h1>Tableau de bord</h1><p>Vue d\'ensemble des objets perdus et trouvés sur le campus.</p></div>' +
      '<div class="btn-row"><a class="btn" href="#/create/found">' + UF.icon('check', 16) + 'Signaler un objet trouvé</a>' +
      '<a class="btn btn-primary" href="#/create/lost">' + UF.icon('plus', 16) + 'Déclarer un objet perdu</a></div></div>' +
      '<div class="stats">' +
      statCard('list', 'navy', s.total, 'Annonces au total') +
      statCard('search', 'lost', s.lost, 'Objets perdus') +
      statCard('box', 'found', s.found, 'Objets trouvés') +
      statCard('clock', 'info', s.open, 'Annonces ouvertes') +
      statCard('zap', 'warn', s.matched, 'Correspondances') +
      '</div>' +
      '<div class="grid-2">' +
      '<div class="card"><h2>Annonces récentes</h2>' +
      (s.recent && s.recent.length ? '<div class="list">' + s.recent.map(recentItem).join('') + '</div>' +
        '<div style="margin-top:12px"><a href="#/browse">Voir toutes les annonces →</a></div>'
        : UF.empty('Aucune annonce', 'Créez la première annonce.', '<a class="btn btn-primary" href="#/create/lost">Déclarer un objet perdu</a>')) +
      '</div>' +
      '<div class="card"><h2>Résumé de l\'activité</h2>' + summary + '</div></div>';
  };
})(window.UF);
