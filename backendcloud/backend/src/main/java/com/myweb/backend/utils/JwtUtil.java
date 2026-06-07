package com.myweb.backend.utils;

import com.myweb.backend.config.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Component
public class JwtUtil {

    private static JwtProperties jwtProperties;

    @Autowired
    public void setJwtProperties(JwtProperties jwtProperties) {
        JwtUtil.jwtProperties = jwtProperties;
    }

    @Deprecated
    public static final long JWT_TTL = 60 * 60 * 1000L * 24 * 14;

    @Deprecated
    public static final String JWT_KEY = "asdhiuh2b312udsbfusdgbfsbfdiuqwwabhgeuydqwweqgfhgjk567";

    public static String getUUID() {
        return UUID.randomUUID().toString().replaceAll("-", "");
    }

    @Deprecated
    public static String createJWT(String subject) {
        return createAccessToken(subject);
    }

    public static String createAccessToken(String subject) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(jwtProperties.getClaimTokenType(), jwtProperties.getTokenTypeAccess());
        return createJwtWithClaims(subject, claims, jwtProperties.getAccessTokenTtl(), getUUID());
    }

    public static String createRefreshToken(String subject) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(jwtProperties.getClaimTokenType(), jwtProperties.getTokenTypeRefresh());
        return createJwtWithClaims(subject, claims, jwtProperties.getRefreshTokenTtl(), getUUID());
    }

    private static String createJwtWithClaims(String subject, Map<String, Object> claims, long ttlMillis, String uuid) {
        SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HS256;
        SecretKey secretKey = generalKey();
        long nowMillis = System.currentTimeMillis();
        Date now = new Date(nowMillis);
        long expMillis = nowMillis + ttlMillis;
        Date expDate = new Date(expMillis);
        return Jwts.builder()
                .setId(uuid)
                .setSubject(subject)
                .setIssuer("sg")
                .setIssuedAt(now)
                .addClaims(claims)
                .signWith(signatureAlgorithm, secretKey)
                .setExpiration(expDate)
                .compact();
    }

    @Deprecated
    private static JwtBuilder getJwtBuilder(String subject, Long ttlMillis, String uuid) {
        SignatureAlgorithm signatureAlgorithm = SignatureAlgorithm.HS256;
        SecretKey secretKey = generalKey();
        long nowMillis = System.currentTimeMillis();
        Date now = new Date(nowMillis);
        if (ttlMillis == null) {
            ttlMillis = JwtUtil.JWT_TTL;
        }
        long expMillis = nowMillis + ttlMillis;
        Date expDate = new Date(expMillis);
        return Jwts.builder()
                .setId(uuid)
                .setSubject(subject)
                .setIssuer("sg")
                .setIssuedAt(now)
                .signWith(signatureAlgorithm, secretKey)
                .setExpiration(expDate);
    }

    public static SecretKey generalKey() {
        String secret = jwtProperties != null ? jwtProperties.getSecret() : JWT_KEY;
        byte[] encodeKey = Base64.getDecoder().decode(secret);
        return new SecretKeySpec(encodeKey, 0, encodeKey.length, "HmacSHA256");
    }

    public static Claims parseJWT(String jwt) throws Exception {
        SecretKey secretKey = generalKey();
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(jwt)
                .getBody();
    }

    public static String getTokenType(Claims claims) {
        if (jwtProperties == null) {
            return null;
        }
        Object tokenType = claims.get(jwtProperties.getClaimTokenType());
        return tokenType != null ? tokenType.toString() : null;
    }

    public static boolean isAccessToken(Claims claims) {
        if (jwtProperties == null) {
            return true;
        }
        String tokenType = getTokenType(claims);
        return tokenType == null || jwtProperties.getTokenTypeAccess().equals(tokenType);
    }

    public static boolean isRefreshToken(Claims claims) {
        if (jwtProperties == null) {
            return false;
        }
        return jwtProperties.getTokenTypeRefresh().equals(getTokenType(claims));
    }

    public static String getTokenId(Claims claims) {
        return claims.getId();
    }

    public static long getExpirationTime(Claims claims) {
        return claims.getExpiration().getTime();
    }
}

