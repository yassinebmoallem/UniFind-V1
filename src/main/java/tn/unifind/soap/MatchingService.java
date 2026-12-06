package tn.unifind.soap;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import tn.unifind.soap.dto.InvalidMatchRequestException;
import tn.unifind.soap.dto.MatchResult;
import tn.unifind.soap.dto.ReportMatchInput;

 




@WebService(name = "MatchingService", targetNamespace = MatchingService.NAMESPACE)
public interface MatchingService {

    String NAMESPACE = "http://unifind.tn/matching";

     
    @WebMethod(operationName = "compareReports")
    @WebResult(name = "matchResult")
    MatchResult compareReports(
            @WebParam(name = "lost") ReportMatchInput lost,
            @WebParam(name = "found") ReportMatchInput found) throws InvalidMatchRequestException;

     
    @WebMethod(operationName = "ping")
    @WebResult(name = "status")
    String ping();
}
