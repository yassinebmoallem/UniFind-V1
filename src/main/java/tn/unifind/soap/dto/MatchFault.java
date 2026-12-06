package tn.unifind.soap.dto;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

 
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "MatchFault", namespace = "http://unifind.tn/matching", propOrder = {"code", "detail"})
public class MatchFault {
    private String code;
    private String detail;

    public MatchFault() { }
    public MatchFault(String code, String detail) { this.code = code; this.detail = detail; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }
}
