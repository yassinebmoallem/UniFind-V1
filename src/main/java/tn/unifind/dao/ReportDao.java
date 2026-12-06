package tn.unifind.dao;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import tn.unifind.dto.ReportFilter;
import tn.unifind.model.Report;
import tn.unifind.model.ReportStatus;

 
public interface ReportDao {
    List<Report> findAll(ReportFilter filter);
    Optional<Report> findById(long id);
    Report insert(Report report);
    boolean update(Report report);
    boolean updateStatus(long id, ReportStatus status);
    boolean delete(long id);
     
    Map<String, Long> countByTypeAndStatus();
    Map<String, Long> countByCategory();
}
