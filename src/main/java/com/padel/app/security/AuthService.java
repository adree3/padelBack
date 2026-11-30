package com.padel.app.security;

public interface AuthService {

    AuthResponse login(AuthRequest request);
}
