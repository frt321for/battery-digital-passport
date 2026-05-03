package com.battery.passport.api.auth;

import com.battery.passport.domain.auth.Role;

public record RegisterRequest(String username, String password, String displayName, Role role) {}
