package com.liftore.apis.component;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

@Component
public class CookieComponent {

    private static final int COOKIE_EXPIRY = 7 * 24 * 60 * 60; // 7 days

    /**
     * Writes or updates a cookie in the response.
     *
     * @param response    HttpServletResponse object
     * @param cookieName  Name of the cookie
     * @param cookieValue Value to be set for the cookie
     */
    public void writeOrUpdateCookie(HttpServletResponse response, String cookieName, String cookieValue, boolean isExpire) {
        Cookie cookie = new Cookie(cookieName, cookieValue);
        cookie.setHttpOnly(true); // Secure the cookie from client-side scripts
        cookie.setSecure(true);  // Set to true if using HTTPS
        cookie.setPath("/");      // Accessible on the entire site
        if (isExpire) {
            cookie.setMaxAge(COOKIE_EXPIRY); // Cookie expiration in seconds
        } else {
            cookie.setMaxAge(0);
        }

        response.addCookie(cookie);
    }
}