
package com.project.ecommerce.security.jwt;

import com.project.ecommerce.security.service.UserDetailsServiceImpl;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class AuthTokenFilter extends OncePerRequestFilter {

    private static final Logger logger =
            LoggerFactory.getLogger(AuthTokenFilter.class);

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        logger.debug(
                "AuthTokenFilter called for URI: {}",
                request.getRequestURI()
        );

        try {

            // Don't replace an existing authentication.
            Authentication existingAuthentication =
                    SecurityContextHolder.getContext().getAuthentication();

            if (existingAuthentication == null ||
                    !existingAuthentication.isAuthenticated()) {

                String jwt = parseJwt(request);

                if (jwt != null && jwtUtils.validateToken(jwt)) {

                    String username =
                            jwtUtils.getUsernameFromJwt(jwt);

                    UserDetails userDetails =
                            userDetailsService.loadUserByUsername(username);

                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );

                    authentication.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)
                    );

                    SecurityContextHolder.getContext()
                            .setAuthentication(authentication);
                }
            }

        } catch (UsernameNotFoundException exception) {

            SecurityContextHolder.clearContext();

            logger.warn(
                    "JWT authentication failed because the user was not found"
            );

        } catch (Exception exception) {

            SecurityContextHolder.clearContext();

            logger.error(
                    "JWT authentication failed: {}",
                    exception.getMessage()
            );
        }

        filterChain.doFilter(request, response);
    }

    private String parseJwt(HttpServletRequest request) {

        String jwtFromCookie =
                jwtUtils.getJwtFromCookies(request);

        if (jwtFromCookie != null && !jwtFromCookie.isBlank()) {
            return jwtFromCookie;
        }

        String jwtFromHeader =
                jwtUtils.getJwtFromHeader(request);

        if (jwtFromHeader != null && !jwtFromHeader.isBlank()) {
            return jwtFromHeader;
        }

        return null;
    }
}
