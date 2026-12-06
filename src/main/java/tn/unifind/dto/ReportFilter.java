package tn.unifind.dto;

import tn.unifind.model.ReportStatus;
import tn.unifind.model.ReportType;

 
public class ReportFilter {
    private ReportType type;
    private String category;
    private String location;
    private ReportStatus status;
    private String keyword;

    public ReportType getType() { return type; }
    public void setType(ReportType type) { this.type = type; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public ReportStatus getStatus() { return status; }
    public void setStatus(ReportStatus status) { this.status = status; }
    public String getKeyword() { return keyword; }
    public void setKeyword(String keyword) { this.keyword = keyword; }
}
