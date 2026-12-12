package com.deadx.sscquickpractice;

import com.deadx.sscquickpractice.util.Modules;
import com.deadx.sscquickpractice.util.SubjectCategory;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class WorkflowCategorizationTest {

    @Test
    public void everyModuleMapsToExpectedExamSubject() {
        assertEquals(SubjectCategory.QUANT, SubjectCategory.forModule(Modules.FRACTION));
        assertEquals(SubjectCategory.QUANT, SubjectCategory.forModule(Modules.POWER));
        assertEquals(SubjectCategory.QUANT, SubjectCategory.forModule(Modules.TABLES));
        assertEquals(SubjectCategory.QUANT, SubjectCategory.forModule(Modules.PYTHAGOREAN));

        assertEquals(SubjectCategory.REASONING, SubjectCategory.forModule(Modules.ALPHABET));
        assertEquals(SubjectCategory.REASONING, SubjectCategory.forModule(Modules.ANALOGY));

        assertEquals(SubjectCategory.GK, SubjectCategory.forModule(Modules.MAMMALS));
        assertEquals(SubjectCategory.GK, SubjectCategory.forModule(Modules.MAMMAL_GENDERS));
        assertEquals(SubjectCategory.GK, SubjectCategory.forModule(Modules.ANIMAL_GROUPS));
    }

    @Test
    public void all25AnalogyCategoriesMapToScienceGkOrReasoning() {
        // Science (7 categories: 5 core + 2 PDF/PYQ)
        assertEquals(SubjectCategory.SCIENCE,
                SubjectCategory.forAnalogyCategory("medical-specialist-target-organ"));
        assertEquals(SubjectCategory.SCIENCE,
                SubjectCategory.forAnalogyCategory("physical-quantity-si-unit"));
        assertEquals(SubjectCategory.SCIENCE,
                SubjectCategory.forAnalogyCategory("measuring-instrument-parameter"));
        assertEquals(SubjectCategory.SCIENCE,
                SubjectCategory.forAnalogyCategory("deficiency-nutrient-disease"));
        assertEquals(SubjectCategory.SCIENCE,
                SubjectCategory.forAnalogyCategory("physical-phenomena-transitions"));
        assertEquals(SubjectCategory.SCIENCE,
                SubjectCategory.forAnalogyCategory("science-processes-inventions"));
        assertEquals(SubjectCategory.SCIENCE,
                SubjectCategory.forAnalogyCategory("pyq-class5-science-number"));

        // Reasoning (10 categories: 2 core + 8 PDF/PYQ)
        assertEquals(SubjectCategory.REASONING,
                SubjectCategory.forAnalogyCategory("cause-effect-physical-forces"));
        assertEquals(SubjectCategory.REASONING,
                SubjectCategory.forAnalogyCategory("component-main-appliance"));
        assertEquals(SubjectCategory.REASONING,
                SubjectCategory.forAnalogyCategory("vocab-synonyms-antonyms-legal"));
        assertEquals(SubjectCategory.REASONING,
                SubjectCategory.forAnalogyCategory("worker-tool-product-ology"));
        assertEquals(SubjectCategory.REASONING,
                SubjectCategory.forAnalogyCategory("number-analogy-patterns"));
        assertEquals(SubjectCategory.REASONING,
                SubjectCategory.forAnalogyCategory("letter-analogy-patterns"));
        assertEquals(SubjectCategory.REASONING,
                SubjectCategory.forAnalogyCategory("pyq-class6-letter"));
        assertEquals(SubjectCategory.REASONING,
                SubjectCategory.forAnalogyCategory("pyq-class7-mains-hash"));
        assertEquals(SubjectCategory.REASONING,
                SubjectCategory.forAnalogyCategory("pyq-class7-mains-xy"));
        assertEquals(SubjectCategory.REASONING,
                SubjectCategory.forAnalogyCategory("pyq-class8-mix-test"));

        // General Awareness / Static GK (8 categories: 3 core + 5 PDF/PYQ)
        assertEquals(SubjectCategory.GK,
                SubjectCategory.forAnalogyCategory("country-and-capital"));
        assertEquals(SubjectCategory.GK,
                SubjectCategory.forAnalogyCategory("book-and-author"));
        assertEquals(SubjectCategory.GK,
                SubjectCategory.forAnalogyCategory("animal-and-young-one"));
        assertEquals(SubjectCategory.GK,
                SubjectCategory.forAnalogyCategory("animal-sounds"));
        assertEquals(SubjectCategory.GK,
                SubjectCategory.forAnalogyCategory("animal-homes-habitats"));
        assertEquals(SubjectCategory.GK,
                SubjectCategory.forAnalogyCategory("animal-young-ones-extended"));
        assertEquals(SubjectCategory.GK,
                SubjectCategory.forAnalogyCategory("gk-rivers-countries-symbols"));
        assertEquals(SubjectCategory.GK,
                SubjectCategory.forAnalogyCategory("pyq-class6-animal-gk"));
    }

    @Test
    public void subjectIdRoundTripWorks() {
        for (SubjectCategory subject : SubjectCategory.values()) {
            assertEquals(subject, SubjectCategory.fromId(subject.id));
        }
        assertNull(SubjectCategory.fromId("unknown"));
        assertNull(SubjectCategory.fromId(null));
    }
}
