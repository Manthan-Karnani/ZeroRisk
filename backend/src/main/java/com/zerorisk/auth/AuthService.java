package com.zerorisk.auth;

import com.zerorisk.auth.dto.AuthResponse;
import com.zerorisk.auth.dto.LoginRequest;
import com.zerorisk.auth.dto.RegisterRequest;
import com.zerorisk.auth.lockout.LoginAttemptService;
import com.zerorisk.auth.lockout.LoginAttemptService.FailedLogin;
import com.zerorisk.user.User;
import com.zerorisk.user.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final LoginAttemptService loginAttempts;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder, LoginAttemptService loginAttempts) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.loginAttempts = loginAttempts;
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

    // Not @Transactional: each step of the lock-out check commits on its own, so a
    // failed attempt is saved even though this method then throws an exception.
    public AuthResponse login(LoginRequest request) {
        String username = request.username().trim();

        // 1. Locked? Refuse straight away, without even checking the password.
        loginAttempts.ensureNotLocked(username);

        // 2. Check the password. An unknown username counts as a wrong password.
        User user = users.findByUsernameIgnoreCase(username).orElse(null);
        if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            FailedLogin failure = recordFailure(username);
            if (failure.locked()) {
                throw loginAttempts.lockedUntil(failure.lockedUntil());
            }
            throw new InvalidCredentialsException(failure.attemptsLeft());
        }

        // 3. Correct password: forget the earlier mistakes.
        loginAttempts.recordSuccess(username);
        return new AuthResponse(user.getId(), user.getUsername());
    }

    /** The user behind a session's user id. Fails if there is none, or the account no longer exists. */
    public AuthResponse currentUser(Long userId) {
        if (userId == null) {
            throw new NotSignedInException();
        }
        return users.findById(userId)
                .map(user -> new AuthResponse(user.getId(), user.getUsername()))
                .orElseThrow(NotSignedInException::new);
    }

    private FailedLogin recordFailure(String username) {
        try {
            return loginAttempts.recordFailure(username);
        } catch (DataIntegrityViolationException | PessimisticLockingFailureException e) {
            // Two first-ever mistakes for the same name at the same moment both tried to
            // create its row. One lost; by now the row exists, so counting again works.
            return loginAttempts.recordFailure(username);
        }
    }
}
