package tn.unifind.dao.impl;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import tn.unifind.config.Database;
import tn.unifind.dao.ReportDao;
import tn.unifind.dto.ReportFilter;
import tn.unifind.exception.DataAccessException;
import tn.unifind.model.Report;
import tn.unifind.model.ReportStatus;
import tn.unifind.model.ReportType;

 



public class ReportDaoImpl implements ReportDao {

    private static final String COLUMNS =
            "id, type, title, category, description, location, incident_date, "
          + "reporter_name, contact_email, contact_phone, status, created_at, updated_at";

    @Override
    public List<Report> findAll(ReportFilter f) {
        StringBuilder sql = new StringBuilder("SELECT " + COLUMNS + " FROM reports WHERE 1=1");
        List<String> params = new ArrayList<>();
        if (f != null) {
            if (f.getType() != null) { sql.append(" AND type = ?"); params.add(f.getType().name()); }
            if (f.getStatus() != null) { sql.append(" AND status = ?"); params.add(f.getStatus().name()); }
            if (notBlank(f.getCategory())) { sql.append(" AND category = ?"); params.add(f.getCategory().trim()); }
            if (notBlank(f.getLocation())) {
                sql.append(" AND location LIKE ? ESCAPE '\\\\'");
                params.add(like(f.getLocation()));
            }
            if (notBlank(f.getKeyword())) {
                sql.append(" AND (title LIKE ? ESCAPE '\\\\' OR description LIKE ? ESCAPE '\\\\'"
                         + " OR location LIKE ? ESCAPE '\\\\' OR category LIKE ? ESCAPE '\\\\')");
                String k = like(f.getKeyword());
                params.add(k); params.add(k); params.add(k); params.add(k);
            }
        }
        sql.append(" ORDER BY created_at DESC, id DESC");

        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setString(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                List<Report> list = new ArrayList<>();
                while (rs.next()) list.add(map(rs));
                return list;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la lecture des annonces.", e);
        }
    }

    @Override
    public Optional<Report> findById(long id) {
        String sql = "SELECT " + COLUMNS + " FROM reports WHERE id = ?";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la lecture de l'annonce " + id + ".", e);
        }
    }

    @Override
    public Report insert(Report r) {
        String sql = "INSERT INTO reports (type, title, category, description, location, incident_date, "
                   + "reporter_name, contact_email, contact_phone, status) VALUES (?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, r);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new DataAccessException("Aucun identifiant généré.", null);
                return findById(keys.getLong(1)).orElseThrow(
                        () -> new DataAccessException("Annonce créée mais introuvable.", null));
            }
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la création de l'annonce.", e);
        }
    }

    @Override
    public boolean update(Report r) {
        String sql = "UPDATE reports SET type=?, title=?, category=?, description=?, location=?, incident_date=?, "
                   + "reporter_name=?, contact_email=?, contact_phone=?, status=? WHERE id=?";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, r);
            ps.setLong(11, r.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la modification de l'annonce.", e);
        }
    }

    @Override
    public boolean updateStatus(long id, ReportStatus status) {
        String sql = "UPDATE reports SET status = ? WHERE id = ?";
        try (Connection c = Database.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setLong(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors du changement de statut.", e);
        }
    }

    @Override
    public boolean delete(long id) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM reports WHERE id = ?")) {
            ps.setLong(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors de la suppression de l'annonce.", e);
        }
    }

    @Override
    public Map<String, Long> countByTypeAndStatus() {
        String sql = "SELECT type, status, COUNT(*) AS n FROM reports GROUP BY type, status";
        Map<String, Long> out = new LinkedHashMap<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.put(rs.getString("type") + ":" + rs.getString("status"), rs.getLong("n"));
            return out;
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors du calcul des statistiques.", e);
        }
    }

    @Override
    public Map<String, Long> countByCategory() {
        String sql = "SELECT category, COUNT(*) AS n FROM reports GROUP BY category ORDER BY n DESC, category";
        Map<String, Long> out = new LinkedHashMap<>();
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.put(rs.getString("category"), rs.getLong("n"));
            return out;
        } catch (SQLException e) {
            throw new DataAccessException("Erreur lors du calcul des statistiques.", e);
        }
    }

     

    private static void bind(PreparedStatement ps, Report r) throws SQLException {
        ps.setString(1, r.getType().name());
        ps.setString(2, r.getTitle());
        ps.setString(3, r.getCategory());
        ps.setString(4, r.getDescription());
        ps.setString(5, r.getLocation());
        ps.setDate(6, Date.valueOf(r.getIncidentDate()));
        ps.setString(7, r.getReporterName());
        ps.setString(8, r.getContactEmail());
        if (r.getContactPhone() == null) ps.setNull(9, java.sql.Types.VARCHAR);
        else ps.setString(9, r.getContactPhone());
        ps.setString(10, r.getStatus().name());
    }

    private static Report map(ResultSet rs) throws SQLException {
        Report r = new Report();
        r.setId(rs.getLong("id"));
        r.setType(ReportType.valueOf(rs.getString("type")));
        r.setTitle(rs.getString("title"));
        r.setCategory(rs.getString("category"));
        r.setDescription(rs.getString("description"));
        r.setLocation(rs.getString("location"));
        r.setIncidentDate(rs.getDate("incident_date").toLocalDate());
        r.setReporterName(rs.getString("reporter_name"));
        r.setContactEmail(rs.getString("contact_email"));
        r.setContactPhone(rs.getString("contact_phone"));
        r.setStatus(ReportStatus.valueOf(rs.getString("status")));
        Timestamp created = rs.getTimestamp("created_at");
        Timestamp updated = rs.getTimestamp("updated_at");
        if (created != null) r.setCreatedAt(created.toLocalDateTime());
        if (updated != null) r.setUpdatedAt(updated.toLocalDateTime());
        return r;
    }

    private static boolean notBlank(String s) { return s != null && !s.isBlank(); }

     
    private static String like(String s) {
        String escaped = s.trim().replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + escaped + "%";
    }
}
