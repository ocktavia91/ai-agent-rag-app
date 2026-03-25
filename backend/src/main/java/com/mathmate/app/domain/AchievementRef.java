package com.mathmate.app.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * meta.pdf source_data_info: 2009_achievement_standard / 2015_achievement_standard / 2022_achievement_standard 배열 항목.
 */
@Entity
@Table(name = "tb_achievement_ref")
@Getter
@Setter
@NoArgsConstructor
public class AchievementRef {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "problem_template_id", nullable = false)
	private MathProblemTemplate problemTemplate;

	@Column(name = "curriculum_year", nullable = false, length = 8)
	private String curriculumYear;

	@Column(name = "standard_text", nullable = false, columnDefinition = "text")
	private String standardText;
}
