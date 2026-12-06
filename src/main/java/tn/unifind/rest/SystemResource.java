package tn.unifind.rest;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import java.util.Arrays;
import tn.unifind.config.AppContext;
import tn.unifind.dto.MetaDto;
import tn.unifind.dto.SoapStatusDto;
import tn.unifind.dto.StatsDto;
import tn.unifind.exception.SoapUnavailableException;
import tn.unifind.model.Categories;
import tn.unifind.model.ReportStatus;
import tn.unifind.model.ReportType;
import tn.unifind.soap.client.MatchingClient;

 
@Path("/")
@Produces(MediaType.APPLICATION_JSON)
public class SystemResource {

    @GET
    @Path("stats")
    public StatsDto stats() {
        return AppContext.reportService().stats();
    }

    @GET
    @Path("meta")
    public MetaDto meta() {
        return new MetaDto(Categories.ALL,
                Arrays.stream(ReportType.values()).map(Enum::name).toList(),
                Arrays.stream(ReportStatus.values()).map(Enum::name).toList());
    }

     
    @GET
    @Path("soap/status")
    public SoapStatusDto soapStatus() {
        MatchingClient client = AppContext.matchingClient();
        try {
            return new SoapStatusDto(true, client.getWsdlUrl(), client.ping());
        } catch (SoapUnavailableException e) {
            return new SoapStatusDto(false, client.getWsdlUrl(), e.getMessage());
        }
    }
}
