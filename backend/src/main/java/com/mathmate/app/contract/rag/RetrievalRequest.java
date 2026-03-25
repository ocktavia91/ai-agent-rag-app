package com.mathmate.app.contract.rag;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * F001 하이브리드 검색 요청. {@code topK} 가 없으면 서비스에서 기본값(8)을 사용한다.
 */
public record RetrievalRequest(
		@NotBlank String query,
		@NotNull @Valid LearnFilterPayload filter,
		@Min(1) @Max(50) Integer topK
) {
}
