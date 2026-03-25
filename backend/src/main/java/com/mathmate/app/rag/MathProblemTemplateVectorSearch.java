package com.mathmate.app.rag;

import java.util.ArrayList;
import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import com.mathmate.app.contract.rag.LearnFilterPayload;
import com.mathmate.app.contract.rag.ProblemTemplateCard;

/**
 * 메타데이터 WHERE + pgvector 코사인 거리(&lt;=&gt;) 정렬. 쿼리 벡터는 {@code CROSS JOIN (SELECT CAST(? AS vector))} 로 한 번만 바인딩.
 */
@Repository
@Profile("!test")
public class MathProblemTemplateVectorSearch {

	private final JdbcTemplate jdbcTemplate;

	public MathProblemTemplateVectorSearch(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public List<ProblemTemplateCard> search(float[] queryVector, LearnFilterPayload filter, int limit) {
		if (limit < 1) {
			throw new IllegalArgumentException("limit must be >= 1");
		}
		String vecLiteral = PgVectorFormats.toLiteral(queryVector);

		StringBuilder sql = new StringBuilder(
				"""
				SELECT t.id, t.school, t.grade, t.semester, t.subject, t.revision_year,
				       t.unit_code, t.unit_label, t.level_of_difficulty, t.types_of_problems, t.stem,
				       (t.embedding <=> q.vec) AS distance
				FROM tb_math_problem_template t
				CROSS JOIN (SELECT CAST(? AS vector) AS vec) q
				WHERE t.embedding IS NOT NULL
				  AND t.school = ?
				  AND t.grade = ?
				  AND t.semester = ?
				  AND t.subject = ?
				  AND t.revision_year = ?
				""");
		List<Object> args = new ArrayList<>();
		args.add(vecLiteral);
		args.add(filter.school());
		args.add(filter.grade());
		args.add(filter.semester());
		args.add(filter.subject());
		args.add(filter.revisionYear());

		appendOptionalEq(sql, args, "t.unit_code", filter.unitCode());
		appendOptionalEq(sql, args, "t.unit_label", filter.unitLabel());
		appendOptionalEq(sql, args, "t.level_of_difficulty", filter.levelOfDifficulty());
		appendOptionalEq(sql, args, "t.types_of_problems", filter.typesOfProblems());

		sql.append(" ORDER BY t.embedding <=> q.vec ASC LIMIT ? ");
		args.add(limit);

		return jdbcTemplate.query(sql.toString(), (rs, rowNum) -> new ProblemTemplateCard(
				rs.getLong("id"),
				rs.getString("school"),
				rs.getString("grade"),
				rs.getString("semester"),
				rs.getString("subject"),
				rs.getString("revision_year"),
				rs.getString("unit_code"),
				rs.getString("unit_label"),
				rs.getString("level_of_difficulty"),
				rs.getString("types_of_problems"),
				rs.getString("stem"),
				rs.getDouble("distance")
		), args.toArray());
	}

	private static void appendOptionalEq(StringBuilder sql, List<Object> args, String column, String value) {
		if (!StringUtils.hasText(value)) {
			return;
		}
		sql.append(" AND ").append(column).append(" = ? ");
		args.add(value.trim());
	}
}
