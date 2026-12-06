 
window.UF = window.UF || {};
(function (UF) {
  UF.views = UF.views || {};
  let navId = 0;

  const ROUTES = [
    { re: /^#\/?$/, view: 'dashboard', key: 'dashboard', title: 'Tableau de bord' },
    { re: /^#\/dashboard$/, view: 'dashboard', key: 'dashboard', title: 'Tableau de bord' },
    { re: /^#\/browse$/, view: 'browse', key: 'browse', title: 'Parcourir les annonces' },
    { re: /^#\/report\/(\d+)$/, view: 'detail', key: 'report', title: "Détail de l'annonce" },
    { re: /^#\/create\/(lost|found)$/, view: 'form', key: null, title: 'Nouvelle annonce' },
    { re: /^#\/edit\/(\d+)$/, view: 'form', key: 'edit', title: "Modifier l'annonce" },
    { re: /^#\/matches(?:\/(\d+))?$/, view: 'matches', key: 'matches', title: 'Correspondances' },
    { re: /^#\/xml$/, view: 'xml', key: 'xml', title: 'Outils XML' },
    { re: /^#\/about$/, view: 'about', key: 'about', title: 'À propos' }
  ];

  function setActive(key, hash) {
    document.querySelectorAll('#nav a').forEach(function (a) {
      let keys = a.dataset.route.split(',');
      let active = keys.indexOf(key) >= 0;
      if (hash.indexOf('#/create/lost') === 0) active = a.dataset.route === 'create-lost';
      if (hash.indexOf('#/create/found') === 0) active = a.dataset.route === 'create-found';
      a.classList.toggle('active', active);
    });
  }

  async function route() {
    const hash = location.hash || '#/dashboard';
    let match = null, r = null;
    for (const cand of ROUTES) { const m = cand.re.exec(hash); if (m) { match = m; r = cand; break; } }
    const root = document.getElementById('view');
    closeMenu();
    if (!r) {
      root.innerHTML = UF.empty('Page introuvable', "Cette page n'existe pas.", '<a class="btn btn-primary" href="#/dashboard">Retour au tableau de bord</a>');
      return;
    }
    document.getElementById('pageTitle').textContent = r.title;
    document.title = r.title + ' — UniFind';
    setActive(r.key, hash);
    const id = ++navId;
    const ctx = { root: root, params: match.slice(1), hash: hash, alive: function () { return id === navId; } };
    root.innerHTML = UF.loading();
    window.scrollTo(0, 0);
    try {
      await UF.views[r.view](ctx);
    } catch (e) {
      if (!ctx.alive()) return;
      root.innerHTML = UF.errorState('Une erreur est survenue', e.message || 'Erreur inattendue.', 'retryView');
      const b = document.getElementById('retryView');
      if (b) b.addEventListener('click', route);
    }
    UF.hydrateIcons(root);
  }

   
  function closeMenu() {
    document.getElementById('sidebar').classList.remove('open');
    document.getElementById('scrim').classList.remove('show');
  }

   
  async function refreshSoap() {
    const pill = document.getElementById('soapPill');
    const text = document.getElementById('soapPillText');
    try {
      const s = await UF.api.soapStatus();
      pill.classList.toggle('ok', s.available);
      pill.classList.toggle('ko', !s.available);
      text.textContent = s.available ? 'Service SOAP : en ligne' : 'Service SOAP : hors ligne';
      pill.title = s.available ? 'WSDL : ' + s.wsdlUrl : s.message;
    } catch (e) {
      pill.classList.remove('ok'); pill.classList.add('ko');
      text.textContent = 'API REST : injoignable';
    }
  }
  UF.refreshSoap = refreshSoap;

  document.addEventListener('DOMContentLoaded', function () {
    UF.hydrateIcons(document);
    document.getElementById('menuBtn').addEventListener('click', function () {
      document.getElementById('sidebar').classList.add('open');
      document.getElementById('scrim').classList.add('show');
    });
    document.getElementById('scrim').addEventListener('click', closeMenu);
    window.addEventListener('hashchange', route);
    route();
    refreshSoap();
    setInterval(refreshSoap, 30000);
  });
})(window.UF);
