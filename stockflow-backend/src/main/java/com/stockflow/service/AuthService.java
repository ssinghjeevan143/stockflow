package com.stockflow.service;

import com.stockflow.dto.AuthResponse;
import com.stockflow.dto.LoginRequest;
import com.stockflow.dto.SignupRequest;
import com.stockflow.entity.Organization;
import com.stockflow.entity.User;
import com.stockflow.exception.DuplicateEmailException;
import com.stockflow.repository.OrganizationRepository;
import com.stockflow.repository.UserRepository;
import com.stockflow.security.JwtService;
import com.stockflow.security.UserPrincipal;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final OrganizationRepository organizationRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, OrganizationRepository organizationRepository,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userRepository = userRepository;
        this.organizationRepository = organizationRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse signup(SignupRequest request) {
        String email = request.email().trim().toLowerCase();
        if (userRepository.findByEmail(email).isPresent()) {
            throw new DuplicateEmailException("An account with this email already exists");
        }
        Organization organization = organizationRepository.saveAndFlush(
                new Organization(request.organizationName().trim()));
        User user = new User(email, passwordEncoder.encode(request.password()), organization);
        try {
            user = userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateEmailException("An account with this email already exists");
        }
        return createAuthResponse(user);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email().trim().toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }
        return createAuthResponse(user);
    }

    private AuthResponse createAuthResponse(User user) {
        UserPrincipal principal = new UserPrincipal(user);
        return new AuthResponse(jwtService.generateToken(principal), "Bearer",
                jwtService.getExpirationMs() / 1000, user.getId(), user.getEmail(),
                user.getOrganization().getId(), user.getOrganization().getName());
    }
}
