package com.deadx.sscquickpractice.util;

import java.util.Arrays;
import java.util.List;

public final class Modules {

    public static final String ALPHABET = "alphabet";
    public static final String FRACTION = "fraction";
    public static final String POWER = "power";
    public static final String TABLES = "tables";
    public static final String MAMMALS = "mammals";
    public static final String MAMMAL_GENDERS = "mammal_genders";
    public static final String ANIMAL_GROUPS = "animal_groups";
    public static final String PYTHAGOREAN = "pythagorean";
    public static final String ANALOGY = "analogy";

    private static final List<String> ALL = Arrays.asList(
            ALPHABET, FRACTION, POWER, TABLES, MAMMALS, MAMMAL_GENDERS, ANIMAL_GROUPS, PYTHAGOREAN, ANALOGY);

    private Modules() {
    }

    public static List<String> all() {
        return ALL;
    }

    public static String title(String module) {
        switch (module) {
            case ALPHABET:
                return "Alphabet & Values";
            case FRACTION:
                return "Fractions & Decimals";
            case POWER:
                return "Squares & Cubes";
            case TABLES:
                return "Tables (2–40)";
            case MAMMALS:
                return "Mammals & Young Ones";
            case MAMMAL_GENDERS:
                return "Male & Female Mammals";
            case ANIMAL_GROUPS:
                return "Animals & Group Names";
            case PYTHAGOREAN:
                return "Pythagorean Triplets";
            case ANALOGY:
                return "Analogy Study Charts";
            default:
                return module;
        }
    }

    public static String subtitle(String module) {
        switch (module) {
            case ALPHABET:
                return "Reasoning";
            case FRACTION:
            case POWER:
            case TABLES:
            case PYTHAGOREAN:
                return "Quantitative Aptitude";
            case MAMMALS:
            case MAMMAL_GENDERS:
            case ANIMAL_GROUPS:
                return "General Awareness";
            case ANALOGY:
                return "Reasoning & Science";
            default:
                return "";
        }
    }

    public static String emoji(String module) {
        switch (module) {
            case ALPHABET:
                return "🔡";
            case FRACTION:
                return "➗";
            case POWER:
                return "²";
            case TABLES:
                return "×";
            case MAMMALS:
                return "🐾";
            case MAMMAL_GENDERS:
                return "♂♀";
            case ANIMAL_GROUPS:
                return "♧";
            case PYTHAGOREAN:
                return "△";
            case ANALOGY:
                return "🔗";
            default:
                return "📖";
        }
    }
}
