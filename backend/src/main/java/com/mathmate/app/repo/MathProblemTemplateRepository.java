package com.mathmate.app.repo;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mathmate.app.domain.MathProblemTemplate;

public interface MathProblemTemplateRepository extends JpaRepository<MathProblemTemplate, Long> {

	Optional<MathProblemTemplate> findBySourceDataName(String sourceDataName);

	List<MathProblemTemplate> findByGradeAndSemesterAndSchoolAndRevisionYear(
			String grade,
			String semester,
			String school,
			String revisionYear
	);

	List<MathProblemTemplate> findByGradeAndSemesterAndSchoolAndRevisionYearAndUnitCode(
			String grade,
			String semester,
			String school,
			String revisionYear,
			String unitCode
	);
}
