package com.mathmate.app.rag;

import com.mathmate.app.domain.EmbeddingDimensions;

/**
 * PostgreSQL {@code vector} 리터럴 문자열. {@link org.postgresql.util.PGobject} 없이 {@code CAST(? AS vector)} 바인딩에 사용.
 */
public final class PgVectorFormats {

	private PgVectorFormats() {
	}

	public static String toLiteral(float[] vector) {
		if (vector == null || vector.length != EmbeddingDimensions.DIMENSION) {
			throw new IllegalArgumentException("vector must be non-null length " + EmbeddingDimensions.DIMENSION);
		}
		StringBuilder sb = new StringBuilder(vector.length * 8);
		sb.append('[');
		for (int i = 0; i < vector.length; i++) {
			if (i > 0) {
				sb.append(',');
			}
			sb.append(Float.toString(vector[i]));
		}
		sb.append(']');
		return sb.toString();
	}
}
