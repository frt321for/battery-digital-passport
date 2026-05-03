package com.battery.passport.api;

import com.battery.passport.api.auth.AuthResponse;
import com.battery.passport.api.auth.LoginRequest;
import com.battery.passport.api.auth.RegisterRequest;
import com.battery.passport.common.ApiResponse;
import com.battery.passport.config.JwtUtil;
import com.battery.passport.domain.auth.Role;
import com.battery.passport.domain.auth.User;
import com.battery.passport.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(UserRepository userRepository,
                          PasswordEncoder passwordEncoder,
                          JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        User user = userRepository.findByUsername(req.username())
                .orElseThrow(() -> new IllegalArgumentException("用户名或密码错误"));

        if (!user.isEnabled()) {
            throw new IllegalStateException("账号已被禁用");
        }

        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());
        return ApiResponse.ok(new AuthResponse(
                token, user.getUsername(), user.getDisplayName(), user.getRole()));
    }

    @PostMapping("/register")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest req) {
        if (userRepository.existsByUsername(req.username())) {
            throw new IllegalArgumentException("用户名已存在");
        }

        User user = new User();
        user.setUsername(req.username());
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setDisplayName(req.displayName() != null ? req.displayName() : req.username());
        user.setRole(req.role() != null ? req.role() : Role.OPERATOR);
        user.setEnabled(true);

        User saved = userRepository.save(user);
        String token = jwtUtil.generateToken(saved.getUsername(), saved.getRole().name());
        return ApiResponse.ok(new AuthResponse(
                token, saved.getUsername(), saved.getDisplayName(), saved.getRole()));
    }

    @GetMapping("/me")
    public ApiResponse<AuthResponse> me(@RequestAttribute(required = false) User user) {
        if (user == null) {
            throw new IllegalStateException("未登录");
        }
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().name());
        return ApiResponse.ok(new AuthResponse(
                token, user.getUsername(), user.getDisplayName(), user.getRole()));
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<?> listUsers() {
        return ApiResponse.ok(userRepository.findAll().stream()
                .map(u -> new AuthResponse(null, u.getUsername(), u.getDisplayName(), u.getRole()))
                .toList());
    }
}
