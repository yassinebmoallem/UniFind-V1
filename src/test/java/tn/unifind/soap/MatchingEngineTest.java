package tn.unifind.soap;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import tn.unifind.soap.dto.InvalidMatchRequestException;
import tn.unifind.soap.dto.MatchLevel;
import tn.unifind.soap.dto.MatchResult;
import tn.unifind.soap.dto.ReportMatchInput;

class MatchingEngineTest {

    private final MatchingEngine engine = new MatchingEngine();

    private static ReportMatchInput lost(String cat, String loc, String date, String title, String desc) {
        return new ReportMatchInput(1L, "LOST", title, cat, loc, date, desc);
    }

    private static ReportMatchInput found(String cat, String loc, String date, String title, String desc) {
        return new ReportMatchInput(2L, "FOUND", title, cat, loc, date, desc);
    }

    @Test
    void sameCategoryLocationAndSimilarDescriptionIsHigh() {
        MatchResult r = engine.compare(
                lost("Accessoires", "University Library", "2026-12-01", "Wallet", "Black leather wallet."),
                found("Accessoires", "Near the University Library", "2026-12-02", "Wallet", "Black wallet found near the library."));
        assertEquals(MatchLevel.HIGH, r.getMatchLevel());
        assertTrue(r.getSimilarityScore() >= 75, "score = " + r.getSimilarityScore());
        assertEquals(40, r.getCategoryPoints());
        assertEquals(25, r.getLocationPoints());
        assertFalse(r.getReasons().isEmpty());
        assertNotNull(r.getRecommendation());
    }

    @Test
    void seededFrenchWalletPairIsHigh() {
        MatchResult r = engine.compare(
                lost("Accessoires", "Bibliothèque universitaire", "2026-11-28", "Portefeuille noir",
                        "Portefeuille en cuir noir contenant des cartes. Perdu pendant une séance de révision."),
                found("Accessoires", "Près de la bibliothèque universitaire", "2026-11-29", "Portefeuille noir trouvé",
                        "Portefeuille noir en cuir trouvé sur une table près de la bibliothèque."));
        assertEquals(MatchLevel.HIGH, r.getMatchLevel());
    }

    @Test
    void differentCategoryAndPlaceIsLow() {
        MatchResult r = engine.compare(
                lost("Électronique", "Amphithéâtre A", "2026-11-30", "Ordinateur portable gris", "Ordinateur gris avec housse noire"),
                found("Autre", "Hall d'entrée", "2026-11-29", "Parapluie rouge", "Grand parapluie rouge pliant"));
        assertEquals(MatchLevel.LOW, r.getMatchLevel());
        assertEquals(0, r.getCategoryPoints());
        assertTrue(r.getSimilarityScore() < 50);
    }

    @Test
    void sameCategoryAloneIsNotEnoughForHigh() {
        MatchResult r = engine.compare(
                lost("Électronique", "Amphithéâtre A", "2026-11-30", "Ordinateur portable", "Ordinateur gris"),
                found("Électronique", "Bibliothèque", "2026-11-30", "Casque audio", "Casque blanc sans fil"));
        assertEquals(MatchLevel.MEDIUM, r.getMatchLevel(), "score = " + r.getSimilarityScore());
    }

    @Test
    void largeDateGapRemovesDatePoints() {
        MatchResult close = engine.compare(
                lost("Clés", "Bâtiment B", "2026-11-01", "Clés", "Trousseau bleu"),
                found("Clés", "Bâtiment B", "2026-11-01", "Clés", "Trousseau bleu"));
        MatchResult far = engine.compare(
                lost("Clés", "Bâtiment B", "2026-11-01", "Clés", "Trousseau bleu"),
                found("Clés", "Bâtiment B", "2026-12-15", "Clés", "Trousseau bleu"));
        assertEquals(15, close.getDatePoints());
        assertEquals(0, far.getDatePoints());
        assertTrue(close.getSimilarityScore() > far.getSimilarityScore());
    }

