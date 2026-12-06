 
(function (UF) {
  UF.views = UF.views || {};
  const E = UF.esc;

  function srcSelect(id) {
    return '<div class="field"><label for="' + id + '">Document XML</label><select class="input" id="' + id + '">' +
      '<option value="file">Fichier reports.xml</option><option value="database">Export de la base MySQL</option></select></div>';
  }

  UF.views.xml = async function (ctx) {
    const [queries, meta] = await Promise.all([UF.api.xmlQueries(), UF.getMeta()]);
    if (!ctx.alive()) return;

    ctx.root.innerHTML =
      '<div class="page-head"><div><h1>Outils XML</h1><p>Validation XSD et requêtes XPath, exécutées côté serveur avec JAXP.</p></div></div>' +
      '<div class="tabs"><button class="tab active" data-tab="val">Validation XSD</button><button class="tab" data-tab="xp">Requêtes XPath</button></div>' +
      '<section id="tab-val"><div class="card"><h2>Valider un document contre reports.xsd</h2><div class="row">' + srcSelect('vSrc') +
      '<div class="btn-row"><button class="btn btn-primary" id="vBtn">' + UF.icon('check', 16) + 'Valider</button>' +
      '<button class="btn" id="vDoc">Voir le XML</button><button class="btn" id="vXsd">Voir le schéma XSD</button></div></div>' +
      '<div id="vOut" style="margin-top:16px"></div></div></section>' +
      '<section id="tab-xp" hidden><div class="card"><h2>Requête prédéfinie</h2><div class="row">' + srcSelect('xSrc') +
      '<div class="field"><label for="xQuery">Requête</label><select class="input" id="xQuery">' +
      queries.map(function (q) { return '<option value="' + E(q.name) + '">' + E(q.label) + '</option>'; }).join('') + '</select></div>' +
      '<div class="field" id="xParamBox" hidden><label for="xParam" id="xParamLbl">Paramètre</label><span id="xParamCtl"></span></div>' +
      '<div><button class="btn btn-primary" id="xBtn">' + UF.icon('search', 16) + 'Exécuter</button></div></div>' +
      '<p class="small" id="xExpr" style="margin-bottom:0"></p></div>' +
      '<div class="card" style="margin-top:18px"><h2>Expression XPath libre</h2><div class="row"><div class="field"><label for="cExpr">Expression</label>' +
      '<input class="input" id="cExpr" value="//report[reporter/phone]/title" spellcheck="false"></div>' +
      '<div><button class="btn" id="cBtn">Exécuter l\'expression</button></div></div></div>' +
      '<div id="xOut" style="margin-top:18px"></div></section>';

     
    ctx.root.querySelectorAll('.tab').forEach(function (t) {
      t.addEventListener('click', function () {
        ctx.root.querySelectorAll('.tab').forEach(function (x) { x.classList.toggle('active', x === t); });
        document.getElementById('tab-val').hidden = t.dataset.tab !== 'val';
        document.getElementById('tab-xp').hidden = t.dataset.tab !== 'xp';
      });
    });

     
    const vOut = document.getElementById('vOut');
    document.getElementById('vBtn').addEventListener('click', function (ev) {
      UF.busy(ev.currentTarget, async function () {
        try {
          const r = await UF.api.xmlValidate(document.getElementById('vSrc').value);
          vOut.innerHTML = r.valid
            ? '<div class="result-ok">' + UF.icon('check', 22) + '<div><b>' + E(r.message) + '</b><div class="small" style="color:inherit">' + E(r.source) + ' · ' + r.reportCount + ' annonce(s) vérifiée(s) · schéma ' + E(r.schema) + '</div></div></div>'
            : '<div class="result-ko"><b>' + E(r.message) + '</b><div class="small" style="color:inherit">' + E(r.source) + '</div><ul class="issues">' +
              r.errors.map(function (i) { return '<li>[' + E(i.severity) + '] ligne ' + i.line + ', col. ' + i.column + ' : ' + E(i.message) + '</li>'; }).join('') + '</ul></div>';
          UF.hydrateIcons(vOut);
        } catch (e) { vOut.innerHTML = UF.errorState('Validation impossible', e.message); }
      });
    });
    document.getElementById('vDoc').addEventListener('click', function (ev) {
      UF.busy(ev.currentTarget, async function () {
        try { vOut.innerHTML = '<pre class="code">' + E(await UF.api.xmlDocument(document.getElementById('vSrc').value)) + '</pre>'; }
        catch (e) { vOut.innerHTML = UF.errorState('Lecture impossible', e.message); }
      });
    });
    document.getElementById('vXsd').addEventListener('click', function (ev) {
      UF.busy(ev.currentTarget, async function () {
        try { vOut.innerHTML = '<pre class="code">' + E(await UF.api.xmlSchema()) + '</pre>'; }
        catch (e) { vOut.innerHTML = UF.errorState('Lecture impossible', e.message); }
      });
    });

     
    const byName = {};
    queries.forEach(function (q) { byName[q.name] = q; });
    const qSel = document.getElementById('xQuery');
    function onQueryChange() {
      const q = byName[qSel.value];
      document.getElementById('xExpr').innerHTML = 'Expression : <code>' + E(q.expression) + '</code>';
      const box = document.getElementById('xParamBox');
      box.hidden = !q.paramLabel;
      if (q.paramLabel) {
        document.getElementById('xParamLbl').textContent = q.paramLabel;
        document.getElementById('xParamCtl').innerHTML = q.name === 'BY_CATEGORY'
          ? '<select class="input" id="xParam">' + meta.categories.map(function (c) { return '<option>' + E(c) + '</option>'; }).join('') + '</select>'
          : '<input class="input" id="xParam" placeholder="Ex. : parking">';
      }
    }
    qSel.addEventListener('change', onQueryChange);
    onQueryChange();

    const xOut = document.getElementById('xOut');
    function render(r) {
      xOut.innerHTML = '<div class="card"><h2>' + r.count + ' résultat(s)</h2><div class="small">' + E(r.source) + ' · <code>' + E(r.expression) + '</code></div>' +
        (r.count ? r.results.map(function (it) {
          return '<div class="xitem"><div class="hd">' + (it.id ? '#' + E(it.id) + ' ' : '') + E(it.title || it.nodeName) + '</div><pre class="code">' + E(it.xml || it.text) + '</pre></div>';
        }).join('') : '<div class="state" style="padding:20px">Aucun élément ne correspond à cette requête.</div>') + '</div>';
    }
    async function runXpath(btn, params) {
      UF.busy(btn, async function () {
        try { render(await UF.api.xpath(params)); }
        catch (e) { xOut.innerHTML = UF.errorState('Requête impossible', e.message); }
      });
    }
    document.getElementById('xBtn').addEventListener('click', function (ev) {
      const p = document.getElementById('xParam');
      runXpath(ev.currentTarget, { query: qSel.value, param: p ? p.value : '', source: document.getElementById('xSrc').value });
    });
    document.getElementById('cBtn').addEventListener('click', function (ev) {
      runXpath(ev.currentTarget, { expression: document.getElementById('cExpr').value, source: document.getElementById('xSrc').value });
    });
  };
})(window.UF);
