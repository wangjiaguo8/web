package com.demo.web.security;

import com.demo.web.model.Role;

public record UserPrincipal(Long userId, String username, Role role) {}
