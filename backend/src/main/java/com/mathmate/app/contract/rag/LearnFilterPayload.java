package com.mathmate.app.contract.rag;

import jakarta.validation.constraints.NotBlank;

/**
 * PRD F001 Pre-filtering 요청 본문. DB {@code tb_math_problem_template} WHERE 절과 1:1에 가깝게 맞춘다.
 * <p>
 * meta.pdf 대응: school, grade, semester, subject, revisionYear → raw_data_info;
 * levelOfDifficulty, typesOfProblems → source_data_info; unitCode/unitLabel → UI 단원(성취기준 코드와 별도일 수 있음).
 * <p>
 * 단원·난이도·유형은 null/공백이면 검색 조건에서 제외한다.
 */
public record LearnFilterPayload(
		@NotBlank String school,
		@NotBlank String grade,
		@NotBlank String semester,
		@NotBlank String subject,
		@NotBlank String revisionYear,
		String unitCode,
		String unitLabel,
		String levelOfDifficulty,
		String typesOfProblems
) {
}
