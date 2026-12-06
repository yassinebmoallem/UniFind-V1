package tn.unifind.model;

public enum ReportStatus {
    OPEN, MATCHED, RESOLVED;

    public static ReportStatus parse(String s) {
        if (s == null) return null;
        try { return valueOf(s.trim().toUpperCase(java.util.Locale.ROOT)); }
        catch (IllegalArgumentException e) { return null; }
    }
}
