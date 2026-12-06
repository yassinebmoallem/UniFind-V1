 
(function (UF) {
  UF.views = UF.views || {};
  const E = UF.esc;

  function mini(label, r) {
    return '<div class="mini"><div class="lbl">' + label + '</div><div style="margin-bottom:6px">' + UF.typeBadge(r.type) + ' ' + UF.statusBadge(r.status) + '</div>' +
      '<div class="match-title" style="font-size:15px"><a href="#/report/' + r.id + '">' + E(r.title) + '</a></div>' +
      '<div class="meta" style="margin-top:6px">' + UF.metaLine('tag', r.category) + UF.metaLine('pin', r.location) + UF.metaLine('calendar', UF.date(r.incidentDate)) + '</div>' +
      '<div class="small" style="margin-top:6px">' + E(r.description) + '</div></div>';
  }

  function bar(label, pts, max) {
    return '<div class="bar-row"><div class="top"><span>' + label + '</span><b>' + pts + '/' + max + '</b></div><div class="bar"><i style="width:' + Math.round(100 * pts / max) + '%"></i></div></div>';
  }

  function candidate(source, c) {
    const lvl = c.level.toLowerCase();
    const b = c.breakdown;
    return '<div class="card match" data-id="' + c.report.id + '">' +
      '<div class="match-head"><div class="score">' + c.score + '%</div><div><div class="match-title">Correspondance possible détectée : ' + c.score + '%</div>' +
      '<div style="margin-top:4px">' + UF.levelBadge(c.level) + '</div></div></div>' +
      '<div class="progress" role="progressbar" aria-valuenow="' + c.score + '" aria-valuemin="0" aria-valuemax="100"><i class="p-' + lvl + '" style="width:' + c.score + '%"></i></div>' +
      '<div class="compare">' + mini('Annonce sélectionnée', source) + mini('Annonce candidate', c.report) + '</div>' +
      '<div class="small" style="margin-bottom:6px"><b>Raisons de la correspondance</b></div>' +
      '<ul class="reasons">' + c.reasons.map(function (r) { return '<li>' + E(r) + '</li>'; }).join('') + '</ul>' +
      '<div class="breakdown">' + bar('Catégorie', b.category, 40) + bar('Lieu', b.location, 25) + bar('Date', b.date, 15) + bar('Description', b.description, 20) + '</div>' +
      '<div class="reco"><b>Recommandation :</b> ' + E(c.recommendation) + '</div>' +
      '<div class="btn-row"><a class="btn btn-sm" href="#/report/' + c.report.id + '">Voir l\'annonce</a>' +
      '<button class="btn btn-sm btn-primary" data-confirm="' + c.report.id + '">' + UF.icon('check', 14) + 'Confirmer la correspondance</button></div></div>';
  }

  UF.views.matches = async function (ctx) {
    const preId = ctx.params[0] || '';
    const all = await UF.api.listReports({});
    if (!ctx.alive()) return;

    ctx.root.innerHTML =
      '<div class="page-head"><div><h1>Correspondances intelligentes</h1><p>Trouvez les annonces qui pourraient correspondre à un objet perdu ou trouvé.</p></div></div>' +
      '<div class="card" style="margin-bottom:20px"><div class="row"><div class="field"><label for="matchSel">Choisir une annonce</label>' +
      '<select class="input" id="matchSel"><option value="">— Sélectionner —</option>' +
      all.map(function (r) { return '<option value="' + r.id + '"' + (String(r.id) === preId ? ' selected' : '') + '>#' + r.id + ' · ' + E(UF.TYPE_LABEL[r.type]) + ' · ' + E(r.title) + '</option>'; }).join('') +
      '</select></div><div><button class="btn btn-primary" id="matchBtn">' + UF.icon('zap', 16) + 'Rechercher des correspondances</button></div></div></div>' +
      '<div id="matchOut"></div>';

    const out = document.getElementById('matchOut');
    const sel = document.getElementById('matchSel');
    let current = null;

    async function run() {
      const id = sel.value;
      if (!id) { UF.toast('Sélectionnez d\'abord une annonce.', 'error'); return; }
      out.innerHTML = UF.loading('Appel du service SOAP de correspondance…');
      try {
        const res = await UF.api.matches(id);
        if (!ctx.alive()) return;
        current = res;
        UF.refreshSoap();
        const banner = '<div class="banner">' + UF.icon('info', 20) + '<div>Ces pourcentages sont calculés par le <b>service SOAP MatchingService</b> (<code>' + E(res.soapEndpoint) +
          '</code>). L\'API REST envoie chaque paire d\'annonces au service, qui renvoie un score pondéré (catégorie 40 %, lieu 25 %, date 15 %, description 20 %). ' +
          res.compared + ' annonce(s) comparée(s).</div></div>';
        const head = '<div class="card" style="margin-bottom:18px"><div class="small">Annonce de référence</div>' + mini('', res.report).replace('<div class="lbl"></div>', '') + '</div>';
        out.innerHTML = banner + head + (res.candidates.length
          ? res.candidates.map(function (c) { return candidate(res.report, c); }).join('')
          : UF.empty('Aucune correspondance', "Aucune annonce de type opposé n'est disponible pour le moment."));
        UF.hydrateIcons(out);
      } catch (e) {
        if (!ctx.alive()) return;
        UF.refreshSoap();
        out.innerHTML = e.status === 503
          ? UF.errorState('Service SOAP indisponible', e.message + ' Démarrez-le avec « mvn compile exec:java » puis réessayez.', 'retryMatch')
          : UF.errorState('Recherche impossible', e.message, 'retryMatch');
        document.getElementById('retryMatch').addEventListener('click', run);
      }
    }

    document.getElementById('matchBtn').addEventListener('click', run);
    sel.addEventListener('change', function () { location.hash = sel.value ? '#/matches/' + sel.value : '#/matches'; });

    out.addEventListener('click', async function (ev) {
      const b = ev.target.closest('[data-confirm]');
      if (!b || !current) return;
      const ok = await UF.confirm({ title: 'Confirmer la correspondance ?', message: 'Les deux annonces passeront au statut « Correspondance ».', confirmText: 'Confirmer' });
      if (!ok) return;
      UF.busy(b, async function () {
        try {
          await UF.api.setStatus(current.report.id, 'MATCHED');
          await UF.api.setStatus(b.dataset.confirm, 'MATCHED');
          UF.toast('Les deux annonces sont marquées comme correspondantes.', 'success');
          await run();
        } catch (e) { UF.toast(e.message, 'error'); }
      });
    });

    if (preId) await run();
    else out.innerHTML = UF.empty('Aucune analyse lancée', 'Sélectionnez une annonce puis lancez la recherche.');
  };
})(window.UF);
