package com.mathmate.app.contract.rag;

/**
 * PRD F003 학습·채점 이력 적재용 요청 DTO. {@code tb_user_learn_hist}와 대응.
 */
public record UserLearnEventPayload(
		Long problemTemplateId,
		String generationSessionId,
		String submittedAnswer,
		Boolean correct,
		int hintCount
) {
}
