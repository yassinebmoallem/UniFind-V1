package tn.unifind.soap;

import jakarta.jws.WebService;
import tn.unifind.soap.dto.InvalidMatchRequestException;
import tn.unifind.soap.dto.MatchFault;
import tn.unifind.soap.dto.MatchResult;
import tn.unifind.soap.dto.ReportMatchInput;

 
@WebService(serviceName = "MatchingService", portName = "MatchingServicePort",
            endpointInterface = "tn.unifind.soap.MatchingService",
            targetNamespace = MatchingService.NAMESPACE)
public class MatchingServiceImpl implements MatchingService {

    private final MatchingEngine engine = new MatchingEngine();

    @Override
    public MatchResult compareReports(ReportMatchInput lost, ReportMatchInput found)
            throws InvalidMatchRequestException {
        try {
            return engine.compare(lost, found);
        } catch (IllegalArgumentException e) {
            throw new InvalidMatchRequestException(e.getMessage(),
                    new MatchFault("INVALID_REQUEST", e.getMessage()), e);
        }
    }

    @Override
    public String ping() {
        return "UniFind MatchingService OK";
    }
}
