package com.mathmate.app.contract.rag;

import java.util.List;

/**
 * F001 Retrieval 응답. 결과가 없으면 HTTP 200 + {@code results == []} (UI Fallback은 Task 007).
 */
public record RetrievalResponse(List<ProblemTemplateCard> results) {
}
