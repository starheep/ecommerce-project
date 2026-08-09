package com.project.ecommerce.security.jwt;

import com.project.ecommerce.security.service.UserDetailsImpl;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.persistence.Column;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.util.WebUtils;

import javax.crypto.SecretKey;
import java.security.Key;
import java.security.SignatureException;
import java.util.Base64;
import java.util.Date;

@Component
public class JwtUtils {


    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);
    @Value("${spring.app.JwtexpirationMS}")
    private long JwtexpirationMS;
    @Value("${spring.app.jwtSecret}")
    private String jwtSecret;
    @Value("${spring.ecom.app.jwtCookieName}")
    private String jwtCookie;

    //get jwt from header
//    public String getJwtFromHeader(HttpServletRequest request) {
//        String bearerToken = request.getHeader("Authorization");
//        logger.debug("Bearer Token: {}", bearerToken);
//        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
//            return bearerToken.substring(7);
//        }
//        return null;
//    }
    public String getJwtFromCookies(HttpServletRequest request) {
        Cookie cookie = WebUtils.getCookie(request, jwtCookie);
        if(cookie != null){
            return cookie.getValue();
        }
        else{
            return null;
        }
    }
    public String getJwtFromHeader(HttpServletRequest request) {
       String bearerToken = request.getHeader("Authorization");
       if(bearerToken != null && bearerToken.startsWith("Bearer ")){
           return bearerToken.substring(7);
       }
       return null;
    }
    public ResponseCookie  getResponseCookie(UserDetailsImpl userPrincipal) {
        String jwt = getJwtFromUsername(userPrincipal.getUsername());
        ResponseCookie cookie = ResponseCookie.from(jwtCookie , jwt)
                .path("/api")
                .maxAge(24*60*60)
                .httpOnly(false)
                .build();
        return cookie;

    }
    public ResponseCookie  getCleanJwtCookie() {
//        String jwt = getJwtFromUsername(userPrincipal.getUsername());
        ResponseCookie cookie = ResponseCookie.from(jwtCookie , null)
                .path("/api")
                .build();
        return cookie;

    }

    //get jwt from username
    public String getJwtFromUsername(String username) {
//        String username = userDetails.getUsername();
        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date((new Date().getTime() + JwtexpirationMS )))
                .signWith(key())
                .compact();

    }
    //get username from jwt
    public String getUsernameFromJwt(String jwt){
        return Jwts.parser()
                .verifyWith((SecretKey) key())
                .build()
                .parseSignedClaims(jwt)
                .getPayload().getSubject();
    }
    //generate signing key
    public Key key(){
       
        return Keys.hmacShaKeyFor(
                Decoders.BASE64.decode(jwtSecret)
        );
    }
    //validate Jwt token
    public boolean validateToken(String token){
        try {
            System.out.println("validate");
            Jwts.parser()
                    .verifyWith((SecretKey) key())
                    .build()
                    .parseClaimsJws(token);
            return true;
        }catch (MalformedJwtException e){
            logger.error(e.getMessage());
        }
        catch (ExpiredJwtException e){
            logger.error(e.getMessage());
        }
        catch (IllegalArgumentException e){
            logger.error(e.getMessage());
        }
        catch (UnsupportedJwtException e){
            logger.error(e.getMessage());
        }
        return false;
    }



}
