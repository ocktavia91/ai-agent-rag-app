package com.mathmate.app.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mathmate.app.domain.AchievementRef;

public interface AchievementRefRepository extends JpaRepository<AchievementRef, Long> {

	List<AchievementRef> findByProblemTemplate_Id(Long problemTemplateId);
}
