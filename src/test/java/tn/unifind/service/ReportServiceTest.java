package tn.unifind.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import tn.unifind.dao.ReportDao;
import tn.unifind.dto.ReportFilter;
import tn.unifind.dto.ReportRequest;
import tn.unifind.dto.StatsDto;
import tn.unifind.exception.ResourceNotFoundException;
import tn.unifind.exception.ValidationException;
import tn.unifind.model.Report;
import tn.unifind.model.ReportStatus;
import tn.unifind.model.ReportType;

 
class ReportServiceTest {

     
    static class InMemoryDao implements ReportDao {
        final Map<Long, Report> data = new LinkedHashMap<>();
        long seq = 0;

        public List<Report> findAll(ReportFilter f) {
            List<Report> out = new ArrayList<>();
            for (Report r : data.values()) {
                if (f != null && f.getType() != null && r.getType() != f.getType()) continue;
                if (f != null && f.getStatus() != null && r.getStatus() != f.getStatus()) continue;
                out.add(r);
            }
            return out;
        }
        public Optional<Report> findById(long id) { return Optional.ofNullable(data.get(id)); }
        public Report insert(Report r) {
            r.setId(++seq); r.setCreatedAt(LocalDateTime.now()); data.put(r.getId(), r); return r;
        }
        public boolean update(Report r) { return data.replace(r.getId(), r) != null; }
        public boolean updateStatus(long id, ReportStatus s) {
            Report r = data.get(id); if (r == null) return false; r.setStatus(s); return true;
        }
        public boolean delete(long id) { return data.remove(id) != null; }
        public Map<String, Long> countByTypeAndStatus() {
            Map<String, Long> m = new LinkedHashMap<>();
            for (Report r : data.values()) m.merge(r.getType() + ":" + r.getStatus(), 1L, Long::sum);
            return m;
        }
        public Map<String, Long> countByCategory() {
            Map<String, Long> m = new LinkedHashMap<>();
            for (Report r : data.values()) m.merge(r.getCategory(), 1L, Long::sum);
            return m;
        }
    }

    private ReportService service;

    @BeforeEach
    void setUp() { service = new ReportService(new InMemoryDao()); }

    private static ReportRequest valid(String type) {
        ReportRequest q = new ReportRequest();
        q.setType(type); q.setTitle("Portefeuille noir"); q.setCategory("Accessoires");
        q.setDescription("Portefeuille en cuir noir."); q.setLocation("Bibliothèque");
        q.setIncidentDate(LocalDate.now().minusDays(1).toString());
        q.setReporterName("Étudiant démo"); q.setContactEmail("demo@example.com");
        return q;
    }

    @Test
    void createAssignsIdAndDefaultStatusOpen() {
        Report r = service.create(valid("lost"));
        assertNotNull(r.getId());
        assertEquals(ReportType.LOST, r.getType());
        assertEquals(ReportStatus.OPEN, r.getStatus());
        assertNull(r.getContactPhone());
    }

    @Test
    void invalidInputReportsEveryBadField() {
        ReportRequest q = new ReportRequest();
        q.setType("X"); q.setTitle("a"); q.setCategory("Bijoux"); q.setDescription("");
        q.setIncidentDate("2999-01-01"); q.setContactEmail("nope"); q.setContactPhone("abc");
        ValidationException ex = assertThrows(ValidationException.class, () -> service.create(q));
        for (String f : List.of("type", "title", "category", "description", "location",
                "incidentDate", "reporterName", "contactEmail", "contactPhone")) {
            assertTrue(ex.getFieldErrors().containsKey(f), "missing error for " + f);
        }
    }

    @Test
    void nullBodyIsRejected() {
        assertThrows(ValidationException.class, () -> service.create(null));
    }

    @Test
    void getUpdateDeleteOfUnknownReportGiveNotFound() {
        assertThrows(ResourceNotFoundException.class, () -> service.get(99));
        assertThrows(ResourceNotFoundException.class, () -> service.update(99, valid("LOST")));
        assertThrows(ResourceNotFoundException.class, () -> service.delete(99));
        assertThrows(ResourceNotFoundException.class, () -> service.updateStatus(99, "MATCHED"));
    }

    @Test
    void updateKeepsStatusWhenNotProvided() {
        Report r = service.create(valid("LOST"));
        service.updateStatus(r.getId(), "MATCHED");
        ReportRequest q = valid("LOST"); q.setTitle("Portefeuille marron");
        Report u = service.update(r.getId(), q);
        assertEquals("Portefeuille marron", u.getTitle());
        assertEquals(ReportStatus.MATCHED, u.getStatus());
    }

    @Test
    void statusChangeAndInvalidStatus() {
        Report r = service.create(valid("FOUND"));
        assertEquals(ReportStatus.RESOLVED, service.updateStatus(r.getId(), "resolved").getStatus());
        assertThrows(ValidationException.class, () -> service.updateStatus(r.getId(), "DONE"));
    }

    @Test
    void invalidFilterValuesAreRejected() {
        assertThrows(ValidationException.class, () -> service.search("BAD", null, null, null, null));
        assertThrows(ValidationException.class, () -> service.search(null, null, null, "BAD", null));
    }

    @Test
    void statsAreComputedFromStoredData() {
        service.create(valid("LOST"));
        service.create(valid("FOUND"));
        Report third = service.create(valid("LOST"));
        service.updateStatus(third.getId(), "MATCHED");
        StatsDto s = service.stats();
        assertEquals(3, s.getTotal());
        assertEquals(2, s.getLost());
        assertEquals(1, s.getFound());
        assertEquals(2, s.getOpen());
        assertEquals(1, s.getMatched());
        assertEquals(3, s.getRecent().size());
    }
}
