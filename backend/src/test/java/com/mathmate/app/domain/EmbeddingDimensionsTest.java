package com.mathmate.app.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class EmbeddingDimensionsTest {

	@Test
	void dimension_matches_pgvector_column() {
		assertEquals(1536, EmbeddingDimensions.DIMENSION);
	}
}
