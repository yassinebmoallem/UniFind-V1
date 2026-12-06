 
(function (UF) {
  UF.views = UF.views || {};
  const E = UF.esc;

  function option(v, label, sel) { return '<option value="' + E(v) + '"' + (sel ? ' selected' : '') + '>' + E(label) + '</option>'; }

   
  function card(r) {
    return '<article class="card rcard ' + r.type.toLowerCase() + '">' +
      '<div class="tags">' + UF.typeBadge(r.type) + UF.statusBadge(r.status) + '</div>' +
      '<h3>' + E(r.title) + '</h3>' +
      '<div class="meta">' + UF.metaLine('tag', r.category) + UF.metaLine('pin', r.location) + UF.metaLine('calendar', UF.date(r.incidentDate)) + '</div>' +
      '<div class="desc">' + E(r.description) + '</div>' +
      '<div class="actions">' +
      '<a class="btn btn-sm" href="#/report/' + r.id + '">Détails</a>' +
      '<a class="btn btn-sm" href="#/edit/' + r.id + '">' + UF.icon('edit', 14) + 'Modifier</a>' +
      '<button class="btn btn-sm btn-danger" data-del="' + r.id + '" data-title="' + E(r.title) + '">' + UF.icon('trash', 14) + 'Supprimer</button>' +
      '</div></article>';
  }

  UF.views.browse = async function (ctx) {
    const meta = await UF.getMeta();
    if (!ctx.alive()) return;
    ctx.root.innerHTML =
      '<div class="page-head"><div><h1>Parcourir les annonces</h1><p>Recherchez et filtrez les annonces enregistrées.</p></div>' +
      '<a class="btn btn-primary" href="#/create/lost">' + UF.icon('plus', 16) + 'Nouvelle annonce</a></div>' +
      '<div class="filters">' +
      '<input class="input" id="fQ" type="search" placeholder="Rechercher (titre, description, lieu…)" aria-label="Recherche">' +
      '<select class="input" id="fType" aria-label="Type"><option value="">Tous les types</option><option value="LOST">Perdus</option><option value="FOUND">Trouvés</option></select>' +
      '<select class="input" id="fCat" aria-label="Catégorie"><option value="">Toutes les catégories</option>' + meta.categories.map(function (c) { return option(c, c); }).join('') + '</select>' +
      '<select class="input" id="fStatus" aria-label="Statut"><option value="">Tous les statuts</option><option value="OPEN">Ouvertes</option><option value="MATCHED">Correspondance</option><option value="RESOLVED">Résolues</option></select>' +
      '</div><div id="results"></div>';

    const results = document.getElementById('results');
    let seq = 0, timer = null;

    async function load() {
      const my = ++seq;
      results.innerHTML = UF.loading('Chargement des annonces…');
      try {
        const list = await UF.api.listReports({
          q: document.getElementById('fQ').value, type: document.getElementById('fType').value,
          category: document.getElementById('fCat').value, status: document.getElementById('fStatus').value
        });
        if (my !== seq || !ctx.alive()) return;
        results.innerHTML = list.length
          ? '<p class="small" style="margin-top:0">' + list.length + ' annonce(s)</p><div class="cards">' + list.map(card).join('') + '</div>'
          : UF.empty('Aucune annonce trouvée', 'Modifiez vos filtres ou créez une nouvelle annonce.', '<a class="btn btn-primary" href="#/create/lost">Nouvelle annonce</a>');
        UF.hydrateIcons(results);
      } catch (e) {
        if (my !== seq || !ctx.alive()) return;
        results.innerHTML = UF.errorState('Chargement impossible', e.message, 'retryList');
        document.getElementById('retryList').addEventListener('click', load);
      }
    }

    ['fType', 'fCat', 'fStatus'].forEach(function (id) { document.getElementById(id).addEventListener('change', load); });
    document.getElementById('fQ').addEventListener('input', function () { clearTimeout(timer); timer = setTimeout(load, 300); });

    results.addEventListener('click', async function (ev) {
      const b = ev.target.closest('[data-del]');
      if (!b) return;
      if (await deleteReport(b.dataset.del, b.dataset.title)) load();
    });
    await load();
  };

  async function deleteReport(id, title) {
    const ok = await UF.confirm({
      title: 'Supprimer cette annonce ?', message: '« ' + title + ' » sera définitivement supprimée.',
      confirmText: 'Supprimer', danger: true
    });
    if (!ok) return false;
    try {
      await UF.api.deleteReport(id);
      UF.toast('Annonce supprimée.', 'success');
      return true;
    } catch (e) { UF.toast(e.message, 'error'); return false; }
  }

   
  UF.views.detail = async function (ctx) {
    const id = ctx.params[0];
    const r = await UF.api.getReport(id);
    if (!ctx.alive()) return;

    const statuses = ['OPEN', 'MATCHED', 'RESOLVED'];
    ctx.root.innerHTML =
      '<div class="page-head"><div><a class="small" href="#/browse">← Retour aux annonces</a><h1 style="margin-top:6px">' + E(r.title) + '</h1>' +
      '<div style="margin-top:8px;display:flex;gap:8px;flex-wrap:wrap">' + UF.typeBadge(r.type) + UF.statusBadge(r.status) + '</div></div>' +
      '<div class="btn-row"><a class="btn" href="#/edit/' + r.id + '">' + UF.icon('edit', 16) + 'Modifier</a>' +
      '<button class="btn btn-danger" id="delBtn">' + UF.icon('trash', 16) + 'Supprimer</button></div></div>' +
      '<div class="detail-grid"><div class="card"><h2>Informations</h2><dl class="kv">' +
      '<dt>Catégorie</dt><dd>' + E(r.category) + '</dd>' +
      '<dt>Lieu</dt><dd>' + E(r.location) + '</dd>' +
      '<dt>Date</dt><dd>' + UF.date(r.incidentDate) + '</dd>' +
      '<dt>Description</dt><dd>' + E(r.description) + '</dd>' +
      '<dt>Déclarant</dt><dd>' + E(r.reporterName) + '</dd>' +
      '<dt>E-mail</dt><dd><a href="mailto:' + E(r.contactEmail) + '">' + E(r.contactEmail) + '</a></dd>' +
      '<dt>Téléphone</dt><dd>' + (r.contactPhone ? E(r.contactPhone) : '<span class="small">Non renseigné</span>') + '</dd>' +
      '<dt>Créée le</dt><dd>' + (r.createdAt ? UF.date(r.createdAt) : '') + '</dd>' +
      '</dl></div>' +
      '<div style="display:flex;flex-direction:column;gap:20px">' +
      '<div class="card"><h2>Statut</h2><div class="field"><select class="input" id="statusSel" aria-label="Statut">' +
      statuses.map(function (s) { return option(s, UF.STATUS_LABEL[s], s === r.status); }).join('') + '</select></div>' +
      '<div style="margin-top:12px"><button class="btn btn-primary" id="statusBtn">Mettre à jour le statut</button></div></div>' +
      '<div class="card"><h2>Correspondances</h2><p class="small" style="margin-top:0">Comparer cette annonce aux annonces de type opposé via le service SOAP.</p>' +
      '<a class="btn btn-primary" href="#/matches/' + r.id + '">' + UF.icon('zap', 16) + 'Trouver des correspondances</a></div>' +
      '</div></div>';

    document.getElementById('delBtn').addEventListener('click', async function () {
      if (await deleteReport(r.id, r.title)) location.hash = '#/browse';
    });
    document.getElementById('statusBtn').addEventListener('click', function (ev) {
      UF.busy(ev.currentTarget, async function () {
        try {
          await UF.api.setStatus(r.id, document.getElementById('statusSel').value);
          UF.toast('Statut mis à jour.', 'success');
          await UF.views.detail(ctx);
          UF.hydrateIcons(ctx.root);
        } catch (e) { UF.toast(e.message, 'error'); }
      });
    });
  };

   
  const FIELDS = ['title', 'category', 'description', 'location', 'incidentDate', 'reporterName', 'contactEmail', 'contactPhone'];

  function validate(v) {
    const e = {};
    if (v.title.length < 3 || v.title.length > 100) e.title = 'Le titre doit contenir entre 3 et 100 caractères.';
    if (!v.category) e.category = 'Choisissez une catégorie.';
    if (v.description.length < 5 || v.description.length > 1000) e.description = 'La description doit contenir entre 5 et 1000 caractères.';
    if (v.location.length < 2 || v.location.length > 100) e.location = 'Le lieu doit contenir entre 2 et 100 caractères.';
    if (!v.incidentDate) e.incidentDate = 'La date est obligatoire.';
    else if (v.incidentDate > UF.todayIso()) e.incidentDate = 'La date ne peut pas être dans le futur.';
    if (v.reporterName.length < 2 || v.reporterName.length > 100) e.reporterName = 'Le nom doit contenir entre 2 et 100 caractères.';
    if (!/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(v.contactEmail)) e.contactEmail = 'Adresse e-mail invalide.';
    if (v.contactPhone && !/^[0-9+ ().-]{6,20}$/.test(v.contactPhone)) e.contactPhone = 'Numéro de téléphone invalide.';
    return e;
  }

  function showErrors(errors) {
    FIELDS.forEach(function (f) {
      const input = document.getElementById('f_' + f), err = document.getElementById('e_' + f);
      if (!input) return;
      input.classList.toggle('invalid', !!errors[f]);
      err.textContent = errors[f] || '';
    });
    const first = FIELDS.find(function (f) { return errors[f]; });
    if (first) document.getElementById('f_' + first).focus();
  }

  function fieldHtml(name, label, control, hint, full) {
    return '<div class="field' + (full ? ' full' : '') + '"><label for="f_' + name + '">' + label + '</label>' + control +
      (hint ? '<span class="hint">' + hint + '</span>' : '') + '<span class="err" id="e_' + name + '"></span></div>';
  }

  UF.views.form = async function (ctx) {
    const isEdit = ctx.hash.indexOf('#/edit/') === 0;
    const meta = await UF.getMeta();
    let report = null, type;
    if (isEdit) { report = await UF.api.getReport(ctx.params[0]); type = report.type; }
    else type = ctx.params[0].toUpperCase();
    if (!ctx.alive()) return;

    const v = report || { title: '', category: '', description: '', location: '', incidentDate: UF.todayIso(), reporterName: '', contactEmail: '', contactPhone: '' };
    document.getElementById('pageTitle').textContent = isEdit ? "Modifier l'annonce" : (type === 'LOST' ? 'Déclarer un objet perdu' : 'Signaler un objet trouvé');

    ctx.root.innerHTML =
      '<div class="page-head"><div><h1>' + (isEdit ? "Modifier l'annonce #" + report.id : (type === 'LOST' ? 'Déclarer un objet perdu' : 'Signaler un objet trouvé')) + '</h1>' +
      '<p>Les champs marqués d\'un * sont obligatoires.</p></div></div>' +
      '<form class="card" id="reportForm" novalidate><div class="form-grid">' +
      '<div class="field full"><label>Type d\'annonce *</label><div class="type-switch">' +
      '<label class="type-opt" id="optLost"><input type="radio" name="type" value="LOST">' + UF.icon('search', 18) + 'Objet perdu</label>' +
      '<label class="type-opt" id="optFound"><input type="radio" name="type" value="FOUND">' + UF.icon('check', 18) + 'Objet trouvé</label></div></div>' +
      fieldHtml('title', 'Titre *', '<input class="input" id="f_title" maxlength="100" placeholder="Ex. : Portefeuille noir" value="' + E(v.title) + '">', '', true) +
      fieldHtml('category', 'Catégorie *', '<select class="input" id="f_category"><option value="">— Choisir —</option>' + meta.categories.map(function (c) { return option(c, c, c === v.category); }).join('') + '</select>') +
      fieldHtml('incidentDate', 'Date *', '<input class="input" id="f_incidentDate" type="date" max="' + UF.todayIso() + '" value="' + E(v.incidentDate) + '">') +
      fieldHtml('location', 'Lieu *', '<input class="input" id="f_location" maxlength="100" placeholder="Ex. : Bibliothèque universitaire" value="' + E(v.location) + '">', '', true) +
      fieldHtml('description', 'Description *', '<textarea class="input" id="f_description" rows="4" maxlength="1000" placeholder="Couleur, marque, signes distinctifs…">' + E(v.description) + '</textarea>', 'Plus la description est précise, meilleure sera la correspondance.', true) +
      fieldHtml('reporterName', 'Nom du déclarant *', '<input class="input" id="f_reporterName" maxlength="100" value="' + E(v.reporterName) + '">') +
      fieldHtml('contactEmail', 'E-mail *', '<input class="input" id="f_contactEmail" type="email" maxlength="150" value="' + E(v.contactEmail) + '">') +
      fieldHtml('contactPhone', 'Téléphone (facultatif)', '<input class="input" id="f_contactPhone" type="tel" maxlength="20" value="' + E(v.contactPhone || '') + '">') +
      '</div><div class="btn-row" style="margin-top:22px"><button type="submit" class="btn btn-primary" id="submitBtn">' + (isEdit ? 'Enregistrer les modifications' : "Publier l'annonce") + '</button>' +
      '<a class="btn" href="' + (isEdit ? '#/report/' + report.id : '#/browse') + '">Annuler</a></div></form>';

    function setType(t) {
      type = t;
      document.querySelector('input[name="type"][value="' + t + '"]').checked = true;
      document.getElementById('optLost').className = 'type-opt' + (t === 'LOST' ? ' sel-lost' : '');
      document.getElementById('optFound').className = 'type-opt' + (t === 'FOUND' ? ' sel-found' : '');
    }
    setType(type);
    document.querySelectorAll('input[name="type"]').forEach(function (r) { r.addEventListener('change', function () { setType(r.value); }); });

    document.getElementById('reportForm').addEventListener('submit', function (ev) {
      ev.preventDefault();
      const body = { type: type };
      FIELDS.forEach(function (f) { body[f] = document.getElementById('f_' + f).value.trim(); });
      const errors = validate(body);
      showErrors(errors);
      if (Object.keys(errors).length) { UF.toast('Veuillez corriger les champs signalés.', 'error'); return; }
      UF.busy(document.getElementById('submitBtn'), async function () {
        try {
          const saved = isEdit ? await UF.api.updateReport(report.id, body) : await UF.api.createReport(body);
          UF.toast(isEdit ? 'Annonce modifiée avec succès.' : 'Annonce publiée avec succès.', 'success');
          location.hash = '#/report/' + saved.id;
        } catch (e) {
          if (e.fieldErrors) showErrors(e.fieldErrors);
          UF.toast(e.message, 'error');
        }
      });
    });
  };
})(window.UF);
