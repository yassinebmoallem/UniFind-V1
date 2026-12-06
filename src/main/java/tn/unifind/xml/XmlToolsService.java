package tn.unifind.xml;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import tn.unifind.dto.XPathQueryInfo;
import tn.unifind.dto.XPathResultDto;
import tn.unifind.dto.XmlValidationResult;
import tn.unifind.model.Report;
import tn.unifind.service.ReportService;

 



public class XmlToolsService {

    public static final String XML_RESOURCE = "reports.xml";

    private final ReportService reportService;
    private final XmlValidator validator = new XmlValidator();
    private final XPathEngine xpath = new XPathEngine();
    private final ReportXmlExporter exporter = new ReportXmlExporter();

    public XmlToolsService(ReportService reportService) { this.reportService = reportService; }

     
    public String getDocument(XmlSource source) {
        if (source == XmlSource.DATABASE) {
            List<Report> reports = reportService.findAll();
            return exporter.export(reports);
        }
        return readResource(XML_RESOURCE);
    }

    public String getSchema() { return readResource(XmlValidator.XSD_RESOURCE); }

    public XmlValidationResult validate(XmlSource source) {
        String xml = getDocument(source);
        XmlValidationResult result = validator.validate(xml, label(source));
        try {
            result.setReportCount(XPathEngine.parse(xml).getElementsByTagName("report").getLength());
        } catch (RuntimeException e) {
            result.setReportCount(0);       
        }
        return result;
    }

    public List<XPathQueryInfo> listQueries() { return xpath.listQueries(); }

    public XPathResultDto runPredefined(XmlSource source, String queryName, String param) {
        return xpath.runPredefined(getDocument(source), queryName, param, label(source));
    }

    public XPathResultDto runCustom(XmlSource source, String expression) {
        return xpath.runCustom(getDocument(source), expression, label(source));
    }

    private static String label(XmlSource s) {
        return s == XmlSource.DATABASE ? "Export de la base MySQL" : "Fichier reports.xml";
    }

    private static String readResource(String name) {
        try (InputStream in = XmlToolsService.class.getClassLoader().getResourceAsStream(name)) {
            if (in == null) throw new IllegalStateException("Ressource introuvable : " + name);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            in.transferTo(out);
            return out.toString(StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Lecture impossible de " + name, e);
        }
    }
}
