package tn.unifind.soap.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;

 
@XmlRootElement(name = "ReportMatchInput", namespace = "http://unifind.tn/matching")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ReportMatchInput", namespace = "http://unifind.tn/matching",
         propOrder = {"reportId", "type", "title", "category", "location", "incidentDate", "description"})
public class ReportMatchInput {

    private Long reportId;
    private String type;           
    private String title;
    private String category;
    private String location;
    private String incidentDate;   
    private String description;

    public ReportMatchInput() { }

    public ReportMatchInput(Long reportId, String type, String title, String category,
                            String location, String incidentDate, String description) {
        this.reportId = reportId; this.type = type; this.title = title; this.category = category;
        this.location = location; this.incidentDate = incidentDate; this.description = description;
    }

    public Long getReportId() { return reportId; }
    public void setReportId(Long reportId) { this.reportId = reportId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getIncidentDate() { return incidentDate; }
    public void setIncidentDate(String incidentDate) { this.incidentDate = incidentDate; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
