package tn.unifind.xml;

import tn.unifind.exception.ValidationException;

 
public enum XmlSource {
     
    FILE,
     
    DATABASE;

    public static XmlSource parse(String s) {
        if (s == null || s.isBlank()) return FILE;
        switch (s.trim().toLowerCase(java.util.Locale.ROOT)) {
            case "file": return FILE;
            case "database": case "db": return DATABASE;
            default: throw new ValidationException("Source XML invalide : utilisez 'file' ou 'database'.");
        }
    }
}
