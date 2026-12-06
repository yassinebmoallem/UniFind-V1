package tn.unifind.dto;

import java.util.List;
import tn.unifind.model.Report;

 
public class MatchResponseDto {
    private Report report;
    private String source;
    private String soapEndpoint;
    private int compared;
    private int count;
    private List<MatchCandidateDto> candidates;

    public Report getReport() { return report; }
    public void setReport(Report report) { this.report = report; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getSoapEndpoint() { return soapEndpoint; }
    public void setSoapEndpoint(String soapEndpoint) { this.soapEndpoint = soapEndpoint; }
    public int getCompared() { return compared; }
    public void setCompared(int compared) { this.compared = compared; }
    public int getCount() { return count; }
    public void setCount(int count) { this.count = count; }
    public List<MatchCandidateDto> getCandidates() { return candidates; }
    public void setCandidates(List<MatchCandidateDto> candidates) { this.candidates = candidates; }
}
