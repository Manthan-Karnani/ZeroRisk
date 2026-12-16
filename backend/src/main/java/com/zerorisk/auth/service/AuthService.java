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
            // Two sign-ups with the same name at the same moment: the unique index catches it.
            throw new UsernameTakenException();
        }
        return AuthResponse.of(user);
    }

    public AuthResponse login(LoginRequest request) {
        String username = request.username().trim();

        // An unknown username gets the same error as a wrong password.
        User user = users.findByUsernameIgnoreCase(username).orElse(null);
        if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        return AuthResponse.of(user);
    }

    /** The user behind a session's user id. Fails if there is none, or the account no longer exists. */
    public AuthResponse currentUser(Long userId) {
        if (userId == null) {
            throw new NotSignedInException();
        }
        return users.findById(userId)
                .map(AuthResponse::of)
                .orElseThrow(NotSignedInException::new);
    }
}
