package com.mathmate.app.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.hibernate.annotations.Array;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * RAG 기준 문항 템플릿. meta.pdf JSON과 컬럼 대응은 contract 패키지 DTO 주석 및 db/migration V1 주석 참고.
 */
@Entity
@Table(name = "tb_math_problem_template")
@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = { "embedding", "achievementRefs" })
public class MathProblemTemplate {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "raw_data_name", length = 512)
	private String rawDataName;

	@Column(name = "source_data_name", length = 512)
	private String sourceDataName;

	@Column(name = "acquired_date")
	private LocalDate acquiredDate;

	@Column(length = 128)
	private String publisher;

	@Column(name = "publication_year", length = 32)
	private String publicationYear;

	@Column(nullable = false, length = 32)
	private String school;

	@Column(nullable = false, length = 8)
	private String grade;

	@Column(nullable = false, length = 8)
	private String semester;

	@Column(nullable = false, length = 64)
	private String subject;

	@Column(name = "revision_year", nullable = false, length = 8)
	private String revisionYear;

	@Column(name = "level_of_difficulty", nullable = false, length = 8)
	private String levelOfDifficulty;

	@Column(name = "types_of_problems", nullable = false, length = 16)
	private String typesOfProblems;

	@Column(name = "unit_code", length = 64)
	private String unitCode;

	@Column(name = "unit_label", length = 256)
	private String unitLabel;

	@Column(nullable = false, columnDefinition = "text")
	private String stem;

	@Column(name = "answer_text", columnDefinition = "text")
	private String answerText;

	@Column(name = "explanation_text", columnDefinition = "text")
	private String explanationText;

	@Column(name = "wrong_options_text", columnDefinition = "text")
	private String wrongOptionsText;

	@JdbcTypeCode(SqlTypes.VECTOR)
	@Array(length = EmbeddingDimensions.DIMENSION)
	@Column(name = "embedding", columnDefinition = "vector(1536)")
	private float[] embedding;

	@JdbcTypeCode(SqlTypes.JSON)
	@Column(name = "annotation_json", columnDefinition = "jsonb")
	private Map<String, Object> annotationJson;

	@Column(name = "created_at", nullable = false, updatable = false)
	@CreationTimestamp
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	@UpdateTimestamp
	private Instant updatedAt;

	@OneToMany(mappedBy = "problemTemplate", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<AchievementRef> achievementRefs = new ArrayList<>();
}
