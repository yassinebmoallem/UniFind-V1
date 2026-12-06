package tn.unifind.dto;

import java.util.List;
import java.util.Map;
import tn.unifind.model.Report;

 
public class MatchCandidateDto {
    private Report report;
    private int score;
    private String level;
    private List<String> reasons;
    private String recommendation;
    private Map<String, Integer> breakdown;

    public Report getReport() { return report; }
    public void setReport(Report report) { this.report = report; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }
    public List<String> getReasons() { return reasons; }
    public void setReasons(List<String> reasons) { this.reasons = reasons; }
    public String getRecommendation() { return recommendation; }
    public void setRecommendation(String recommendation) { this.recommendation = recommendation; }
    public Map<String, Integer> getBreakdown() { return breakdown; }
    public void setBreakdown(Map<String, Integer> breakdown) { this.breakdown = breakdown; }
}
