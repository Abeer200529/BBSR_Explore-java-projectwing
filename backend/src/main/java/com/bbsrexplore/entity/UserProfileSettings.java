package com.bbsrexplore.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_profile_settings")
public class UserProfileSettings {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "budget_min", precision = 10, scale = 2)
    private BigDecimal budgetMin;

    @Column(name = "budget_max", precision = 10, scale = 2)
    private BigDecimal budgetMax;

    @Column(name = "max_distance_km", precision = 5, scale = 2)
    private BigDecimal maxDistanceKm;

    @Column(name = "requires_accessibility", nullable = false)
    private boolean requiresAccessibility = false;

    @Column(name = "mood", length = 50)
    private String mood;

    @Column(name = "track_recommendation_interactions", nullable = false)
    private boolean trackRecommendationInteractions = true;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private LocalDateTime updatedAt;

    public UserProfileSettings() {
    }

    public UserProfileSettings(Long userId) {
        this.userId = userId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public BigDecimal getBudgetMin() {
        return budgetMin;
    }

    public void setBudgetMin(BigDecimal budgetMin) {
        this.budgetMin = budgetMin;
    }

    public BigDecimal getBudgetMax() {
        return budgetMax;
    }

    public void setBudgetMax(BigDecimal budgetMax) {
        this.budgetMax = budgetMax;
    }

    public BigDecimal getMaxDistanceKm() {
        return maxDistanceKm;
    }

    public void setMaxDistanceKm(BigDecimal maxDistanceKm) {
        this.maxDistanceKm = maxDistanceKm;
    }

    public boolean isRequiresAccessibility() {
        return requiresAccessibility;
    }

    public void setRequiresAccessibility(boolean requiresAccessibility) {
        this.requiresAccessibility = requiresAccessibility;
    }

    public String getMood() {
        return mood;
    }

    public void setMood(String mood) {
        this.mood = mood;
    }

    public boolean isTrackRecommendationInteractions() {
        return trackRecommendationInteractions;
    }

    public void setTrackRecommendationInteractions(boolean trackRecommendationInteractions) {
        this.trackRecommendationInteractions = trackRecommendationInteractions;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}