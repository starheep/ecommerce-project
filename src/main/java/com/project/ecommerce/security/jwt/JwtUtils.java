
package com.project.ecommerce.security.jwt;

import com.project.ecommerce.security.service.UserDetailsImpl;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

import javax.crypto.SecretKey;
import java.time.Duration;
import java.util.Date;

@Component
public class JwtUtils {

    private static final Logger logger =
            LoggerFactory.getLogger(JwtUtils.class);

    @Value("${spring.app.JwtexpirationMS}")
    private long jwtExpirationMS;

    @Value("${spring.app.jwtSecret}")
    private String jwtSecret;

    @Value("${spring.ecom.app.jwtCookieName}")
    private String jwtCookie;

    // Configurable cookie settings
    @Value("${spring.app.jwtCookieSecure:false}")
    private boolean cookieSecure;

    @Value("${spring.app.jwtCookieSameSite:Lax}")
    private String cookieSameSite;

    // Extract JWT from cookie
    public String getJwtFromCookies(HttpServletRequest request) {

        Cookie cookie = WebUtils.getCookie(request, jwtCookie);

        return cookie != null ? cookie.getValue() : null;
    }

    // Extract JWT from Authorization header
    public String getJwtFromHeader(HttpServletRequest request) {

        String bearerToken = request.getHeader("Authorization");

        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }

        return null;
    }

    // Generate login cookie
    public ResponseCookie getResponseCookie(
            UserDetailsImpl userPrincipal
    ) {

        String jwt = getJwtFromUsername(userPrincipal.getUsername());

        return ResponseCookie.from(jwtCookie, jwt)
                .path("/api")
                .maxAge(Duration.ofMillis(jwtExpirationMS))
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite(cookieSameSite)
                .build();
    }

    // Clear login cookie during logout
    public ResponseCookie getCleanJwtCookie() {

        return ResponseCookie.from(jwtCookie, "")
                .path("/api")
                .maxAge(Duration.ZERO)
                .httpOnly(true)
                .secure(cookieSecure)
                .sameSite(cookieSameSite)
                .build();
    }

    // Generate JWT
    public String getJwtFromUsername(String username) {

        Date now = new Date();

        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + jwtExpirationMS))
                .signWith(key())
                .compact();
    }

    // Extract username from JWT
    public String getUsernameFromJwt(String jwt) {

        return Jwts.parser()
                .verifyWith(key())
                .build()
                .parseSignedClaims(jwt)
                .getPayload()
                .getSubject();
    }

    // Generate signing key
    private SecretKey key() {

        return Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(jwtSecret)
        );
    }

    // Validate JWT
    public boolean validateToken(String token) {

        try {

            Jwts.parser()
                    .verifyWith(key())
                    .build()
                    .parseSignedClaims(token);

            return true;

        } catch (JwtException | IllegalArgumentException exception) {

            logger.error("JWT validation failed: {}",
                    exception.getMessage());

            return false;
        }
    }
}
