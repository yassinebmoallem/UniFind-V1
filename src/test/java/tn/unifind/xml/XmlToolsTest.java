package tn.unifind.xml;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import tn.unifind.dto.XPathResultDto;
import tn.unifind.dto.XmlValidationResult;
import tn.unifind.exception.ValidationException;
import tn.unifind.exception.XmlProcessingException;
import tn.unifind.model.Report;
import tn.unifind.model.ReportStatus;
import tn.unifind.model.ReportType;

class XmlToolsTest {

    private final XmlValidator validator = new XmlValidator();
    private final XPathEngine xpath = new XPathEngine();

    private static String resource(String name) throws IOException {
        try (InputStream in = XmlToolsTest.class.getClassLoader().getResourceAsStream(name)) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

     

    @Test
    void shippedReportsXmlIsValid() throws IOException {
        XmlValidationResult r = validator.validate(resource("reports.xml"), "test");
        assertTrue(r.isValid(), r.getErrors().isEmpty() ? "" : r.getErrors().get(0).getMessage());
        assertTrue(r.getErrors().isEmpty());
    }

    @Test
    void unknownCategoryIsReportedWithLineNumber() throws IOException {
        String broken = resource("reports.xml").replaceFirst("<category>Accessoires</category>", "<category>Inconnue</category>");
        XmlValidationResult r = validator.validate(broken, "test");
        assertFalse(r.isValid());
        assertTrue(r.getErrors().get(0).getLine() > 0);
        assertTrue(r.getErrors().get(0).getMessage().contains("Inconnue"));
    }

    @Test
    void invalidTypeAttributeAndEmailAreDetected() throws IOException {
        String broken = resource("reports.xml")
                .replaceFirst("type=\"LOST\"", "type=\"STOLEN\"")
                .replaceFirst("etudiant1@example.com", "pas-un-email");
        XmlValidationResult r = validator.validate(broken, "test");
        assertFalse(r.isValid());
        assertTrue(r.getErrors().size() >= 2);
    }

    @Test
    void missingRequiredElementIsDetected() {
        String xml = "<reports><report id=\"1\" type=\"LOST\" status=\"OPEN\"><title>Clés</title></report></reports>";
        assertFalse(validator.validate(xml, "test").isValid());
    }

    @Test
    void malformedXmlIsReportedNotThrown() {
        XmlValidationResult r = validator.validate("<reports><report>", "test");
        assertFalse(r.isValid());
        assertFalse(r.getErrors().isEmpty());
        assertTrue(r.getErrors().stream().anyMatch(i -> i.getSeverity().equals("FATAL")));
    }

     

    @Test
    void predefinedQueriesReturnExpectedCounts() throws IOException {
        String xml = resource("reports.xml");
        assertEquals(8, xpath.runPredefined(xml, "LOST", null, "t").getCount());
        assertEquals(7, xpath.runPredefined(xml, "FOUND", null, "t").getCount());
        assertEquals(11, xpath.runPredefined(xml, "OPEN", null, "t").getCount());
        assertEquals(4, xpath.runPredefined(xml, "LIBRARY", null, "t").getCount());
        assertEquals(4, xpath.runPredefined(xml, "BY_CATEGORY", "Électronique", "t").getCount());
        assertEquals(2, xpath.runPredefined(xml, "BY_LOCATION", "PARKING", "t").getCount());
    }

    @Test
    void resultItemsCarryIdTitleAndXml() throws IOException {
        XPathResultDto dto = xpath.runPredefined(resource("reports.xml"), "LOST", null, "t");
        XPathResultDto.Item first = dto.getResults().get(0);
        assertEquals("1", first.getId());
        assertEquals("Portefeuille noir", first.getTitle());
        assertTrue(first.getXml().contains("<report"));
    }

    @Test
    void scalarExpressionsWork() throws IOException {
        XPathResultDto dto = xpath.runCustom(resource("reports.xml"), "count(/reports/report[@status='MATCHED'])", "t");
        assertEquals("2", dto.getResults().get(0).getText());
    }

    @Test
    void customExpressionWorks() throws IOException {
        XPathResultDto dto = xpath.runCustom(resource("reports.xml"), "//report[reporter/phone]/title", "t");
        assertTrue(dto.getCount() > 0);
    }

    @Test
    void invalidExpressionAndMissingParameterAreRejected() throws IOException {
        String xml = resource("reports.xml");
        assertThrows(XmlProcessingException.class, () -> xpath.runCustom(xml, "//report[", "t"));
        assertThrows(ValidationException.class, () -> xpath.runPredefined(xml, "BY_CATEGORY", " ", "t"));
        assertThrows(ValidationException.class, () -> xpath.runPredefined(xml, "NOPE", null, "t"));
    }

    @Test
    void parameterIsNotInjectedIntoTheExpression() throws IOException {
         
        XPathResultDto dto = xpath.runPredefined(resource("reports.xml"), "BY_CATEGORY", "x' or '1'='1", "t");
        assertEquals(0, dto.getCount());
    }

    @Test
    void doctypeIsRefused() {
        String xxe = "<!DOCTYPE r [<!ENTITY x SYSTEM \"file:///etc/passwd\">]><reports>&x;</reports>";
        assertThrows(XmlProcessingException.class, () -> xpath.runCustom(xxe, "/reports", "t"));
    }

     

    private static Report sample(String category) {
        Report r = new Report();
        r.setId(7L); r.setType(ReportType.LOST); r.setStatus(ReportStatus.OPEN);
        r.setTitle("Écharpe <rouge> & verte"); r.setCategory(category);
        r.setDescription("Écharpe en laine, très longue."); r.setLocation("Cafétéria");
        r.setIncidentDate(LocalDate.of(2026, 11, 20)); r.setReporterName("Étudiant démo");
        r.setContactEmail("demo@example.com");
        return r;
    }

    @Test
    void exportedDatabaseXmlValidatesAndEscapesSpecialCharacters() {
        String xml = new ReportXmlExporter().export(List.of(sample("Vêtements")));
        assertTrue(xml.contains("&lt;rouge&gt;"));
        assertTrue(validator.validate(xml, "db").isValid());
    }

    @Test
    void exportedXmlWithInvalidCategoryFailsValidation() {
        String xml = new ReportXmlExporter().export(List.of(sample("Bijoux")));
        assertFalse(validator.validate(xml, "db").isValid());
    }
}
