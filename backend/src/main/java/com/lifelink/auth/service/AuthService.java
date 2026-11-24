package com.lifelink.auth.service;

import com.lifelink.auth.dto.request.DonorRegisterRequest;
import com.lifelink.auth.dto.request.HospitalRegisterRequest;
import com.lifelink.auth.dto.request.LoginRequest;
import com.lifelink.auth.dto.response.AuthResponse;
import com.lifelink.auth.dto.response.UserSummaryResponse;
import com.lifelink.auth.model.RefreshToken;
import com.lifelink.auth.repository.RefreshTokenRepository;
import com.lifelink.auth.security.JwtService;
import com.lifelink.common.exception.ConflictException;
import com.lifelink.common.exception.ResourceNotFoundException;
import com.lifelink.common.exception.UnauthorizedException;
import com.lifelink.donor.model.DonorProfile;
import com.lifelink.donor.repository.DonorProfileRepository;
import com.lifelink.hospital.model.HospitalProfile;
import com.lifelink.hospital.repository.HospitalProfileRepository;
import com.lifelink.user.model.AccountStatus;
import com.lifelink.user.model.Role;
import com.lifelink.user.model.User;
import com.lifelink.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final DonorProfileRepository donorProfileRepository;
    private final HospitalProfileRepository hospitalProfileRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            DonorProfileRepository donorProfileRepository,
            HospitalProfileRepository hospitalProfileRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {
        this.userRepository = userRepository;
        this.donorProfileRepository = donorProfileRepository;
        this.hospitalProfileRepository = hospitalProfileRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResult registerDonor(DonorRegisterRequest request, String deviceInfo) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("An account with email '" + request.getEmail() + "' already exists.");
        }

        User user = new User(
                request.getEmail().toLowerCase().trim(),
                passwordEncoder.encode(request.getPassword()),
                Role.DONOR
        );
        user = userRepository.save(user);

        DonorProfile profile = new DonorProfile(
                user,
                request.getFirstName(),
                request.getLastName(),
                request.getDateOfBirth(),
                request.getGender(),
                request.getPhone()
        );
        profile.setBloodGroup(request.getBloodGroup());
        profile.setRhFactor(request.getRhFactor());
        profile.setAddressLine1(request.getAddressLine1());
        profile.setAddressLine2(request.getAddressLine2());
        profile.setCity(request.getCity());
        profile.setState(request.getState());
        profile.setZipCode(request.getZipCode());
        donorProfileRepository.save(profile);

        String accessToken = jwtService.generateAccessToken(user);
        String rawRefreshToken = jwtService.generateRefreshTokenOpaque();

        saveRefreshToken(user, rawRefreshToken, deviceInfo);

        UserSummaryResponse summary = new UserSummaryResponse(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                request.getFirstName() + " " + request.getLastName(),
                user.getAccountStatus(),
                user.isEmailVerified()
        );

        AuthResponse authResponse = new AuthResponse(
                accessToken,
                jwtService.getAccessTokenExpirationSeconds(),
                summary
        );

        return new AuthResult(authResponse, rawRefreshToken);
    }

    @Transactional
    public UserSummaryResponse registerHospital(HospitalRegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("An account with email '" + request.getEmail() + "' already exists.");
        }
        if (hospitalProfileRepository.existsByLicenseNumber(request.getLicenseNumber())) {
            throw new ConflictException("A hospital with license number '" + request.getLicenseNumber() + "' is already registered.");
        }

        User user = new User(
                request.getEmail().toLowerCase().trim(),
                passwordEncoder.encode(request.getPassword()),
                Role.HOSPITAL
        );
        user = userRepository.save(user);

        HospitalProfile profile = new HospitalProfile(
                user,
                request.getHospitalName(),
                request.getLicenseNumber(),
                request.getPhone(),
                request.getAddressLine1(),
                request.getCity(),
                request.getState(),
                request.getZipCode()
        );
        profile.setAddressLine2(request.getAddressLine2());
        profile.setContactEmail(request.getContactEmail());
        hospitalProfileRepository.save(profile);

        return new UserSummaryResponse(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                request.getHospitalName(),
                user.getAccountStatus(),
                user.isEmailVerified()
        );
    }

    @Transactional
    public AuthResult login(LoginRequest request, String deviceInfo) {
        User user = userRepository.findByEmail(request.getEmail().toLowerCase().trim())
                .orElseThrow(() -> new UnauthorizedException("Invalid email address or password."));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new UnauthorizedException("Invalid email address or password.");
        }

        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new UnauthorizedException("Your account is currently " + user.getAccountStatus() + ". Please contact administrator.");
        }

        String accessToken = jwtService.generateAccessToken(user);
        String rawRefreshToken = jwtService.generateRefreshTokenOpaque();

        saveRefreshToken(user, rawRefreshToken, deviceInfo);

        String displayName = resolveDisplayName(user);

        UserSummaryResponse summary = new UserSummaryResponse(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                displayName,
                user.getAccountStatus(),
                user.isEmailVerified()
        );

        AuthResponse authResponse = new AuthResponse(
                accessToken,
                jwtService.getAccessTokenExpirationSeconds(),
                summary
        );

        return new AuthResult(authResponse, rawRefreshToken);
    }

    @Transactional
    public AuthResult refreshToken(String rawRefreshToken, String deviceInfo) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new UnauthorizedException("Refresh token is required.");
        }

        String tokenHash = jwtService.hashToken(rawRefreshToken);
        RefreshToken storedToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new UnauthorizedException("Invalid or unrecognized refresh token."));

        if (storedToken.isRevoked() || storedToken.isExpired()) {
            throw new UnauthorizedException("Refresh token has expired or been revoked. Please log in again.");
        }

        User user = storedToken.getUser();
        if (user.getAccountStatus() != AccountStatus.ACTIVE) {
            throw new UnauthorizedException("Account is not active.");
        }

        // Revoke the used refresh token (Token Rotation)
        storedToken.setRevoked(true);
        storedToken.setRevokedAt(Instant.now());
        refreshTokenRepository.save(storedToken);

        // Generate fresh access token and new refresh token
        String newAccessToken = jwtService.generateAccessToken(user);
        String newRawRefreshToken = jwtService.generateRefreshTokenOpaque();

        saveRefreshToken(user, newRawRefreshToken, deviceInfo);

        UserSummaryResponse summary = new UserSummaryResponse(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                resolveDisplayName(user),
                user.getAccountStatus(),
                user.isEmailVerified()
        );

        AuthResponse authResponse = new AuthResponse(
                newAccessToken,
                jwtService.getAccessTokenExpirationSeconds(),
                summary
        );

        return new AuthResult(authResponse, newRawRefreshToken);
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken != null && !rawRefreshToken.isBlank()) {
            String tokenHash = jwtService.hashToken(rawRefreshToken);
            refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(token -> {
                token.setRevoked(true);
                token.setRevokedAt(Instant.now());
                refreshTokenRepository.save(token);
            });
        }
    }

    @Transactional(readOnly = true)
    public UserSummaryResponse getCurrentUserSummary(User user) {
        return new UserSummaryResponse(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                resolveDisplayName(user),
                user.getAccountStatus(),
                user.isEmailVerified()
        );
    }

    private void saveRefreshToken(User user, String rawRefreshToken, String deviceInfo) {
        String tokenHash = jwtService.hashToken(rawRefreshToken);
        Instant expiry = Instant.now().plus(jwtService.getRefreshTokenExpirationSeconds(), ChronoUnit.SECONDS);

        RefreshToken refreshToken = new RefreshToken(user, tokenHash, expiry, deviceInfo);
        refreshTokenRepository.save(refreshToken);
    }

    private String resolveDisplayName(User user) {
        if (user.getRole() == Role.DONOR) {
            return donorProfileRepository.findByUser(user)
                    .map(p -> p.getFirstName() + " " + p.getLastName())
                    .orElse(user.getEmail());
        } else if (user.getRole() == Role.HOSPITAL) {
            return hospitalProfileRepository.findByUser(user)
                    .map(HospitalProfile::getHospitalName)
                    .orElse(user.getEmail());
        }
        return "Administrator (" + user.getEmail() + ")";
    }

    public static class AuthResult {
        private final AuthResponse authResponse;
        private final String rawRefreshToken;

        public AuthResult(AuthResponse authResponse, String rawRefreshToken) {
            this.authResponse = authResponse;
            this.rawRefreshToken = rawRefreshToken;
        }

        public AuthResponse getAuthResponse() {
            return authResponse;
        }

        public String getRawRefreshToken() {
            return rawRefreshToken;
        }
    }
}
