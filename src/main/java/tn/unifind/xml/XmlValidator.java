package tn.unifind.xml;

import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;
import org.xml.sax.ErrorHandler;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import tn.unifind.dto.XmlValidationResult;
import tn.unifind.dto.XmlValidationResult.Issue;

 
public class XmlValidator {

    public static final String XSD_RESOURCE = "reports.xsd";

    private final Schema schema;

     
    public XmlValidator() {
        this(XmlValidator.class.getClassLoader().getResourceAsStream(XSD_RESOURCE));
    }

    public XmlValidator(InputStream xsd) {
        if (xsd == null) throw new IllegalStateException("Fichier " + XSD_RESOURCE + " introuvable dans le classpath.");
        try (InputStream in = xsd) {
            SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            this.schema = factory.newSchema(new StreamSource(in));
        } catch (SAXException | IOException e) {
            throw new IllegalStateException("Schéma XSD invalide : " + e.getMessage(), e);
        }
    }

     
    public XmlValidationResult validate(String xml, String sourceLabel) {
        XmlValidationResult result = new XmlValidationResult();
        result.setSource(sourceLabel);
        List<Issue> issues = new ArrayList<>();

        Validator validator = schema.newValidator();
        try {
            validator.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            validator.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            validator.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        } catch (SAXException e) {
             
        }
        validator.setErrorHandler(new ErrorHandler() {
            @Override public void warning(SAXParseException e) { issues.add(issue("WARNING", e)); }
            @Override public void error(SAXParseException e) { issues.add(issue("ERROR", e)); }
            @Override public void fatalError(SAXParseException e) throws SAXException {
                issues.add(issue("FATAL", e));
                throw e;                       
            }
        });

        try {
            validator.validate(new StreamSource(new StringReader(xml)));
        } catch (SAXException | IOException e) {
             
        }

        boolean valid = issues.stream().noneMatch(i -> !i.getSeverity().equals("WARNING"));
        result.setValid(valid);
        result.setErrors(issues);
        result.setMessage(valid
                ? "Document valide : il respecte le schéma reports.xsd."
                : issues.size() + " erreur(s) de validation détectée(s).");
        return result;
    }

    private static Issue issue(String severity, SAXParseException e) {
        return new Issue(severity, e.getLineNumber(), e.getColumnNumber(), e.getMessage());
    }
}
