package tn.unifind.rest;

import tn.unifind.exception.ValidationException;

 
final class RestSupport {

    private RestSupport() { }

     
    static long parseId(String raw) {
        try {
            long id = Long.parseLong(raw);
            if (id <= 0) throw new NumberFormatException();
            return id;
        } catch (NumberFormatException e) {
            throw new ValidationException("Identifiant invalide : '" + raw + "'.");
        }
    }

    static int parseInt(String raw, int defaultValue, int min, int max, String name) {
        if (raw == null || raw.isBlank()) return defaultValue;
        try {
            int v = Integer.parseInt(raw.trim());
            if (v < min || v > max) throw new NumberFormatException();
            return v;
        } catch (NumberFormatException e) {
            throw new ValidationException("Paramètre '" + name + "' invalide (entier entre " + min + " et " + max + ").");
        }
    }
}
