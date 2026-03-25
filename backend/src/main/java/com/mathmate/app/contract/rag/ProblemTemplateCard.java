package com.mathmate.app.contract.rag;

/**
 * RAG 검색 결과로 내려줄 요약(임베딩 벡터 제외). Task 004 Retrieval API 응답 조각으로 사용 예정.
 */
public record ProblemTemplateCard(
		Long id,
		String school,
		String grade,
		String semester,
		String subject,
		String revisionYear,
		String unitCode,
		String unitLabel,
		String levelOfDifficulty,
		String typesOfProblems,
		String stem,
		Double cosineDistance
) {
}
