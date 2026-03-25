package com.mathmate.app.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mathmate.app.domain.UserLearnHist;

public interface UserLearnHistRepository extends JpaRepository<UserLearnHist, Long> {

	List<UserLearnHist> findByUser_IdOrderByCreatedAtDesc(Long userId);
}
