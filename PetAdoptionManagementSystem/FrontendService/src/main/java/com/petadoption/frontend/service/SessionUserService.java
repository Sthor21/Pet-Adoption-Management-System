package com.petadoption.frontend.service;

import com.petadoption.frontend.dto.AuthDtoClasses.UserInfo;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

@Service
public class SessionUserService {

    public static final String SESSION_USER     = "LOGGED_USER";
    public static final String SESSION_TOKEN    = "JWT_TOKEN";
    public static final String SESSION_ROLE     = "USER_ROLE";
    public static final String SESSION_USERNAME = "USERNAME";
    public static final String SESSION_USER_ID  = "USER_ID";

    /** Store user info in session after successful login */
    public void saveToSession(HttpSession session, UserInfo user) {
        session.setAttribute(SESSION_TOKEN,    user.getToken());
        session.setAttribute(SESSION_ROLE,     user.getRole());
        session.setAttribute(SESSION_USERNAME, user.getUsername());
        session.setAttribute(SESSION_USER_ID,  user.getUserId());
        session.setAttribute(SESSION_USER,     user);
    }

    /** Get the stored JWT token */
    public String getToken(HttpSession session) {
        return (String) session.getAttribute(SESSION_TOKEN);
    }

    /** Get the logged-in user's role */
    public String getRole(HttpSession session) {
        return (String) session.getAttribute(SESSION_ROLE);
    }

    /** Get the logged-in user's ID */
    public Long getUserId(HttpSession session) {
        return (Long) session.getAttribute(SESSION_USER_ID);
    }

    /** Get the logged-in username */
    public String getUsername(HttpSession session) {
        return (String) session.getAttribute(SESSION_USERNAME);
    }

    /** Get full UserInfo object */
    public UserInfo getUser(HttpSession session) {
        return (UserInfo) session.getAttribute(SESSION_USER);
    }

    /** Check if user is logged in */
    public boolean isLoggedIn(HttpSession session) {
        return session != null && session.getAttribute(SESSION_TOKEN) != null;
    }

    /** Redirect path based on role */
    public String getDashboardPath(String role) {
        return switch (role.toUpperCase()) {
            case "ADMIN"     -> "/admin/dashboard";
            case "STAFF"     -> "/staff/dashboard";
            case "ADOPTER"   -> "/adopters/dashboard";
            case "VOLUNTEER" -> "/volunteer/dashboard";
            case "VET"       -> "/vet/dashboard";
            default          -> "/home";
        };
    }
}