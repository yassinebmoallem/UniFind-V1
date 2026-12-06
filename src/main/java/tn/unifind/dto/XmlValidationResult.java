package tn.unifind.dto;

import java.util.ArrayList;
import java.util.List;

 
public class XmlValidationResult {

     
    public static class Issue {
        private String severity;
        private int line;
        private int column;
        private String message;

        public Issue() { }
        public Issue(String severity, int line, int column, String message) {
            this.severity = severity; this.line = line; this.column = column; this.message = message;
        }
        public String getSeverity() { return severity; }
        public void setSeverity(String severity) { this.severity = severity; }
        public int getLine() { return line; }
        public void setLine(int line) { this.line = line; }
        public int getColumn() { return column; }
        public void setColumn(int column) { this.column = column; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }

    private boolean valid;
    private String source;
    private String schema = "reports.xsd";
    private int reportCount;
    private String message;
    private List<Issue> errors = new ArrayList<>();

    public boolean isValid() { return valid; }
    public void setValid(boolean valid) { this.valid = valid; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public String getSchema() { return schema; }
    public void setSchema(String schema) { this.schema = schema; }
    public int getReportCount() { return reportCount; }
    public void setReportCount(int reportCount) { this.reportCount = reportCount; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public List<Issue> getErrors() { return errors; }
    public void setErrors(List<Issue> errors) { this.errors = errors; }
}
