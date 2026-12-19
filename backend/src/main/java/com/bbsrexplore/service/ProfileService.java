package com.bbsrexplore.service;

import com.bbsrexplore.dto.PreferencesRequest;
import com.bbsrexplore.dto.PreferencesResponse;
import com.bbsrexplore.dto.ProfileResponse;
import com.bbsrexplore.dto.UpdateProfileRequest;
import com.bbsrexplore.entity.Category;
import com.bbsrexplore.entity.User;
import com.bbsrexplore.entity.UserPreference;
import com.bbsrexplore.entity.UserProfileSettings;
import com.bbsrexplore.exception.BadRequestException;
import com.bbsrexplore.exception.ResourceNotFoundException;
import com.bbsrexplore.repository.CategoryRepository;
import com.bbsrexplore.repository.UserPreferenceRepository;
import com.bbsrexplore.repository.UserProfileSettingsRepository;
import com.bbsrexplore.repository.UserRepository;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProfileService {

    private final UserRepository userRepository;
    private final UserProfileSettingsRepository settingsRepository;
    private final UserPreferenceRepository preferenceRepository;
    private final CategoryRepository categoryRepository;

    public ProfileService(
            UserRepository userRepository,
            UserProfileSettingsRepository settingsRepository,
            UserPreferenceRepository preferenceRepository,
            CategoryRepository categoryRepository) {
        this.userRepository = userRepository;
        this.settingsRepository = settingsRepository;
        this.preferenceRepository = preferenceRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(Long userId) {
        return toProfileResponse(findUser(userId));
    }

    @Transactional
    public ProfileResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = findUser(userId);
        user.setFullName(request.fullName().trim());
        return toProfileResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public PreferencesResponse getPreferences(Long userId) {
        findUser(userId);
        return buildPreferencesResponse(userId);
    }

    @Transactional
    public PreferencesResponse updatePreferences(Long userId, PreferencesRequest request) {
        if (request.budgetMin() != null && request.budgetMax() != null
                && request.budgetMin().compareTo(request.budgetMax()) > 0) {
            throw new BadRequestException("Minimum budget cannot be greater than maximum budget");
        }

        User user = findUser(userId);

        List<Category> categories = null;
        if (request.categoryIds() != null) {
            Set<Integer> ids = new LinkedHashSet<>(request.categoryIds());
            categories = categoryRepository.findAllById(ids);
            if (categories.size() != ids.size()) {
                throw new BadRequestException("One or more selected categories do not exist");
            }
        }

        UserProfileSettings settings = settingsRepository.findById(userId)
                .orElseGet(() -> new UserProfileSettings(userId));
        settings.setBudgetMin(request.budgetMin());
        settings.setBudgetMax(request.budgetMax());
        settings.setMaxDistanceKm(request.maxDistanceKm());
        settings.setRequiresAccessibility(request.requiresAccessibility());
        settings.setMood(normalizeMood(request.mood()));
        settings.setTrackRecommendationInteractions(request.trackRecommendationInteractions());
        settingsRepository.save(settings);

        if (categories != null) {
            preferenceRepository.deleteByUserUserId(userId);
            preferenceRepository.flush();

            List<UserPreference> newPreferences = categories.stream()
                    .map(category -> {
                        UserPreference preference = new UserPreference();
                        preference.setUser(user);
                        preference.setCategory(category);
                        return preference;
                    })
                    .toList();
            preferenceRepository.saveAll(newPreferences);
        }

        return buildPreferencesResponse(userId);
    }

    @Transactional
    public void deactivateAccount(Long userId) {
        User user = findUser(userId);
        user.setActive(false);
        user.setDeactivatedAt(LocalDateTime.now());
        userRepository.save(user);
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private String normalizeMood(String mood) {
        return mood == null || mood.isBlank() ? null : mood.trim();
    }

    private ProfileResponse toProfileResponse(User user) {
        String roleName = (user.getRole() != null && user.getRole().getRoleName() != null)
                ? user.getRole().getRoleName()
                : "USER";
        return new ProfileResponse(
                user.getUserId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                roleName,
                user.isActive());
    }

    private PreferencesResponse buildPreferencesResponse(Long userId) {
        UserProfileSettings settings = settingsRepository.findById(userId)
                .orElseGet(UserProfileSettings::new);

        List<Integer> categoryIds = preferenceRepository.findByUserUserId(userId).stream()
                .map(preference -> preference.getCategory().getCategoryId())
                .sorted()
                .toList();

        return new PreferencesResponse(
                settings.getBudgetMin(),
                settings.getBudgetMax(),
                settings.getMaxDistanceKm(),
                settings.isRequiresAccessibility(),
                settings.getMood(),
                settings.isTrackRecommendationInteractions(),
                categoryIds);
    }
}