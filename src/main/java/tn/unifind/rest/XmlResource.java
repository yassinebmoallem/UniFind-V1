package tn.unifind.rest;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import java.util.List;
import tn.unifind.config.AppContext;
import tn.unifind.dto.XPathQueryInfo;
import tn.unifind.dto.XPathResultDto;
import tn.unifind.dto.XmlValidationResult;
import tn.unifind.xml.XmlSource;
import tn.unifind.xml.XmlToolsService;

 
@Path("/xml")
@Produces(MediaType.APPLICATION_JSON)
public class XmlResource {

    private final XmlToolsService xml = AppContext.xmlService();

     
    @GET
    @Path("validate")
    public XmlValidationResult validate(@QueryParam("source") String source) {
        return xml.validate(XmlSource.parse(source));
    }

     
    @GET
    @Path("queries")
    public List<XPathQueryInfo> queries() {
        return xml.listQueries();
    }

     
    @GET
    @Path("xpath")
    public XPathResultDto xpath(@QueryParam("query") String query,
                                @QueryParam("param") String param,
                                @QueryParam("expression") String expression,
                                @QueryParam("source") String source) {
        XmlSource src = XmlSource.parse(source);
        if (expression != null && !expression.isBlank()) return xml.runCustom(src, expression);
        return xml.runPredefined(src, query, param);
    }

    @GET
    @Path("document")
    @Produces(MediaType.APPLICATION_XML + "; charset=UTF-8")
    public String document(@QueryParam("source") String source) {
        return xml.getDocument(XmlSource.parse(source));
    }

    @GET
    @Path("schema")
    @Produces(MediaType.APPLICATION_XML + "; charset=UTF-8")
    public String schema() {
        return xml.getSchema();
    }
}
