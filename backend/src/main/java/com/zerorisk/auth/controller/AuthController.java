package com.zerorisk.auth.controller;

import com.zerorisk.auth.dto.AuthResponse;
import com.zerorisk.auth.dto.LoginRequest;
import com.zerorisk.auth.dto.RegisterRequest;
import com.zerorisk.auth.service.AuthService;
import com.zerorisk.auth.session.UserSession;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final UserSession session;

    public AuthController(AuthService authService, UserSession session) {
        this.authService = authService;
        this.session = session;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        AuthResponse user = authService.login(request);
        session.signIn(http, user.getId());
        return user;
    }

    /** Who is signed in. 401 when nobody is. */
    @GetMapping("/me")
    public AuthResponse me(HttpServletRequest http) {
        return authService.currentUser(session.userId(http));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest http) {
        session.signOut(http);
    }
}
