package com.hrattendance.integration;

import com.hrattendance.dto.auth.LoginRequest;
import com.hrattendance.dto.auth.LoginResponse;
import com.hrattendance.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.BadCredentialsException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Login/refresh flow against the real seeded RBAC users (V6__seed_rbac.sql). */
class AuthenticationFlowTest extends AbstractIntegrationTest {

    @Autowired
    private AuthService authService;

    @Test
    void login_withSeededAdminCredentials_returnsTokensAndPermissions() {
        LoginResponse response = authService.login(new LoginRequest("admin", "Admin@123"));

        assertThat(response.accessToken()).isNotBlank();
        assertThat(response.refreshToken()).isNotBlank();
        assertThat(response.roles()).contains("ADMIN");
        assertThat(response.permissions()).contains("EMPLOYEE_MANAGE", "LEAVE_APPROVE", "ATTENDANCE_VIEW_ALL");
    }

    @Test
    void login_withWrongPassword_isRejected() {
        assertThatThrownBy(() -> authService.login(new LoginRequest("admin", "wrong-password")))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void refresh_withValidToken_issuesNewAccessToken() {
        LoginResponse login = authService.login(new LoginRequest("employee1", "Member@123"));

        LoginResponse refreshed = authService.refresh(login.refreshToken());

        assertThat(refreshed.accessToken()).isNotBlank();
        assertThat(refreshed.accessToken()).isNotEqualTo(login.accessToken());
        assertThat(refreshed.username()).isEqualTo("employee1");
    }

    @Test
    void refresh_withAlreadyUsedToken_isRejected() {
        LoginResponse login = authService.login(new LoginRequest("manager1", "Manager@123"));
        authService.refresh(login.refreshToken());

        assertThatThrownBy(() -> authService.refresh(login.refreshToken()))
                .isInstanceOf(BadCredentialsException.class);
    }
}
