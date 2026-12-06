package tn.unifind.model;

public enum ReportType {
    LOST, FOUND;

    public ReportType opposite() { return this == LOST ? FOUND : LOST; }

     
    public static ReportType parse(String s) {
        if (s == null) return null;
        try { return valueOf(s.trim().toUpperCase(java.util.Locale.ROOT)); }
        catch (IllegalArgumentException e) { return null; }
    }
}
