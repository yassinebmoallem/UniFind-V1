package tn.unifind.soap;

import java.text.Normalizer;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import tn.unifind.soap.dto.MatchLevel;
import tn.unifind.soap.dto.MatchResult;
import tn.unifind.soap.dto.ReportMatchInput;

 












public class MatchingEngine {

    public static final int WEIGHT_CATEGORY = 40;
    public static final int WEIGHT_LOCATION = 25;
    public static final int WEIGHT_DATE = 15;
    public static final int WEIGHT_DESCRIPTION = 20;
    public static final int DATE_WINDOW_DAYS = 14;

     
    private static final Set<String> STOP_WORDS = Set.of(
            "les", "des", "une", "dans", "sur", "sous", "pres", "devant", "derriere", "avec", "sans",
            "pour", "par", "aux", "est", "ete", "trouve", "trouvee", "trouves", "perdu", "perdue", "perdus",
            "the", "and", "near", "next", "with", "found", "lost", "from", "that", "this", "has", "was",
            "etage", "etc", "pas", "qui", "que", "ses", "son", "sont");

    public MatchResult compare(ReportMatchInput lost, ReportMatchInput found) {
        validate(lost, found);

        LocalDate lostDate = parseDate(lost.getIncidentDate(), "LOST");
        LocalDate foundDate = parseDate(found.getIncidentDate(), "FOUND");

         
        double category = normalize(lost.getCategory()).equals(normalize(found.getCategory())) ? 1.0 : 0.0;
        double location = locationSimilarity(lost.getLocation(), found.getLocation());
        long days = Math.abs(ChronoUnit.DAYS.between(lostDate, foundDate));
        double date = Math.max(0.0, 1.0 - (double) days / DATE_WINDOW_DAYS);

        Set<String> kwLost = keywords(nz(lost.getTitle()) + " " + nz(lost.getDescription()));
        Set<String> kwFound = keywords(nz(found.getTitle()) + " " + nz(found.getDescription()));
        Set<String> common = new TreeSet<>(kwLost);
        common.retainAll(kwFound);
        double description = (kwLost.isEmpty() || kwFound.isEmpty())
                ? 0.0 : 2.0 * common.size() / (kwLost.size() + kwFound.size());

         
        double total = WEIGHT_CATEGORY * category + WEIGHT_LOCATION * location
                     + WEIGHT_DATE * date + WEIGHT_DESCRIPTION * description;
        int score = (int) Math.round(total);

        MatchResult r = new MatchResult();
        r.setSimilarityScore(score);
        r.setMatchLevel(MatchLevel.fromScore(score));
        r.setCategoryPoints((int) Math.round(WEIGHT_CATEGORY * category));
        r.setLocationPoints((int) Math.round(WEIGHT_LOCATION * location));
        r.setDatePoints((int) Math.round(WEIGHT_DATE * date));
        r.setDescriptionPoints((int) Math.round(WEIGHT_DESCRIPTION * description));
        r.setReasons(buildReasons(lost, category, location, days, description, common));
        r.setRecommendation(recommendation(r.getMatchLevel()));
        return r;
    }

     

    private static void validate(ReportMatchInput lost, ReportMatchInput found) {
        if (lost == null || found == null) {
            throw new IllegalArgumentException("Les deux annonces (perdue et trouvée) sont obligatoires.");
        }
        String t1 = nz(lost.getType()).trim().toUpperCase(Locale.ROOT);
        String t2 = nz(found.getType()).trim().toUpperCase(Locale.ROOT);
        if (!t1.equals("LOST") && !t1.equals("FOUND")) {
            throw new IllegalArgumentException("Type de la première annonce invalide : '" + lost.getType() + "'.");
        }
        if (!t2.equals("LOST") && !t2.equals("FOUND")) {
            throw new IllegalArgumentException("Type de la seconde annonce invalide : '" + found.getType() + "'.");
        }
        if (!t1.equals("LOST") || !t2.equals("FOUND")) {
            throw new IllegalArgumentException(
                    "Comparaison invalide : il faut comparer une annonce LOST (1er paramètre) avec une annonce FOUND (2e paramètre).");
        }
        requireText(lost.getCategory(), "catégorie (LOST)");
        requireText(found.getCategory(), "catégorie (FOUND)");
        requireText(lost.getLocation(), "lieu (LOST)");
        requireText(found.getLocation(), "lieu (FOUND)");
    }

    private static void requireText(String value, String field) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Champ obligatoire manquant : " + field + ".");
    }

    private static LocalDate parseDate(String s, String which) {
        try {
            return LocalDate.parse(nz(s).trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Date invalide pour l'annonce " + which + " (format attendu : AAAA-MM-JJ).");
        }
    }

     

     
    static String normalize(String s) {
        if (s == null) return "";
        String n = Normalizer.normalize(s.toLowerCase(Locale.ROOT), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "");
        return n.replaceAll("[^a-z0-9]+", " ").trim();
    }

     
    static Set<String> keywords(String text) {
        Set<String> out = new HashSet<>();
        for (String w : normalize(text).split(" ")) {
            if (w.isEmpty()) continue;
            boolean hasDigit = w.chars().anyMatch(Character::isDigit);
            if (w.length() < 3 && !(hasDigit && w.length() >= 2)) continue;
            if (w.length() > 3 && w.endsWith("s")) w = w.substring(0, w.length() - 1);
            if (STOP_WORDS.contains(w)) continue;
            out.add(w);
        }
        return out;
    }

    static double locationSimilarity(String a, String b) {
        if (normalize(a).equals(normalize(b))) return 1.0;
        Set<String> ka = keywords(a);
        Set<String> kb = keywords(b);
        if (ka.isEmpty() || kb.isEmpty()) return 0.0;
        Set<String> inter = new HashSet<>(ka);
        inter.retainAll(kb);
        return (double) inter.size() / Math.min(ka.size(), kb.size());
    }

     

    private static List<String> buildReasons(ReportMatchInput lost, double category, double location,
                                             long days, double description, Set<String> common) {
        List<String> reasons = new ArrayList<>();
        if (category == 1.0) reasons.add("Même catégorie (" + lost.getCategory().trim() + ").");
        if (location >= 0.99) reasons.add("Même lieu.");
        else if (location >= 0.5) reasons.add("Lieu similaire.");
        else if (location > 0) reasons.add("Lieu partiellement similaire.");
        if (days == 0) reasons.add("Même date.");
        else if (days <= 3) reasons.add("Dates proches (écart de " + days + " jour" + (days > 1 ? "s" : "") + ").");
        else if (days <= 7) reasons.add("Dates assez proches (écart de " + days + " jours).");
        if (!common.isEmpty()) {
            String words = String.join(", ", common.stream().limit(5).toList());
            if (description >= 0.6) reasons.add("Description très similaire (mots communs : " + words + ").");
            else if (description >= 0.25) reasons.add("Description similaire (mots communs : " + words + ").");
            else reasons.add("Quelques mots communs : " + words + ".");
        }
        if (reasons.isEmpty()) reasons.add("Aucun critère commun détecté.");
        return reasons;
    }

    private static String recommendation(MatchLevel level) {
        switch (level) {
            case HIGH:
                return "Forte probabilité de correspondance : contactez le déclarant pour vérifier l'objet.";
            case MEDIUM:
                return "Correspondance possible : comparez les détails (couleur, marque, signes distinctifs) avant de contacter.";
            default:
                return "Faible probabilité de correspondance : à écarter sans information complémentaire.";
        }
    }

    private static String nz(String s) { return s == null ? "" : s; }
}
