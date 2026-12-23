package com.bit235.wikiapp.config;

import com.bit235.wikiapp.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;

/**
 * Protects every /admin and /admin/** page.
 *
 * <p>Because login status is stored in the HTTP session, this check follows the
 * admin across every request:</p>
 * <ul>
 *   <li>Not signed in        -> redirect to the login page.</li>
 *   <li>Signed in as member  -> redirect to the forbidden page (admin only).</li>
 *   <li>Signed in as admin   -> allow the request.</li>
 * </ul>
 */
public class AdminAuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws IOException {
        HttpSession session = request.getSession(false);
        Object role = session == null ? null : session.getAttribute(AuthService.SESSION_ROLE);

        if (role == null) {
            // Show a friendly message on the login page after the redirect.
            request.getSession(true).setAttribute(AuthService.SESSION_NOTICE,
                    "Please sign in to access the admin console.");
            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        if (!AuthService.ROLE_ADMIN.equals(role)) {
            response.sendRedirect(request.getContextPath() + "/forbidden");
            return false;
        }
        return true;
    }
}