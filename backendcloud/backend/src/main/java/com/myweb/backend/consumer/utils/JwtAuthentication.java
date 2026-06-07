package com.myweb.backend.consumer.utils;

import com.myweb.backend.service.TokenBlacklistService;
import com.myweb.backend.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class JwtAuthentication {

    private static TokenBlacklistService tokenBlacklistService;

    @Autowired
    public void setTokenBlacklistService(TokenBlacklistService tokenBlacklistService) {
        JwtAuthentication.tokenBlacklistService = tokenBlacklistService;
    }

    public static Integer getUserId(String token){
        int userId = -1;
        try {
            Claims claims = JwtUtil.parseJWT(token);

            if (!JwtUtil.isAccessToken(claims)) {
                return -1;
            }

            String tokenId = JwtUtil.getTokenId(claims);
            if (tokenId != null && tokenBlacklistService != null && tokenBlacklistService.isBlacklisted(tokenId)) {
                return -1;
            }

            userId =  Integer.parseInt(claims.getSubject());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return userId;
    }
}
