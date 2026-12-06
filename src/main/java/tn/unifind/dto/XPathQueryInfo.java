package tn.unifind.dto;

 
public class XPathQueryInfo {
    private String name;
    private String label;
    private String expression;
    private String paramLabel;    

    public XPathQueryInfo() { }
    public XPathQueryInfo(String name, String label, String expression, String paramLabel) {
        this.name = name; this.label = label; this.expression = expression; this.paramLabel = paramLabel;
    }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public String getExpression() { return expression; }
    public void setExpression(String expression) { this.expression = expression; }
    public String getParamLabel() { return paramLabel; }
    public void setParamLabel(String paramLabel) { this.paramLabel = paramLabel; }
}
