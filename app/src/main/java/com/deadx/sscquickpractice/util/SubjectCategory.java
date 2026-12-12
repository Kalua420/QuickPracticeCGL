package com.deadx.sscquickpractice.util;

public enum SubjectCategory {
    QUANT("quant", "Quantitative Aptitude", "Quant", "📐", "Speed math, fractions, powers, tables & triplets"),
    REASONING("reasoning", "Reasoning", "Reasoning", "🧠", "Alphabet values, opposites, cause-effect & components"),
    SCIENCE("science", "General Science", "Science", "🔬", "Medical specialists, SI units, instruments & deficiency diseases"),
    GK("gk", "General Awareness", "Static GK", "🌍", "Capitals, books & authors, animal facts & group names");

    public final String id;
    public final String title;
    public final String shortTitle;
    public final String emoji;
    public final String description;

    SubjectCategory(String id, String title, String shortTitle, String emoji, String description) {
        this.id = id;
        this.title = title;
        this.shortTitle = shortTitle;
        this.emoji = emoji;
        this.description = description;
    }

    public static SubjectCategory fromId(String id) {
        if (id == null) {
            return null;
        }
        for (SubjectCategory value : values()) {
            if (value.id.equals(id)) {
                return value;
            }
        }
        return null;
    }

    public static SubjectCategory forModule(String module) {
        if (module == null) {
            return QUANT;
        }
        switch (module) {
            case Modules.ALPHABET:
            case Modules.ANALOGY:
                return REASONING;
            case Modules.MAMMALS:
            case Modules.MAMMAL_GENDERS:
            case Modules.ANIMAL_GROUPS:
                return GK;
            case Modules.FRACTION:
            case Modules.POWER:
            case Modules.TABLES:
            case Modules.PYTHAGOREAN:
            default:
                return QUANT;
        }
    }

    public static SubjectCategory forAnalogyCategory(String categoryId) {
        if (categoryId == null) {
            return REASONING;
        }
        switch (categoryId) {
            case "medical-specialist-target-organ":
            case "physical-quantity-si-unit":
            case "measuring-instrument-parameter":
            case "deficiency-nutrient-disease":
            case "physical-phenomena-transitions":
            case "science-processes-inventions":
            case "pyq-class5-science-number":
                return SCIENCE;
            case "country-and-capital":
            case "book-and-author":
            case "animal-and-young-one":
            case "animal-sounds":
            case "animal-homes-habitats":
            case "animal-young-ones-extended":
            case "gk-rivers-countries-symbols":
            case "pyq-class6-animal-gk":
                return GK;
            case "cause-effect-physical-forces":
            case "component-main-appliance":
            case "vocab-synonyms-antonyms-legal":
            case "worker-tool-product-ology":
            case "number-analogy-patterns":
            case "letter-analogy-patterns":
            case "pyq-class6-letter":
            case "pyq-class7-mains-hash":
            case "pyq-class7-mains-xy":
            case "pyq-class8-mix-test":
            default:
                return REASONING;
        }
    }
}
