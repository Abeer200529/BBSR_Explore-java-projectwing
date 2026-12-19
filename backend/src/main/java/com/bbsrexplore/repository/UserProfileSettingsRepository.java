package com.bbsrexplore.repository;

import com.bbsrexplore.entity.UserProfileSettings;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserProfileSettingsRepository extends JpaRepository<UserProfileSettings, Long> {
}