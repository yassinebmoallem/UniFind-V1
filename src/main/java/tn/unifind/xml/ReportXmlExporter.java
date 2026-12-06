package tn.unifind.xml;

import java.util.List;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import tn.unifind.exception.XmlProcessingException;
import tn.unifind.model.Report;

 
public class ReportXmlExporter {

    public String export(List<Report> reports) {
        try {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            Element root = doc.createElement("reports");
            doc.appendChild(root);
            for (Report r : reports) {
                Element e = doc.createElement("report");
                e.setAttribute("id", String.valueOf(r.getId()));
                e.setAttribute("type", r.getType().name());
                e.setAttribute("status", r.getStatus().name());
                text(doc, e, "title", r.getTitle());
                text(doc, e, "category", r.getCategory());
                text(doc, e, "description", r.getDescription());
                text(doc, e, "location", r.getLocation());
                text(doc, e, "incidentDate", r.getIncidentDate().toString());
                Element rep = doc.createElement("reporter");
                text(doc, rep, "name", r.getReporterName());
                text(doc, rep, "email", r.getContactEmail());
                if (r.getContactPhone() != null) text(doc, rep, "phone", r.getContactPhone());
                e.appendChild(rep);
                root.appendChild(e);
            }
            return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" + XPathEngine.serialize(root);
        } catch (Exception e) {
            throw new XmlProcessingException("Export XML impossible.", e);
        }
    }

    private static void text(Document doc, Element parent, String name, String value) {
        Element el = doc.createElement(name);
        el.setTextContent(value);
        parent.appendChild(el);
    }
}
