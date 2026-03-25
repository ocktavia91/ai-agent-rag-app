package com.mathmate.app.rag;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.mathmate.app.domain.EmbeddingDimensions;

class PgVectorFormatsTest {

	@Test
	void toLiteral_formatsBracketsAndCommas() {
		float[] v = new float[EmbeddingDimensions.DIMENSION];
		v[0] = 1f;
		v[1] = 0.5f;
		String lit = PgVectorFormats.toLiteral(v);
		assertThat(lit).startsWith("[");
		assertThat(lit).endsWith("]");
		assertThat(lit).contains("1.0");
		assertThat(lit).contains("0.5");
	}

	@Test
	void toLiteral_rejectsWrongLength() {
		assertThatThrownBy(() -> PgVectorFormats.toLiteral(new float[10]))
				.isInstanceOf(IllegalArgumentException.class);
	}
}
