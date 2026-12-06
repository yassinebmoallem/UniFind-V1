package tn.unifind.soap.dto;

import jakarta.xml.bind.annotation.XmlEnum;
import jakarta.xml.bind.annotation.XmlType;

 
@XmlType(name = "MatchLevel", namespace = "http://unifind.tn/matching")
@XmlEnum
public enum MatchLevel {
    HIGH, MEDIUM, LOW;

     
    public static MatchLevel fromScore(int score) {
        if (score >= 75) return HIGH;
        if (score >= 50) return MEDIUM;
        return LOW;
    }
}
