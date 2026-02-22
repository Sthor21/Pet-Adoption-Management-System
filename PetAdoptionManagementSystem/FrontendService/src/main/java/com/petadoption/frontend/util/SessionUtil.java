//package com.petadoption.frontend.util;
//import jakarta.servlet.http.HttpSession;
//
//public class SessionUtil {
//
//    // Session attribute keys
//    private static final String JWT_TOKEN = "jwt_token";
//    private static final String USER_ID = "user_id";
//    private static final String USERNAME = "username";
//    private static final String ROLE = "role";
//    private static final String FULL_NAME = "full_name";
//    private static final String EMAIL = "email";
//
//    /**
//     * Get JWT token from session
//     */
//    public static String getToken(HttpSession session) {
//        return (String) session.getAttribute(JWT_TOKEN);
//    }
//
//    /**
//     * Get user ID from session
//     */
//    public static Long getUserId(HttpSession session) {
//        Object userId = session.getAttribute(USER_ID);
//        return userId != null ? ((Number) userId).longValue() : null;
//    }
//
//    /**
//     * Get username from session
//     */
//    public static String getUsername(HttpSession session) {
//        return (String) session.getAttribute(USERNAME);
//    }
//
//    /**
//     * Get user role from session
//     */
//    public static String getRole(HttpSession session) {
//        return (String) session.getAttribute(ROLE);
//    }
//
//    /**
//     * Get full name from session
//     */
//    public static String getFullName(HttpSession session) {
//        return (String) session.getAttribute(FULL_NAME);
//    }
//
//    /**
//     * Get email from session
//     */
//    public static String getEmail(HttpSession session) {
//        return (String) session.getAttribute(EMAIL);
//    }
//
//    /**
//     * Check if user is authenticated
//     */
//    public static boolean isAuthenticated(HttpSession session) {
//        return getToken(session) != null;
//    }
//
//    /**
//     * Check if user has specific role
//     */
//    public static boolean hasRole(HttpSession session, String role) {
//        String userRole = getRole(session);
//        return userRole != null && userRole.equalsIgnoreCase(role);
//    }
//
//    /**
//     * Set user session after successful login
//     */
//    public static void setUserSession(HttpSession session,
//                                      String token,
//                                      Long userId,
//                                      String username,
//                                      String role,
//                                      String fullName,
//                                      String email) {
//        session.setAttribute(JWT_TOKEN, token);
//        session.setAttribute(USER_ID, userId);
//        session.setAttribute(USERNAME, username);
//        session.setAttribute(ROLE, role);
//        session.setAttribute(FULL_NAME, fullName);
//        session.setAttribute(EMAIL, email);
//    }
//
//    /**
//     * Clear user session (logout)
//     */
//    public static void clearSession(HttpSession session) {
//        session.invalidate();
//    }
//}