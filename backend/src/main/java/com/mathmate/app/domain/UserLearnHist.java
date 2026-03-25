package com.mathmate.app.domain;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.CreationTimestamp;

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

@Entity
@Table(name = "tb_user_learn_hist")
@Getter
@Setter
@NoArgsConstructor
public class UserLearnHist {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "user_id", nullable = false)
	private AppUser user;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "problem_template_id")
	private MathProblemTemplate problemTemplate;

	@Column(name = "generation_session_id")
	private UUID generationSessionId;

	@Column(name = "submitted_answer", columnDefinition = "text")
	private String submittedAnswer;

	@Column(name = "is_correct")
	private Boolean correct;

	@Column(name = "hint_count", nullable = false)
	private int hintCount;

	@Column(name = "created_at", nullable = false, updatable = false)
	@CreationTimestamp
	private Instant createdAt;
}
