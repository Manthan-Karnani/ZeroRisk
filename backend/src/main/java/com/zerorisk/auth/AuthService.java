package com.zerorisk.auth;

import com.zerorisk.auth.dto.AuthResponse;
import com.zerorisk.auth.dto.LoginRequest;
import com.zerorisk.auth.dto.RegisterRequest;
import com.zerorisk.user.User;
import com.zerorisk.user.UserRepository;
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
        return new AuthResponse(user.getId(), user.getUsername());
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        User user = users.findByUsernameIgnoreCase(request.username().trim())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new InvalidCredentialsException();
        }
        return new AuthResponse(user.getId(), user.getUsername());
    }
}
