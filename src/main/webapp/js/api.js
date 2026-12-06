 
window.UF = window.UF || {};
(function (UF) {
  function ApiError(status, message, fieldErrors) {
    this.status = status; this.message = message; this.fieldErrors = fieldErrors || null;
  }
  ApiError.prototype = Object.create(Error.prototype);
  UF.ApiError = ApiError;

  function qs(params) {
    const p = new URLSearchParams();
    Object.keys(params || {}).forEach(function (k) {
      const v = params[k];
      if (v !== undefined && v !== null && String(v).trim() !== '') p.append(k, String(v).trim());
    });
    const s = p.toString();
    return s ? '?' + s : '';
  }

  async function request(method, path, body, expectText) {
    let res;
    try {
      res = await fetch('api/' + path, {
        method: method,
        headers: Object.assign({ Accept: expectText ? 'application/xml' : 'application/json' },
          body !== undefined ? { 'Content-Type': 'application/json' } : {}),
        body: body !== undefined ? JSON.stringify(body) : undefined
      });
    } catch (e) {
      throw new ApiError(0, "Impossible de joindre l'API REST. Vérifiez que Tomcat est démarré.");
    }
    if (res.status === 204) return null;
    const isJson = (res.headers.get('content-type') || '').indexOf('json') >= 0;
    const data = isJson ? await res.json() : await res.text();
    if (!res.ok) {
      const msg = isJson && data && data.message ? data.message : 'Erreur ' + res.status;
      throw new ApiError(res.status, msg, isJson && data ? data.fieldErrors : null);
    }
    return data;
  }

  UF.api = {
    qs: qs,
    listReports: function (f) { return request('GET', 'reports' + qs(f)); },
    getReport: function (id) { return request('GET', 'reports/' + id); },
    createReport: function (b) { return request('POST', 'reports', b); },
    updateReport: function (id, b) { return request('PUT', 'reports/' + id, b); },
    deleteReport: function (id) { return request('DELETE', 'reports/' + id); },
    setStatus: function (id, status) { return request('PATCH', 'reports/' + id + '/status', { status: status }); },
    matches: function (id) { return request('GET', 'reports/' + id + '/matches'); },
    stats: function () { return request('GET', 'stats'); },
    meta: function () { return request('GET', 'meta'); },
    soapStatus: function () { return request('GET', 'soap/status'); },
    xmlValidate: function (source) { return request('GET', 'xml/validate' + qs({ source: source })); },
    xmlQueries: function () { return request('GET', 'xml/queries'); },
    xpath: function (p) { return request('GET', 'xml/xpath' + qs(p)); },
    xmlDocument: function (source) { return request('GET', 'xml/document' + qs({ source: source }), undefined, true); },
    xmlSchema: function () { return request('GET', 'xml/schema', undefined, true); }
  };

   
  let metaPromise = null;
  UF.getMeta = function () {
    if (!metaPromise) metaPromise = UF.api.meta().catch(function (e) { metaPromise = null; throw e; });
    return metaPromise;
  };
})(window.UF);
