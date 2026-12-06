package tn.unifind.soap.client;

import jakarta.xml.ws.BindingProvider;
import jakarta.xml.ws.Service;
import jakarta.xml.ws.WebServiceException;
import java.net.MalformedURLException;
import java.net.URL;
import javax.xml.namespace.QName;
import tn.unifind.exception.SoapUnavailableException;
import tn.unifind.soap.MatchingService;
import tn.unifind.soap.dto.InvalidMatchRequestException;
import tn.unifind.soap.dto.MatchResult;
import tn.unifind.soap.dto.ReportMatchInput;

 






public class MatchingClient {

    private static final QName SERVICE_NAME = new QName(MatchingService.NAMESPACE, "MatchingService");
    private static final QName PORT_NAME = new QName(MatchingService.NAMESPACE, "MatchingServicePort");

    private final String wsdlUrl;
    private MatchingService port;    

    public MatchingClient(String wsdlUrl) { this.wsdlUrl = wsdlUrl; }

    public String getWsdlUrl() { return wsdlUrl; }

     
    public String getEndpointUrl() { return wsdlUrl.endsWith("?wsdl") ? wsdlUrl.substring(0, wsdlUrl.length() - 5) : wsdlUrl; }

    private synchronized MatchingService port() {
        if (port == null) {
            try {
                Service service = Service.create(new URL(wsdlUrl), SERVICE_NAME);
                MatchingService p = service.getPort(PORT_NAME, MatchingService.class);
                BindingProvider bp = (BindingProvider) p;
                bp.getRequestContext().put("jakarta.xml.ws.client.connectionTimeout", 3000);
                bp.getRequestContext().put("jakarta.xml.ws.client.receiveTimeout", 10000);
                port = p;
            } catch (MalformedURLException | WebServiceException e) {
                throw new SoapUnavailableException(
                        "Le service SOAP de correspondance est indisponible (" + wsdlUrl + "). Vérifiez qu'il est démarré.", e);
            }
        }
        return port;
    }

     
    public MatchResult compare(ReportMatchInput lost, ReportMatchInput found) {
        try {
            return port().compareReports(lost, found);
        } catch (InvalidMatchRequestException e) {
            throw new SoapUnavailableException("Le service SOAP a refusé la comparaison : " + e.getMessage(), e);
        } catch (WebServiceException e) {
            resetPort();
            throw new SoapUnavailableException(
                    "Échec de l'appel au service SOAP de correspondance. Vérifiez qu'il est démarré.", e);
        }
    }

     
    public String ping() {
        try {
            return port().ping();
        } catch (WebServiceException e) {
            resetPort();
            throw new SoapUnavailableException("Service SOAP injoignable.", e);
        }
    }

    private synchronized void resetPort() { port = null; }
}
