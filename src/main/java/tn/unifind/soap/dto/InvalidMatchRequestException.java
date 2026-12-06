package tn.unifind.soap.dto;

import jakarta.xml.ws.WebFault;

 
@WebFault(name = "InvalidMatchRequest", targetNamespace = "http://unifind.tn/matching")
public class InvalidMatchRequestException extends Exception {

    private final MatchFault faultInfo;

    public InvalidMatchRequestException(String message, MatchFault faultInfo) {
        super(message);
        this.faultInfo = faultInfo;
    }

    public InvalidMatchRequestException(String message, MatchFault faultInfo, Throwable cause) {
        super(message, cause);
        this.faultInfo = faultInfo;
    }

    public MatchFault getFaultInfo() { return faultInfo; }
}
