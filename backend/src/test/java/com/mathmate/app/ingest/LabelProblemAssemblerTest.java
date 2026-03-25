package com.mathmate.app.ingest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mathmate.app.domain.MathProblemTemplate;
import com.mathmate.app.ingest.dto.LabelJsonRoot;

class LabelProblemAssemblerTest {

	@Test
	void normalize_grade_and_semester() {
		assertEquals("5", LabelProblemAssembler.normalizeGrade("5학년"));
		assertEquals("1", LabelProblemAssembler.normalizeSemester("1학기"));
		assertEquals("2", LabelProblemAssembler.normalizeSemester("2학기"));
	}

	@Test
	void builds_template_from_sample_json() throws Exception {
		ObjectMapper mapper = new ObjectMapper();
		LabelJsonRoot root = mapper.readValue(
				getClass().getResourceAsStream("/ingest/sample-min-label.json"),
				LabelJsonRoot.class
		);
		LabelProblemAssembler assembler = new LabelProblemAssembler();
		MathProblemTemplate t = assembler.buildTemplate(root);

		assertEquals("5", t.getGrade());
		assertEquals("1", t.getSemester());
		assertEquals("TEST_SOURCE_MIN", t.getSourceDataName());
		assertEquals("객관식", t.getTypesOfProblems());
		assertTrue(t.getStem().contains("2와 3"));
		assertEquals("5수01-01", t.getUnitCode());
		assertTrue(t.getAchievementRefs().size() >= 2);
	}
}
