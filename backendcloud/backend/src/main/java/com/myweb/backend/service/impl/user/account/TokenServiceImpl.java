package com.myweb.backend.service.impl.user.account;

import com.myweb.backend.service.TokenBlacklistService;
import com.myweb.backend.service.user.account.TokenService;
import com.myweb.backend.utils.JwtUtil;
import io.jsonwebtoken.Claims;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class TokenServiceImpl implements TokenService {

    @Autowired
    private TokenBlacklistService tokenBlacklistService;

    @Override
    public Map<String, String> refreshToken(String refreshToken) {
        Map<String, String> map = new HashMap<>();
        try {
            Claims claims = JwtUtil.parseJWT(refreshToken);

            if (!JwtUtil.isRefreshToken(claims)) {
                map.put("success_message", "error");
                map.put("error_message", "Invalid token type");
                return map;
            }

            String tokenId = JwtUtil.getTokenId(claims);
            if (tokenId != null && tokenBlacklistService.isBlacklisted(tokenId)) {
                map.put("success_message", "error");
                map.put("error_message", "Token has been revoked");
                return map;
            }

            String userId = claims.getSubject();
            String newAccessToken = JwtUtil.createAccessToken(userId);
            String newRefreshToken = JwtUtil.createRefreshToken(userId);

            long oldExpireTime = JwtUtil.getExpirationTime(claims);
            if (tokenId != null) {
                tokenBlacklistService.addToBlacklist(tokenId, oldExpireTime - System.currentTimeMillis());
            }

            map.put("success_message", "success");
            map.put("access_token", newAccessToken);
            map.put("refresh_token", newRefreshToken);
        } catch (Exception e) {
            map.put("success_message", "error");
            map.put("error_message", "Invalid refresh token");
        }
        return map;
    }

    @Override
    public Map<String, String> logout(String token) {
        Map<String, String> map = new HashMap<>();
        try {
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
            }
            Claims claims = JwtUtil.parseJWT(token);
            String tokenId = JwtUtil.getTokenId(claims);
            long expireTime = JwtUtil.getExpirationTime(claims);
            if (tokenId != null) {
                tokenBlacklistService.addToBlacklist(tokenId, expireTime - System.currentTimeMillis());
            }
            map.put("success_message", "success");
        } catch (Exception e) {
            map.put("success_message", "error");
            map.put("error_message", "Invalid token");
        }
        return map;
    }
}