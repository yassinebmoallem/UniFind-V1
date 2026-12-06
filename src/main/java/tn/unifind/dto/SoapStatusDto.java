package tn.unifind.dto;

 
public class SoapStatusDto {
    private boolean available;
    private String wsdlUrl;
    private String message;

    public SoapStatusDto() { }
    public SoapStatusDto(boolean available, String wsdlUrl, String message) {
        this.available = available; this.wsdlUrl = wsdlUrl; this.message = message;
    }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
    public String getWsdlUrl() { return wsdlUrl; }
    public void setWsdlUrl(String wsdlUrl) { this.wsdlUrl = wsdlUrl; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
