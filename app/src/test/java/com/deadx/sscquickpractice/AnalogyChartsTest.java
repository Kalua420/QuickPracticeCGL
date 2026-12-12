package com.deadx.sscquickpractice;

import com.deadx.sscquickpractice.util.Modules;

import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class AnalogyChartsTest {

    private Path resolveAsset(String name) {
        Path assetPath = Paths.get("src", "main", "assets", name);
        if (!Files.exists(assetPath)) {
            assetPath = Paths.get("app", "src", "main", "assets", name);
        }
        return assetPath;
    }

    @Test
    public void modulesIncludesAnalogyWithoutBreakingExisting() {
        assertEquals(9, Modules.all().size());
        assertTrue(Modules.all().contains(Modules.ALPHABET));
        assertTrue(Modules.all().contains(Modules.FRACTION));
        assertTrue(Modules.all().contains(Modules.POWER));
        assertTrue(Modules.all().contains(Modules.TABLES));
        assertTrue(Modules.all().contains(Modules.MAMMALS));
        assertTrue(Modules.all().contains(Modules.MAMMAL_GENDERS));
        assertTrue(Modules.all().contains(Modules.ANIMAL_GROUPS));
        assertTrue(Modules.all().contains(Modules.PYTHAGOREAN));
        assertTrue(Modules.all().contains(Modules.ANALOGY));
        assertEquals("Analogy Study Charts", Modules.title(Modules.ANALOGY));
    }

    @Test
    public void analogyChartsAssetHasAllTenCategoriesAnd223Pairs() throws IOException {
        Path assetPath = resolveAsset("analogy_charts_data.json");
        assertTrue("analogy_charts_data.json must exist", Files.exists(assetPath));

        String json = Files.readString(assetPath, StandardCharsets.UTF_8);

        String[] expectedCategoryIds = {
                "medical-specialist-target-organ",
                "physical-quantity-si-unit",
                "measuring-instrument-parameter",
                "deficiency-nutrient-disease",
                "physical-phenomena-transitions",
                "cause-effect-physical-forces",
                "component-main-appliance",
                "country-and-capital",
                "book-and-author",
                "animal-and-young-one"
        };
        for (String id : expectedCategoryIds) {
            assertTrue("Missing category id: " + id, json.contains("\"id\": \"" + id + "\""));
        }

        Matcher pairMatcher = Pattern.compile("\"termA\"\\s*:\\s*\".*?\"\\s*,\\s*\"termB\"\\s*:\\s*\".*?\"").matcher(json);
        int pairCount = 0;
        while (pairMatcher.find()) {
            pairCount++;
        }
        assertEquals(223, pairCount);

        assertTrue(json.contains("Vitamin D deficiency causes rickets in children and osteomalacia in adults."));
        assertTrue(json.contains("Amperage refers to the strength or rate of flow of electric current and is measured in amperes."));
    }

    @Test
    public void pdfAnalogyChartsAssetHasAllNineCategoriesAnd252Pairs() throws IOException {
        Path assetPath = resolveAsset("analogy_pdf_charts_data.json");
        assertTrue("analogy_pdf_charts_data.json must exist", Files.exists(assetPath));

        String json = Files.readString(assetPath, StandardCharsets.UTF_8);

        String[] expectedPdfChartIds = {
                "science-processes-inventions",
                "animal-sounds",
                "animal-homes-habitats",
                "animal-young-ones-extended",
                "gk-rivers-countries-symbols",
                "vocab-synonyms-antonyms-legal",
                "worker-tool-product-ology",
                "number-analogy-patterns",
                "letter-analogy-patterns"
        };
        for (String id : expectedPdfChartIds) {
            assertTrue("Missing PDF chart id: " + id, json.contains("\"id\": \"" + id + "\""));
        }

        Matcher pairMatcher = Pattern.compile("\"termA\"\\s*:\\s*\".*?\"\\s*,\\s*\"termB\"\\s*:\\s*\".*?\"").matcher(json);
        int pairCount = 0;
        while (pairMatcher.find()) {
            pairCount++;
        }
        assertEquals(252, pairCount);
    }

    @Test
    public void analogyPyqQuestionsAssetHasAllSixSetsAnd164Questions() throws IOException {
        Path assetPath = resolveAsset("analogy_pyq_questions.json");
        assertTrue("analogy_pyq_questions.json must exist", Files.exists(assetPath));

        String json = Files.readString(assetPath, StandardCharsets.UTF_8);

        String[] expectedPyqSetIds = {
                "pyq-class5-science-number",
                "pyq-class6-animal-gk",
                "pyq-class6-letter",
                "pyq-class7-mains-hash",
                "pyq-class7-mains-xy",
                "pyq-class8-mix-test"
        };
        for (String id : expectedPyqSetIds) {
            assertTrue("Missing PYQ set id: " + id, json.contains("\"id\": \"" + id + "\""));
        }

        Matcher questionMatcher = Pattern.compile("\"question\"\\s*:\\s*\"").matcher(json);
        int questionCount = 0;
        while (questionMatcher.find()) {
            questionCount++;
        }
        assertEquals(164, questionCount);

        Matcher optionsMatcher = Pattern.compile("\"answer\"\\s*:\\s*\"([^\"]+)\"\\s*,\\s*\"options\"\\s*:\\s*\\[([^\\]]+)\\]").matcher(json);
        int verifiedOptionsCount = 0;
        while (optionsMatcher.find()) {
            String answer = optionsMatcher.group(1);
            String optionsRaw = optionsMatcher.group(2);
            Matcher optItem = Pattern.compile("\"([^\"]+)\"").matcher(optionsRaw);
            Set<String> uniqueOptions = new HashSet<>();
            while (optItem.find()) {
                uniqueOptions.add(optItem.group(1));
            }
            assertEquals("Expected 4 unique options for answer: " + answer, 4, uniqueOptions.size());
            assertTrue("Options must contain answer: " + answer, uniqueOptions.contains(answer));
            verifiedOptionsCount++;
        }
        assertEquals(164, verifiedOptionsCount);
    }
}
