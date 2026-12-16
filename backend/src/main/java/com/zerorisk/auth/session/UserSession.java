package com.zerorisk.auth.session;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;

/**
 * Remembers who is signed in, using the server's HTTP session.
 *
 * The browser only holds a random session id in an HttpOnly cookie (JSESSIONID),
 * so page scripts cannot read or steal it. The user id itself stays on the server.
 */
@Component
public class UserSession {

    private static final String USER_ID = "zerorisk.userId";

    /** Starts a fresh session for this user. */
    public void signIn(HttpServletRequest request, Long userId) {
        // Throw away any session from before signing in and issue a new id,
        // so a session id planted before sign-in is worthless (session fixation).
        HttpSession old = request.getSession(false);
        if (old != null) {
            old.invalidate();
        }
        request.getSession(true).setAttribute(USER_ID, userId);
    }

    /** The signed-in user's id, or null when nobody is signed in. */
    public Long userId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null ? null : (Long) session.getAttribute(USER_ID);
    }

    public void signOut(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }
}
