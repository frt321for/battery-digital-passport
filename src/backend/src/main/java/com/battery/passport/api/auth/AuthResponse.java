package com.battery.passport.api.auth;

import com.battery.passport.domain.auth.Role;

public record AuthResponse(String token, String username, String displayName, Role role) {}