    @Test
    void normalizationIgnoresCaseAccentsAndSpaces() {
        MatchResult r = engine.compare(
                lost("  ÉLECTRONIQUE ", "BIBLIOTHÈQUE  universitaire", "2026-11-30", "x1y", "casque"),
                found("electronique", "bibliotheque universitaire", "2026-11-30", "x1y", "casque"));
        assertEquals(40, r.getCategoryPoints());
        assertEquals(25, r.getLocationPoints());
    }

    @Test
    void algorithmIsDeterministic() {
        ReportMatchInput l = lost("Sacs", "Parking", "2026-11-23", "Sac à dos bleu", "Sac bleu marine avec cahiers");
        ReportMatchInput f = found("Sacs", "Parking", "2026-11-24", "Sac à dos bleu marine", "Sac bleu marine contenant des cahiers");
        MatchResult a = engine.compare(l, f);
        MatchResult b = engine.compare(l, f);
        assertEquals(a.getSimilarityScore(), b.getSimilarityScore());
        assertEquals(a.getReasons(), b.getReasons());
    }

    @Test
    void levelThresholds() {
        assertEquals(MatchLevel.HIGH, MatchLevel.fromScore(100));
        assertEquals(MatchLevel.HIGH, MatchLevel.fromScore(75));
        assertEquals(MatchLevel.MEDIUM, MatchLevel.fromScore(74));
        assertEquals(MatchLevel.MEDIUM, MatchLevel.fromScore(50));
        assertEquals(MatchLevel.LOW, MatchLevel.fromScore(49));
        assertEquals(MatchLevel.LOW, MatchLevel.fromScore(0));
    }

    @Test
    void weightsSumToOneHundred() {
        assertEquals(100, MatchingEngine.WEIGHT_CATEGORY + MatchingEngine.WEIGHT_LOCATION
                + MatchingEngine.WEIGHT_DATE + MatchingEngine.WEIGHT_DESCRIPTION);
    }

    @Test
    void comparingTwoLostReportsIsRejected() {
        ReportMatchInput other = new ReportMatchInput(2L, "LOST", "t", "Sacs", "Parking", "2026-11-23", "d");
        assertThrows(IllegalArgumentException.class,
                () -> engine.compare(lost("Sacs", "Parking", "2026-11-23", "t", "d"), other));
    }

    @Test
    void invalidTypeMissingFieldsAndBadDateAreRejected() {
        ReportMatchInput bad = new ReportMatchInput(2L, "STOLEN", "t", "Sacs", "Parking", "2026-11-23", "d");
        assertThrows(IllegalArgumentException.class,
                () -> engine.compare(lost("Sacs", "Parking", "2026-11-23", "t", "d"), bad));
        assertThrows(IllegalArgumentException.class, () -> engine.compare(null, null));
        assertThrows(IllegalArgumentException.class,
                () -> engine.compare(lost("", "Parking", "2026-11-23", "t", "d"), found("Sacs", "Parking", "2026-11-23", "t", "d")));
        assertThrows(IllegalArgumentException.class,
                () -> engine.compare(lost("Sacs", "Parking", "pas-une-date", "t", "d"), found("Sacs", "Parking", "2026-11-23", "t", "d")));
    }

    @Test
    void serviceTurnsInvalidInputIntoSoapFaultException() {
        MatchingServiceImpl service = new MatchingServiceImpl();
        ReportMatchInput l1 = lost("Sacs", "Parking", "2026-11-23", "t", "d");
        ReportMatchInput l2 = lost("Sacs", "Parking", "2026-11-23", "t", "d");
        InvalidMatchRequestException ex = assertThrows(InvalidMatchRequestException.class,
                () -> service.compareReports(l1, l2));
        assertEquals("INVALID_REQUEST", ex.getFaultInfo().getCode());
    }
}
