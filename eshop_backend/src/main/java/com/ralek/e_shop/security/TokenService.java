package com.ralek.e_shop.security;

import com.ralek.e_shop.user.ShopUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class TokenService {

    public static final String COOKIE_NAME = "access_token";
    private static final Duration TOKEN_LIFETIME = Duration.ofDays(1);

    private final JwtEncoder jwtEncoder;
    private final boolean secureCookie;

    public TokenService(JwtEncoder jwtEncoder, @Value("${app.cookie.secure:false}") boolean secureCookie) {
        this.jwtEncoder = jwtEncoder;
        this.secureCookie = secureCookie;
    }

    public ResponseCookie createAccessCookie(ShopUser user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("e-shop")
                .issuedAt(now)
                .expiresAt(now.plus(TOKEN_LIFETIME))
                .subject(user.getId().toString())          
                .claim("scope", user.getRole().name())     
                .build();

        String token = jwtEncoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
        return buildCookie(token, TOKEN_LIFETIME);
    }

    public ResponseCookie clearAccessCookie() {
        return buildCookie("", Duration.ZERO);             
    }

    private ResponseCookie buildCookie(String value, Duration maxAge) {
        return ResponseCookie.from(COOKIE_NAME, value)
                .httpOnly(true)        
                .secure(secureCookie)
                .sameSite("Strict")    
                .path("/")
                .maxAge(maxAge)        
                .build();
    }
}