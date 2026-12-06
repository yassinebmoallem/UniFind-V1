package tn.unifind.dto;

import java.util.List;

 
public class MetaDto {
    private List<String> categories;
    private List<String> types;
    private List<String> statuses;

    public MetaDto(List<String> categories, List<String> types, List<String> statuses) {
        this.categories = categories; this.types = types; this.statuses = statuses;
    }
    public MetaDto() { }
    public List<String> getCategories() { return categories; }
    public void setCategories(List<String> categories) { this.categories = categories; }
    public List<String> getTypes() { return types; }
    public void setTypes(List<String> types) { this.types = types; }
    public List<String> getStatuses() { return statuses; }
    public void setStatuses(List<String> statuses) { this.statuses = statuses; }
}
