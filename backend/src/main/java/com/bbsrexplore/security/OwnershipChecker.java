package com.bbsrexplore.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component("ownershipChecker")
public class OwnershipChecker {

    public Long currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof CustomUserDetails details) {
            return details.getUserId();
        }
        return null;
    }

    public boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return false;
        }
        return authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }

    public boolean isOwner(Long ownerUserId) {
        Long currentId = currentUserId();
        return currentId != null && ownerUserId != null && currentId.equals(ownerUserId);
    }

    public boolean isOwnerOrAdmin(Long ownerUserId) {
        return isOwner(ownerUserId) || isAdmin();
    }

    public void requireOwnerOrAdmin(Long ownerUserId) {
        if (!isOwnerOrAdmin(ownerUserId)) {
            throw new AccessDeniedException("You can only access your own resources.");
        }
    }
}