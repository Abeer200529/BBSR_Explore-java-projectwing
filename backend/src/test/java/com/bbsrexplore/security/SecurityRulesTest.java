package com.bbsrexplore.security;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bbsrexplore.config.SecurityConfig;
import com.bbsrexplore.entity.Role;
import com.bbsrexplore.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@WebMvcTest(controllers = SecurityRulesTest.TestController.class)
@Import({
    SecurityConfig.class,
    RestAuthenticationEntryPoint.class,
    RestAccessDeniedHandler.class,
    OwnershipChecker.class,
    SecurityRulesTest.TestController.class
})
class SecurityRulesTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private TokenBlacklistService tokenBlacklistService;

    @RestController
    static class TestController {

        @GetMapping("/api/v1/places")
        String publicPlaces() {
            return "ok";
        }

        @PostMapping("/api/v1/places")
        String createPlace() {
            return "ok";
        }

        @GetMapping("/api/v1/admin/ping")
        String adminPing() {
            return "ok";
        }

        @GetMapping("/api/v1/me/ping")
        String mePing() {
            return "ok";
        }

        @GetMapping("/api/v1/me/resources/{ownerId}")
        @PreAuthorize("@ownershipChecker.isOwnerOrAdmin(#ownerId)")
        String ownedResource(@PathVariable("ownerId") Long ownerId) {
            return "ok";
        }
    }

    private static CustomUserDetails userWithId(long id, String roleName) {
        User user = new User();
        user.setUserId(id);
        user.setUsername("user" + id);
        user.setEmail("user" + id + "@test.com");
        user.setPasswordHash("not-a-real-hash");
        user.setRole(new Role(roleName, "test role"));
        return new CustomUserDetails(user);
    }

       @Test
    void publicPlaceBrowsingNeedsNoLogin() throws Exception {
        mockMvc.perform(get("/api/v1/places"))
                .andExpect(status().isOk());
    }

    @Test
    void protectedEndpointWithoutLoginReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/me/ping"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void protectedEndpointWithLoginReturns200() throws Exception {
        mockMvc.perform(get("/api/v1/me/ping"))
                .andExpect(status().isOk());
    }

    @Test
    void adminEndpointWithoutLoginReturns401() throws Exception {
        mockMvc.perform(get("/api/v1/admin/ping"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void adminEndpointAsUserReturns403() throws Exception {
        mockMvc.perform(get("/api/v1/admin/ping"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void adminEndpointAsAdminReturns200() throws Exception {
        mockMvc.perform(get("/api/v1/admin/ping"))
                .andExpect(status().isOk());
    }

    @Test
    void creatingPlaceWithoutLoginReturns401() throws Exception {
        mockMvc.perform(post("/api/v1/places"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "USER")
    void creatingPlaceAsUserReturns403() throws Exception {
        mockMvc.perform(post("/api/v1/places"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    void creatingPlaceAsAdminReturns200() throws Exception {
        mockMvc.perform(post("/api/v1/places"))
                .andExpect(status().isOk());
    }

    @Test
    void ownerCanAccessOwnResource() throws Exception {
        mockMvc.perform(get("/api/v1/me/resources/1")
                        .with(user(userWithId(1L, "USER"))))
                .andExpect(status().isOk());
    }

    @Test
    void userCannotAccessAnotherUsersResource() throws Exception {
        mockMvc.perform(get("/api/v1/me/resources/2")
                        .with(user(userWithId(1L, "USER"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanAccessAnyUsersResource() throws Exception {
        mockMvc.perform(get("/api/v1/me/resources/2")
                        .with(user(userWithId(99L, "ADMIN"))))
                .andExpect(status().isOk());
    }
}