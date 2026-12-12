package com.deadx.sscquickpractice.util;

public final class PracticeMode {

    public static final String MCQ = "mcq";
    public static final String RAPID_FIRE = "rapid_fire";

    private PracticeMode() {
    }

    public static String label(String mode) {
        switch (mode) {
            case MCQ:
                return "MCQ Quiz";
            case RAPID_FIRE:
                return "Rapid Fire";
            default:
                return mode;
        }
    }
}
