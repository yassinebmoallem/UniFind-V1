package tn.unifind.xml;

import java.io.StringReader;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.xml.XMLConstants;
import javax.xml.namespace.QName;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathExpression;
import javax.xml.xpath.XPathExpressionException;
import javax.xml.xpath.XPathFactory;
import org.w3c.dom.Document;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;
import tn.unifind.dto.XPathQueryInfo;
import tn.unifind.dto.XPathResultDto;
import tn.unifind.exception.ValidationException;
import tn.unifind.exception.XmlProcessingException;

 




public class XPathEngine {

    private static final String LOWER = "'abcdefghijklmnopqrstuvwxyz'";
    private static final String UPPER = "'ABCDEFGHIJKLMNOPQRSTUVWXYZ'";

    private static final Map<String, XPathQueryInfo> QUERIES = new LinkedHashMap<>();
    static {
        add("LOST", "Toutes les annonces LOST (objets perdus)", "/reports/report[@type='LOST']", null);
        add("FOUND", "Toutes les annonces FOUND (objets trouvés)", "/reports/report[@type='FOUND']", null);
        add("LIBRARY", "Annonces de la bibliothèque universitaire", "/reports/report[contains(translate(location," + UPPER + "," + LOWER + "),'biblioth')]", null);
        add("OPEN", "Annonces au statut OPEN", "/reports/report[@status='OPEN']", null);
        add("BY_CATEGORY", "Annonces d'une catégorie donnée", "/reports/report[category=$param]", "Catégorie");
        add("BY_LOCATION", "Annonces dont le lieu contient un texte",
                "/reports/report[contains(translate(location," + UPPER + "," + LOWER + "),translate($param," + UPPER + "," + LOWER + "))]",
                "Texte du lieu");
        add("COUNT_LOST", "Nombre d'annonces LOST (fonction count)", "count(/reports/report[@type='LOST'])", null);
    }

    private static void add(String name, String label, String expr, String paramLabel) {
        QUERIES.put(name, new XPathQueryInfo(name, label, expr, paramLabel));
    }

    public List<XPathQueryInfo> listQueries() { return new ArrayList<>(QUERIES.values()); }

     
    public XPathResultDto runPredefined(String xml, String queryName, String param, String sourceLabel) {
        XPathQueryInfo q = QUERIES.get(queryName == null ? "" : queryName.trim().toUpperCase(java.util.Locale.ROOT));
        if (q == null) throw new ValidationException("Requête XPath inconnue : " + queryName);
        if (q.getParamLabel() != null && (param == null || param.isBlank())) {
            throw new ValidationException("Le paramètre « " + q.getParamLabel() + " » est obligatoire pour cette requête.");
        }
        XPathResultDto dto = evaluate(xml, q.getExpression(), param == null ? "" : param.trim());
        dto.setQuery(q.getName());
        dto.setSource(sourceLabel);
        return dto;
    }

     
    public XPathResultDto runCustom(String xml, String expression, String sourceLabel) {
        if (expression == null || expression.isBlank()) throw new ValidationException("L'expression XPath est vide.");
        XPathResultDto dto = evaluate(xml, expression.trim(), "");
        dto.setQuery("CUSTOM");
        dto.setSource(sourceLabel);
        return dto;
    }

     

    XPathResultDto evaluate(String xml, String expression, String param) {
        Document doc = parse(xml);
        XPath xpath;
        XPathExpression compiled;
        try {
            XPathFactory factory = XPathFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            xpath = factory.newXPath();
            xpath.setXPathVariableResolver(name -> "param".equals(name.getLocalPart()) ? param : null);
            compiled = xpath.compile(expression);
        } catch (XPathExpressionException | javax.xml.xpath.XPathFactoryConfigurationException e) {
            throw new XmlProcessingException("Expression XPath invalide : " + rootMessage(e), e);
        }

        XPathResultDto dto = new XPathResultDto();
        dto.setExpression(expression);
        try {
            NodeList nodes = (NodeList) compiled.evaluate(doc, XPathConstants.NODESET);
            for (int i = 0; i < nodes.getLength(); i++) dto.getResults().add(toItem(nodes.item(i)));
        } catch (XPathExpressionException nodesetFailed) {
             
            try {
                String value = compiled.evaluate(doc);
                XPathResultDto.Item item = new XPathResultDto.Item();
                item.setNodeName("valeur");
                item.setText(value);
                dto.getResults().add(item);
            } catch (XPathExpressionException e) {
                throw new XmlProcessingException("Évaluation XPath impossible : " + rootMessage(e), e);
            }
        }
        dto.setCount(dto.getResults().size());
        return dto;
    }

    private static XPathResultDto.Item toItem(Node n) {
        XPathResultDto.Item item = new XPathResultDto.Item();
        item.setNodeName(n.getNodeName());
        item.setText(n.getTextContent() == null ? "" : n.getTextContent().trim());
        if (n.getNodeType() == Node.ELEMENT_NODE) {
            org.w3c.dom.Element e = (org.w3c.dom.Element) n;
            if (e.hasAttribute("id")) item.setId(e.getAttribute("id"));
            NodeList titles = e.getElementsByTagName("title");
            if (e.getNodeName().equals("report") && titles.getLength() > 0) item.setTitle(titles.item(0).getTextContent());
            item.setXml(serialize(n));
        } else {
            item.setXml(item.getText());
        }
        return item;
    }

     

    public static Document parse(String xml) {
        try {
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            f.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);    
            f.setExpandEntityReferences(false);
            DocumentBuilder b = f.newDocumentBuilder();
            Document doc = b.parse(new InputSource(new StringReader(xml)));
            stripWhitespace(doc.getDocumentElement());
            return doc;
        } catch (Exception e) {
            throw new XmlProcessingException("Document XML illisible : " + rootMessage(e), e);
        }
    }

    private static void stripWhitespace(Node node) {
        NodeList children = node.getChildNodes();
        for (int i = children.getLength() - 1; i >= 0; i--) {
            Node c = children.item(i);
            if (c.getNodeType() == Node.TEXT_NODE && c.getTextContent().isBlank()
                    && node.getChildNodes().getLength() > 1) {
                node.removeChild(c);
            } else if (c.getNodeType() == Node.ELEMENT_NODE) {
                stripWhitespace(c);
            }
        }
    }

    public static String serialize(Node node) {
        try {
            TransformerFactory tf = TransformerFactory.newInstance();
            tf.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            Transformer t = tf.newTransformer();
            t.setOutputProperty(OutputKeys.OMIT_XML_DECLARATION, "yes");
            t.setOutputProperty(OutputKeys.INDENT, "yes");
            t.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
            t.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
            StringWriter w = new StringWriter();
            t.transform(new DOMSource(node), new StreamResult(w));
            return w.toString().trim();
        } catch (Exception e) {
            throw new XmlProcessingException("Sérialisation XML impossible.", e);
        }
    }

    private static String rootMessage(Throwable t) {
        Throwable r = t;
        while (r.getCause() != null && r.getCause() != r) r = r.getCause();
        return r.getMessage() == null ? r.getClass().getSimpleName() : r.getMessage();
    }
}
