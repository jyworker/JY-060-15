package com.myweb.backend.service.impl;

import com.myweb.backend.config.JwtProperties;
import com.myweb.backend.service.TokenBlacklistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class TokenBlacklistServiceImpl implements TokenBlacklistService {

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Autowired
    private JwtProperties jwtProperties;

    @Override
    public void addToBlacklist(String tokenId, long expireTimeMillis) {
        String key = jwtProperties.getBlacklistPrefix() + tokenId;
        long ttlSeconds = Math.max(1, expireTimeMillis / 1000);
        stringRedisTemplate.opsForValue().set(key, "1", ttlSeconds, TimeUnit.SECONDS);
    }

    @Override
    public boolean isBlacklisted(String tokenId) {
        if (tokenId == null || tokenId.isEmpty()) {
            return false;
        }
        String key = jwtProperties.getBlacklistPrefix() + tokenId;
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(key));
    }
}