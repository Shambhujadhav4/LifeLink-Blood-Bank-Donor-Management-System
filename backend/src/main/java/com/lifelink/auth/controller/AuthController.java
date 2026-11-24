package com.lifelink.auth.controller;

import com.lifelink.auth.dto.request.DonorRegisterRequest;
import com.lifelink.auth.dto.request.HospitalRegisterRequest;
import com.lifelink.auth.dto.request.LoginRequest;
import com.lifelink.auth.dto.response.AuthResponse;
import com.lifelink.auth.dto.response.UserSummaryResponse;
import com.lifelink.auth.service.AuthService;
import com.lifelink.common.response.ApiResponse;
import com.lifelink.user.model.User;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication & Authorization", description = "Endpoints for user registration, login, token refresh, and identity")
public class AuthController {

    private final AuthService authService;

    @Value("${app.jwt.refresh-token-expiration-ms:604800000}")
    private long refreshTokenDurationMs;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register/donor")
    @Operation(summary = "Register Blood Donor", description = "Self-registration for voluntary blood donors. Automatically signs in and returns JWT.")
    public ResponseEntity<ApiResponse<AuthResponse>> registerDonor(
            @Valid @RequestBody DonorRegisterRequest request,
            HttpServletRequest servletRequest) {

        String deviceInfo = servletRequest.getHeader("User-Agent");
        AuthService.AuthResult result = authService.registerDonor(request, deviceInfo);

        ResponseCookie cookie = createRefreshTokenCookie(result.getRawRefreshToken(), refreshTokenDurationMs / 1000);

        return ResponseEntity.status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.success("Donor registration completed successfully.", result.getAuthResponse()));
    }

    @PostMapping("/register/hospital")
    @Operation(summary = "Register Medical Facility", description = "Registration for hospitals. Starts in PENDING state awaiting admin license verification.")
    public ResponseEntity<ApiResponse<UserSummaryResponse>> registerHospital(
            @Valid @RequestBody HospitalRegisterRequest request) {

        UserSummaryResponse response = authService.registerHospital(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(
                        "Hospital registration submitted successfully. Your account is pending administrator verification.",
                        response
                ));
    }

    @PostMapping("/login")
    @Operation(summary = "User Login", description = "Authenticates user credentials and issues a 15-minute JWT + HttpOnly refresh cookie.")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest servletRequest) {

        String deviceInfo = servletRequest.getHeader("User-Agent");
        AuthService.AuthResult result = authService.login(request, deviceInfo);

        ResponseCookie cookie = createRefreshTokenCookie(result.getRawRefreshToken(), refreshTokenDurationMs / 1000);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.success("Login successful.", result.getAuthResponse()));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Rotate & Refresh Access Token", description = "Issues a fresh JWT access token using the HttpOnly refresh token cookie.")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(
            @CookieValue(name = "refreshToken", required = false) String rawRefreshToken,
            HttpServletRequest servletRequest) {

        String deviceInfo = servletRequest.getHeader("User-Agent");
        AuthService.AuthResult result = authService.refreshToken(rawRefreshToken, deviceInfo);

        ResponseCookie cookie = createRefreshTokenCookie(result.getRawRefreshToken(), refreshTokenDurationMs / 1000);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.success("Token refreshed successfully.", result.getAuthResponse()));
    }

    @PostMapping("/logout")
    @Operation(summary = "Logout & Revoke Tokens", description = "Revokes the active refresh token and purges the client cookie.")
    public ResponseEntity<ApiResponse<Void>> logout(
            @CookieValue(name = "refreshToken", required = false) String rawRefreshToken) {

        authService.logout(rawRefreshToken);

        ResponseCookie cookie = createRefreshTokenCookie("", 0);

        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.successMessage("Logout successful. All active session tokens revoked."));
    }

    @GetMapping("/me")
    @Operation(summary = "Current User Identity", description = "Retrieves profile and role permissions for the currently authenticated principal.")
    public ResponseEntity<ApiResponse<UserSummaryResponse>> getCurrentUser(
            @AuthenticationPrincipal User user) {

        UserSummaryResponse summary = authService.getCurrentUserSummary(user);
        return ResponseEntity.ok(ApiResponse.success(summary));
    }

    private ResponseCookie createRefreshTokenCookie(String value, long maxAgeSeconds) {
        return ResponseCookie.from("refreshToken", value)
                .httpOnly(true)
                .secure(false) // Set to true in production HTTPS
                .sameSite("Lax")
                .path("/api/v1/auth")
                .maxAge(maxAgeSeconds)
                .build();
    }
}
