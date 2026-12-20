package com.zerorisk.auth.service;

import com.zerorisk.auth.dto.AuthResponse;
import com.zerorisk.auth.dto.LoginRequest;
import com.zerorisk.auth.dto.RegisterRequest;
import com.zerorisk.auth.exception.InvalidCredentialsException;
import com.zerorisk.auth.exception.NotSignedInException;
import com.zerorisk.auth.exception.UsernameTakenException;
import com.zerorisk.user.entity.User;
import com.zerorisk.user.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String username = request.username().trim();

        if (users.existsByUsernameIgnoreCase(username)) {
            throw new UsernameTakenException();
        }

        User user = new User(username, passwordEncoder.encode(request.password()));
        try {
            user = users.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
           
            throw new UsernameTakenException();
        }
        return AuthResponse.of(user);
    }

    public AuthResponse login(LoginRequest request) {
        String username = request.username().trim();

        
        User user = users.findByUsernameIgnoreCase(username).orElse(null);
        if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        return AuthResponse.of(user);
    }

   
    public AuthResponse currentUser(Long userId) {
        if (userId == null) {
            throw new NotSignedInException();
        }
        User user = users.findById(userId).orElse(null);
        if (user == null) {
            throw new NotSignedInException();
        }
        return AuthResponse.of(user);
    }
}
