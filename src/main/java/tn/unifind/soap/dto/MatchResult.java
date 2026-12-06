package tn.unifind.soap.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlElementWrapper;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import java.util.ArrayList;
import java.util.List;

 
@XmlRootElement(name = "MatchResult", namespace = "http://unifind.tn/matching")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "MatchResult", namespace = "http://unifind.tn/matching",
         propOrder = {"similarityScore", "matchLevel", "categoryPoints", "locationPoints",
                      "datePoints", "descriptionPoints", "reasons", "recommendation"})
public class MatchResult {

    private int similarityScore;           
    private MatchLevel matchLevel;
    private int categoryPoints;            
    private int locationPoints;            
    private int datePoints;                
    private int descriptionPoints;         

    @XmlElementWrapper(name = "reasons")
    @XmlElement(name = "reason")
    private List<String> reasons = new ArrayList<>();

    private String recommendation;

    public MatchResult() { }

    public int getSimilarityScore() { return similarityScore; }
    public void setSimilarityScore(int similarityScore) { this.similarityScore = similarityScore; }
    public MatchLevel getMatchLevel() { return matchLevel; }
    public void setMatchLevel(MatchLevel matchLevel) { this.matchLevel = matchLevel; }
    public int getCategoryPoints() { return categoryPoints; }
    public void setCategoryPoints(int categoryPoints) { this.categoryPoints = categoryPoints; }
    public int getLocationPoints() { return locationPoints; }
    public void setLocationPoints(int locationPoints) { this.locationPoints = locationPoints; }
    public int getDatePoints() { return datePoints; }
    public void setDatePoints(int datePoints) { this.datePoints = datePoints; }
    public int getDescriptionPoints() { return descriptionPoints; }
    public void setDescriptionPoints(int descriptionPoints) { this.descriptionPoints = descriptionPoints; }
    public List<String> getReasons() { return reasons; }
    public void setReasons(List<String> reasons) { this.reasons = reasons; }
    public String getRecommendation() { return recommendation; }
    public void setRecommendation(String recommendation) { this.recommendation = recommendation; }
}
