package tn.unifind.rest;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.List;
import tn.unifind.config.AppContext;
import tn.unifind.dto.MatchResponseDto;
import tn.unifind.dto.ReportRequest;
import tn.unifind.dto.StatusUpdateRequest;
import tn.unifind.exception.ValidationException;
import tn.unifind.model.Report;
import tn.unifind.service.MatchService;
import tn.unifind.service.ReportService;

 
@Path("/reports")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ReportResource {

    private final ReportService reports = AppContext.reportService();
    private final MatchService matches = AppContext.matchService();

     
    @GET
    public List<Report> list(@QueryParam("type") String type,
                             @QueryParam("category") String category,
                             @QueryParam("location") String location,
                             @QueryParam("status") String status,
                             @QueryParam("q") String q) {
        return reports.search(type, category, location, status, q);
    }

    @GET
    @Path("/{id}")
    public Report get(@PathParam("id") String id) {
        return reports.get(RestSupport.parseId(id));
    }

    @POST
    public Response create(ReportRequest body, @Context UriInfo uriInfo) {
        Report created = reports.create(body);
        URI location = uriInfo.getAbsolutePathBuilder().path(String.valueOf(created.getId())).build();
        return Response.created(location).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    public Report update(@PathParam("id") String id, ReportRequest body) {
        return reports.update(RestSupport.parseId(id), body);
    }

    @DELETE
    @Path("/{id}")
    public Response delete(@PathParam("id") String id) {
        reports.delete(RestSupport.parseId(id));
        return Response.noContent().build();
    }

    @PATCH
    @Path("/{id}/status")
    public Report updateStatus(@PathParam("id") String id, StatusUpdateRequest body) {
        if (body == null) throw new ValidationException("Corps de la requête manquant ou illisible.");
        return reports.updateStatus(RestSupport.parseId(id), body.getStatus());
    }

     
    @GET
    @Path("/{id}/matches")
    public MatchResponseDto findMatches(@PathParam("id") String id,
                                        @QueryParam("minScore") String minScore,
                                        @QueryParam("limit") String limit) {
        return matches.findMatches(RestSupport.parseId(id),
                RestSupport.parseInt(minScore, 0, 0, 100, "minScore"),
                RestSupport.parseInt(limit, 10, 1, 50, "limit"));
    }
}
