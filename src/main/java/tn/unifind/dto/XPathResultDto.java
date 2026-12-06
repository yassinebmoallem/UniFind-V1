package tn.unifind.dto;

import java.util.ArrayList;
import java.util.List;

 
public class XPathResultDto {

     
    public static class Item {
        private String nodeName;
        private String id;
        private String title;
        private String xml;
        private String text;

        public Item() { }
        public String getNodeName() { return nodeName; }
        public void setNodeName(String nodeName) { this.nodeName = nodeName; }
        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getXml() { return xml; }
        public void setXml(String xml) { this.xml = xml; }
        public String getText() { return text; }
        public void setText(String text) { this.text = text; }
    }

    private String query;
    private String expression;
    private String source;
    private int count;
    private List<Item> results = new ArrayList<>();

    public String getQuery() { return query; }
    public void setQuery(String query) { this.query = query; }
    public String getExpression() { return expression; }
    public void setExpression(String expression) { this.expression = expression; }
    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }
    public int getCount() { return count; }
    public void setCount(int count) { this.count = count; }
    public List<Item> getResults() { return results; }
    public void setResults(List<Item> results) { this.results = results; }
}
