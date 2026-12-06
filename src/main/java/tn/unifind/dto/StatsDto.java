package tn.unifind.dto;

import java.util.List;
import java.util.Map;
import tn.unifind.model.Report;

 
public class StatsDto {
    private long total;
    private long lost;
    private long found;
    private long open;
    private long matched;
    private long resolved;
    private Map<String, Long> byCategory;
    private List<Report> recent;

    public long getTotal() { return total; }
    public void setTotal(long total) { this.total = total; }
    public long getLost() { return lost; }
    public void setLost(long lost) { this.lost = lost; }
    public long getFound() { return found; }
    public void setFound(long found) { this.found = found; }
    public long getOpen() { return open; }
    public void setOpen(long open) { this.open = open; }
    public long getMatched() { return matched; }
    public void setMatched(long matched) { this.matched = matched; }
    public long getResolved() { return resolved; }
    public void setResolved(long resolved) { this.resolved = resolved; }
    public Map<String, Long> getByCategory() { return byCategory; }
    public void setByCategory(Map<String, Long> byCategory) { this.byCategory = byCategory; }
    public List<Report> getRecent() { return recent; }
    public void setRecent(List<Report> recent) { this.recent = recent; }
}
