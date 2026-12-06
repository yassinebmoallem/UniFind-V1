package tn.unifind.model;

import java.util.List;

 
public final class Categories {

    public static final List<String> ALL = List.of(
            "Accessoires", "Électronique", "Documents", "Vêtements",
            "Clés", "Livres et fournitures", "Sacs", "Autre");

    private Categories() { }

    public static boolean isValid(String category) { return category != null && ALL.contains(category); }
}
