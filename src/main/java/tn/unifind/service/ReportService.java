package tn.unifind.service;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import tn.unifind.dao.ReportDao;
import tn.unifind.dto.ReportFilter;
import tn.unifind.dto.ReportRequest;
import tn.unifind.dto.StatsDto;
import tn.unifind.exception.ResourceNotFoundException;
import tn.unifind.exception.ValidationException;
import tn.unifind.model.Categories;
import tn.unifind.model.Report;
import tn.unifind.model.ReportStatus;
import tn.unifind.model.ReportType;

 
public class ReportService {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern PHONE = Pattern.compile("^[0-9+ ().-]{6,20}$");

    private final ReportDao dao;

    public ReportService(ReportDao dao) { this.dao = dao; }

    public List<Report> search(String type, String category, String location, String status, String keyword) {
        ReportFilter f = new ReportFilter();
        Map<String, String> errors = new LinkedHashMap<>();
        if (notBlank(type)) {
            f.setType(ReportType.parse(type));
            if (f.getType() == null) errors.put("type", "Valeurs possibles : LOST, FOUND.");
        }
        if (notBlank(status)) {
            f.setStatus(ReportStatus.parse(status));
            if (f.getStatus() == null) errors.put("status", "Valeurs possibles : OPEN, MATCHED, RESOLVED.");
        }
        if (!errors.isEmpty()) throw new ValidationException("Filtres invalides.", errors);
        if (notBlank(category)) f.setCategory(category);
        if (notBlank(location)) f.setLocation(location);
        if (notBlank(keyword)) f.setKeyword(keyword);
        return dao.findAll(f);
    }

    public List<Report> findAll() { return dao.findAll(null); }

    public Report get(long id) {
        return dao.findById(id).orElseThrow(
                () -> new ResourceNotFoundException("Annonce introuvable (id = " + id + ")."));
    }

    public Report create(ReportRequest req) {
        Report r = validateAndBuild(req);
        r.setId(null);
        if (r.getStatus() == null) r.setStatus(ReportStatus.OPEN);
        return dao.insert(r);
    }

    public Report update(long id, ReportRequest req) {
        Report existing = get(id);
        Report r = validateAndBuild(req);
        r.setId(id);
        if (r.getStatus() == null) r.setStatus(existing.getStatus());
        if (!dao.update(r)) throw new ResourceNotFoundException("Annonce introuvable (id = " + id + ").");
        return get(id);
    }

    public void delete(long id) {
        if (!dao.delete(id)) throw new ResourceNotFoundException("Annonce introuvable (id = " + id + ").");
    }

    public Report updateStatus(long id, String statusValue) {
        ReportStatus status = ReportStatus.parse(statusValue);
        if (status == null) {
            Map<String, String> e = new LinkedHashMap<>();
            e.put("status", "Valeurs possibles : OPEN, MATCHED, RESOLVED.");
            throw new ValidationException("Statut invalide.", e);
        }
        if (!dao.updateStatus(id, status)) throw new ResourceNotFoundException("Annonce introuvable (id = " + id + ").");
        return get(id);
    }

    public StatsDto stats() {
        Map<String, Long> counts = dao.countByTypeAndStatus();
        StatsDto s = new StatsDto();
        long total = 0, lost = 0, found = 0, open = 0, matched = 0, resolved = 0;
        for (Map.Entry<String, Long> e : counts.entrySet()) {
            String[] k = e.getKey().split(":");
            long n = e.getValue();
            total += n;
            if (k[0].equals("LOST")) lost += n; else found += n;
            if (k[1].equals("OPEN")) open += n;
            else if (k[1].equals("MATCHED")) matched += n;
            else resolved += n;
        }
        s.setTotal(total); s.setLost(lost); s.setFound(found);
        s.setOpen(open); s.setMatched(matched); s.setResolved(resolved);
        s.setByCategory(dao.countByCategory());
        List<Report> all = dao.findAll(null);
        s.setRecent(all.size() > 5 ? all.subList(0, 5) : all);
        return s;
    }

     

    private Report validateAndBuild(ReportRequest req) {
        if (req == null) throw new ValidationException("Corps de la requête manquant ou illisible.");
        Map<String, String> err = new LinkedHashMap<>();

        ReportType type = ReportType.parse(req.getType());
        if (type == null) err.put("type", "Le type est obligatoire (LOST ou FOUND).");

        String title = trim(req.getTitle());
        if (title.length() < 3 || title.length() > 100) err.put("title", "Le titre doit contenir entre 3 et 100 caractères.");

        String category = trim(req.getCategory());
        if (!Categories.isValid(category)) err.put("category", "Catégorie invalide.");

        String description = trim(req.getDescription());
        if (description.length() < 5 || description.length() > 1000)
            err.put("description", "La description doit contenir entre 5 et 1000 caractères.");

        String location = trim(req.getLocation());
        if (location.length() < 2 || location.length() > 100) err.put("location", "Le lieu doit contenir entre 2 et 100 caractères.");

        LocalDate date = null;
        try {
            date = LocalDate.parse(trim(req.getIncidentDate()));
            if (date.isAfter(LocalDate.now())) err.put("incidentDate", "La date ne peut pas être dans le futur.");
        } catch (DateTimeParseException e) {
            err.put("incidentDate", "Date invalide (format AAAA-MM-JJ).");
        }

        String name = trim(req.getReporterName());
        if (name.length() < 2 || name.length() > 100) err.put("reporterName", "Le nom doit contenir entre 2 et 100 caractères.");

        String email = trim(req.getContactEmail());
        if (email.length() > 150 || !EMAIL.matcher(email).matches()) err.put("contactEmail", "Adresse e-mail invalide.");

        String phone = trim(req.getContactPhone());
        if (!phone.isEmpty() && !PHONE.matcher(phone).matches()) err.put("contactPhone", "Numéro de téléphone invalide.");

        ReportStatus status = null;
        if (notBlank(req.getStatus())) {
            status = ReportStatus.parse(req.getStatus());
            if (status == null) err.put("status", "Statut invalide (OPEN, MATCHED, RESOLVED).");
        }

        if (!err.isEmpty()) throw new ValidationException("Les données de l'annonce sont invalides.", err);

        Report r = new Report();
        r.setType(type); r.setTitle(title); r.setCategory(category); r.setDescription(description);
        r.setLocation(location); r.setIncidentDate(date); r.setReporterName(name);
        r.setContactEmail(email); r.setContactPhone(phone.isEmpty() ? null : phone); r.setStatus(status);
        return r;
    }

    private static String trim(String s) { return s == null ? "" : s.trim(); }
    private static boolean notBlank(String s) { return s != null && !s.isBlank(); }
}
