package com.mathmate.app.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mathmate.app.domain.AppUser;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

	Optional<AppUser> findByEmail(String email);
}
