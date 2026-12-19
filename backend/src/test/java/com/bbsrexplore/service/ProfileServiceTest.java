package com.bbsrexplore.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.bbsrexplore.dto.PreferencesRequest;
import com.bbsrexplore.dto.PreferencesResponse;
import com.bbsrexplore.dto.ProfileResponse;
import com.bbsrexplore.dto.UpdateProfileRequest;
import com.bbsrexplore.entity.Category;
import com.bbsrexplore.entity.Role;
import com.bbsrexplore.entity.User;
import com.bbsrexplore.entity.UserPreference;
import com.bbsrexplore.entity.UserProfileSettings;
import com.bbsrexplore.exception.BadRequestException;
import com.bbsrexplore.exception.ResourceNotFoundException;
import com.bbsrexplore.repository.CategoryRepository;
import com.bbsrexplore.repository.UserPreferenceRepository;
import com.bbsrexplore.repository.UserProfileSettingsRepository;
import com.bbsrexplore.repository.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProfileServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserProfileSettingsRepository settingsRepository;

    @Mock
    private UserPreferenceRepository preferenceRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private ProfileService profileService;

    @Captor
    private ArgumentCaptor<UserProfileSettings> settingsCaptor;

    @Captor
    private ArgumentCaptor<List<UserPreference>> preferencesCaptor;

    private User activeUser(long id) {
        User user = new User();
        user.setUserId(id);
        user.setUsername("user" + id);
        user.setEmail("user" + id + "@test.com");
        user.setFullName("Old Name");
        user.setRole(new Role("USER", "test role"));
        return user;
    }

    private Category category(int id) {
        Category category = new Category("Category " + id, "test category");
        category.setCategoryId(id);
        return category;
    }

    @Test
    void getProfileReturnsTheUsersData() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(activeUser(1L)));

        ProfileResponse response = profileService.getProfile(1L);

        assertThat(response.userId()).isEqualTo(1L);
        assertThat(response.email()).isEqualTo("user1@test.com");
        assertThat(response.role()).isEqualTo("USER");
        assertThat(response.active()).isTrue();
    }

    @Test
    void getProfileForUnknownUserThrowsNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> profileService.getProfile(99L));
    }

    @Test
    void updateProfileTrimsAndSavesTheName() {
        User user = activeUser(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ProfileResponse response = profileService.updateProfile(1L, new UpdateProfileRequest("  New Name  "));

        assertThat(response.fullName()).isEqualTo("New Name");
        assertThat(user.getFullName()).isEqualTo("New Name");
    }

    @Test
    void getPreferencesForNewUserReturnsDefaults() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(activeUser(1L)));
        when(settingsRepository.findById(1L)).thenReturn(Optional.empty());
        when(preferenceRepository.findByUserUserId(1L)).thenReturn(List.of());

        PreferencesResponse response = profileService.getPreferences(1L);

        assertThat(response.budgetMin()).isNull();
        assertThat(response.budgetMax()).isNull();
        assertThat(response.requiresAccessibility()).isFalse();
        assertThat(response.trackRecommendationInteractions()).isTrue();
        assertThat(response.categoryIds()).isEmpty();
    }

    @Test
    void updatePreferencesRejectsMinimumBudgetAboveMaximum() {
        PreferencesRequest request = new PreferencesRequest(
                new BigDecimal("500"), new BigDecimal("100"), null, false, null, true, null);

        assertThrows(BadRequestException.class, () -> profileService.updatePreferences(1L, request));

        verifyNoInteractions(settingsRepository, preferenceRepository);
    }

    @Test
    void updatePreferencesRejectsUnknownCategory() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(activeUser(1L)));
        when(categoryRepository.findAllById(any())).thenReturn(List.of(category(1)));
        PreferencesRequest request = new PreferencesRequest(
                null, null, null, false, null, true, List.of(1, 99));

        assertThrows(BadRequestException.class, () -> profileService.updatePreferences(1L, request));

        verifyNoInteractions(settingsRepository, preferenceRepository);
    }

    @Test
    void updatePreferencesSavesSettingsAndReplacesCategories() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(activeUser(1L)));
        when(categoryRepository.findAllById(any())).thenReturn(List.of(category(1), category(2)));
        when(settingsRepository.findById(1L)).thenReturn(Optional.empty());
        PreferencesRequest request = new PreferencesRequest(
                new BigDecimal("100.00"), new BigDecimal("800.00"), new BigDecimal("10.50"),
                true, "  peaceful  ", false, List.of(1, 2));

        profileService.updatePreferences(1L, request);

        verify(settingsRepository).save(settingsCaptor.capture());
        UserProfileSettings saved = settingsCaptor.getValue();
        assertThat(saved.getUserId()).isEqualTo(1L);
        assertThat(saved.getBudgetMin()).isEqualByComparingTo("100.00");
        assertThat(saved.getBudgetMax()).isEqualByComparingTo("800.00");
        assertThat(saved.getMaxDistanceKm()).isEqualByComparingTo("10.50");
        assertThat(saved.isRequiresAccessibility()).isTrue();
        assertThat(saved.getMood()).isEqualTo("peaceful");
        assertThat(saved.isTrackRecommendationInteractions()).isFalse();

        InOrder order = inOrder(preferenceRepository);
        order.verify(preferenceRepository).deleteByUserUserId(1L);
        order.verify(preferenceRepository).flush();
        order.verify(preferenceRepository).saveAll(preferencesCaptor.capture());
        assertThat(preferencesCaptor.getValue()).hasSize(2);
    }

    @Test
    void updatePreferencesWithoutCategoryListKeepsExistingCategories() {
        when(userRepository.findById(1L)).thenReturn(Optional.of(activeUser(1L)));
        when(settingsRepository.findById(1L)).thenReturn(Optional.empty());
        PreferencesRequest request = new PreferencesRequest(
                null, null, null, false, null, true, null);

        profileService.updatePreferences(1L, request);

        verify(preferenceRepository, never()).deleteByUserUserId(anyLong());
        verify(preferenceRepository, never()).saveAll(any());
    }

    @Test
    void deactivateAccountMarksTheUserInactive() {
        User user = activeUser(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        profileService.deactivateAccount(1L);

        assertThat(user.isActive()).isFalse();
        assertThat(user.getDeactivatedAt()).isNotNull();
        verify(userRepository).save(user);
    }
}