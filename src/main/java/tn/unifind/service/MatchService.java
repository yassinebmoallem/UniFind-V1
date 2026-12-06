package tn.unifind.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import tn.unifind.dao.ReportDao;
import tn.unifind.dto.MatchCandidateDto;
import tn.unifind.dto.MatchResponseDto;
import tn.unifind.dto.ReportFilter;
import tn.unifind.model.Report;
import tn.unifind.model.ReportStatus;
import tn.unifind.model.ReportType;
import tn.unifind.soap.client.MatchingClient;
import tn.unifind.soap.dto.MatchResult;
import tn.unifind.soap.dto.ReportMatchInput;

 



public class MatchService {

    private final ReportService reportService;
    private final ReportDao dao;
    private final MatchingClient client;

    public MatchService(ReportService reportService, ReportDao dao, MatchingClient client) {
        this.reportService = reportService; this.dao = dao; this.client = client;
    }

    public MatchResponseDto findMatches(long id, int minScore, int limit) {
        Report source = reportService.get(id);

        ReportFilter filter = new ReportFilter();
        filter.setType(source.getType().opposite());
        List<Report> pool = new ArrayList<>();
        for (Report r : dao.findAll(filter)) {
            if (r.getStatus() != ReportStatus.RESOLVED) pool.add(r);    
        }

        List<MatchCandidateDto> candidates = new ArrayList<>();
        for (Report other : pool) {
            Report lost = source.getType() == ReportType.LOST ? source : other;
            Report found = source.getType() == ReportType.FOUND ? source : other;
            MatchResult result = client.compare(toInput(lost), toInput(found));    
            if (result.getSimilarityScore() >= minScore) candidates.add(toCandidate(other, result));
        }
        candidates.sort(Comparator.comparingInt(MatchCandidateDto::getScore).reversed()
                .thenComparing(c -> c.getReport().getId()));

        MatchResponseDto out = new MatchResponseDto();
        out.setReport(source);
        out.setSource("Service SOAP MatchingService");
        out.setSoapEndpoint(client.getEndpointUrl());
        out.setCompared(pool.size());
        List<MatchCandidateDto> limited = candidates.size() > limit ? candidates.subList(0, limit) : candidates;
        out.setCandidates(limited);
        out.setCount(limited.size());
        return out;
    }

    private static ReportMatchInput toInput(Report r) {
        return new ReportMatchInput(r.getId(), r.getType().name(), r.getTitle(), r.getCategory(),
                r.getLocation(), r.getIncidentDate().toString(), r.getDescription());
    }

    private static MatchCandidateDto toCandidate(Report other, MatchResult res) {
        MatchCandidateDto c = new MatchCandidateDto();
        c.setReport(other);
        c.setScore(res.getSimilarityScore());
        c.setLevel(res.getMatchLevel().name());
        c.setReasons(res.getReasons());
        c.setRecommendation(res.getRecommendation());
        Map<String, Integer> b = new LinkedHashMap<>();
        b.put("category", res.getCategoryPoints());
        b.put("location", res.getLocationPoints());
        b.put("date", res.getDatePoints());
        b.put("description", res.getDescriptionPoints());
        c.setBreakdown(b);
        return c;
    }
}
