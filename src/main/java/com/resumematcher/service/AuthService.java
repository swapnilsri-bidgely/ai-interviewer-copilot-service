package com.resumematcher.service;

import com.resumematcher.dto.AuthResponse;
import com.resumematcher.dto.LoginRequest;
import com.resumematcher.dto.SignupRequest;
import com.resumematcher.entity.HrUser;
import com.resumematcher.repository.HrUserRepository;
import com.resumematcher.security.JwtUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final HrUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(HrUserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Register a new HR team member.
     */
    public AuthResponse signup(SignupRequest request) {
        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered: " + request.getEmail());
        }

        HrUser user = new HrUser();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());
        user.setDepartment(request.getDepartment());
        user.setRole("HR_TEAM");

        HrUser saved = userRepository.save(user);
        log.info("New HR user registered: {} (id={})", saved.getEmail(), saved.getId());

        // Generate JWT token immediately after signup
        String token = jwtUtil.generateToken(saved.getId(), saved.getEmail(),
                saved.getFullName(), saved.getRole());

        return new AuthResponse(token, saved.getId(), saved.getEmail(),
                saved.getFullName(), saved.getRole());
    }

    /**
     * Authenticate an existing HR user and return a JWT token.
     */
    public AuthResponse login(LoginRequest request) {
        HrUser user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        String token = jwtUtil.generateToken(user.getId(), user.getEmail(),
                user.getFullName(), user.getRole());

        log.info("HR user logged in: {} (id={})", user.getEmail(), user.getId());

        return new AuthResponse(token, user.getId(), user.getEmail(),
                user.getFullName(), user.getRole());
    }
}
