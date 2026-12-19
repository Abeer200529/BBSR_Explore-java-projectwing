package com.bbsrexplore.repository;
import com.bbsrexplore.entity.UserPreference;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
public interface UserPreferenceRepository extends JpaRepository<UserPreference, Long> {
    @EntityGraph(attributePaths = "category")
    List<UserPreference> findByUserUserId(Long userId);
    void deleteByUserUserId(Long userId);
}