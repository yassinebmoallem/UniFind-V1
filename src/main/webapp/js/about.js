 
(function (UF) {
  UF.views = UF.views || {};

  UF.views.about = async function (ctx) {
    let soap;
    try { soap = await UF.api.soapStatus(); } catch (e) { soap = { available: false, wsdlUrl: '—', message: e.message }; }
    if (!ctx.alive()) return;
    const E = UF.esc;
    ctx.root.innerHTML =
      '<div class="page-head"><div><h1>À propos d\'UniFind</h1><p>Plateforme universitaire de gestion des objets perdus et trouvés — mini-projet SOA.</p></div></div>' +
      '<div class="grid-2"><div class="card"><h2>Le projet</h2>' +
      '<p style="margin-top:0">UniFind permet aux étudiants de déclarer un objet perdu ou trouvé, puis de repérer automatiquement les annonces qui se correspondent.</p>' +
      '<p>Le navigateur appelle une <b>API REST</b> (JAX-RS/Jersey). Pour calculer une correspondance, l\'API REST appelle un <b>service SOAP</b> (JAX-WS) qui échange des objets <b>JAXB</b>. ' +
      'Les annonces sont stockées dans <b>MySQL</b> (JDBC). Les outils <b>XML/XSD/XPath</b> (JAXP) valident et interrogent les données.</p>' +
      '<p class="small" style="margin-bottom:0">Algorithme : catégorie 40 % · lieu 25 % · date 15 % · description 20 %. ≥ 75 : élevée · 50-74 : moyenne · &lt; 50 : faible.</p></div>' +
      '<div class="card"><h2>Services</h2><dl class="kv" style="grid-template-columns:110px 1fr">' +
      '<dt>API REST</dt><dd><code>' + E(location.origin + location.pathname.replace(/[^/]*$/, '') + 'api/') + '</code></dd>' +
      '<dt>WSDL SOAP</dt><dd><code>' + E(soap.wsdlUrl) + '</code></dd>' +
      '<dt>État SOAP</dt><dd>' + (soap.available ? '<span class="badge b-high">En ligne</span>' : '<span class="badge b-lost">Hors ligne</span>') + '</dd>' +
      '</dl>' + (soap.available ? '' : '<p class="small">' + E(soap.message) + '</p>') + '</div></div>';
  };
})(window.UF);
