package com.myweb.backend.service;

public interface TokenBlacklistService {
    void addToBlacklist(String tokenId, long expireTimeMillis);
    boolean isBlacklisted(String tokenId);
}