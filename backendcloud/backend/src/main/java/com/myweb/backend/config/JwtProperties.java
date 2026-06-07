package com.myweb.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

    private String secret;
    private long accessTokenTtl;
    private long refreshTokenTtl;
    private String tokenTypeAccess;
    private String tokenTypeRefresh;
    private String claimTokenType;
    private String blacklistPrefix;

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public long getAccessTokenTtl() {
        return accessTokenTtl;
    }

    public void setAccessTokenTtl(long accessTokenTtl) {
        this.accessTokenTtl = accessTokenTtl;
    }

    public long getRefreshTokenTtl() {
        return refreshTokenTtl;
    }

    public void setRefreshTokenTtl(long refreshTokenTtl) {
        this.refreshTokenTtl = refreshTokenTtl;
    }

    public String getTokenTypeAccess() {
        return tokenTypeAccess;
    }

    public void setTokenTypeAccess(String tokenTypeAccess) {
        this.tokenTypeAccess = tokenTypeAccess;
    }

    public String getTokenTypeRefresh() {
        return tokenTypeRefresh;
    }

    public void setTokenTypeRefresh(String tokenTypeRefresh) {
        this.tokenTypeRefresh = tokenTypeRefresh;
    }

    public String getClaimTokenType() {
        return claimTokenType;
    }

    public void setClaimTokenType(String claimTokenType) {
        this.claimTokenType = claimTokenType;
    }

    public String getBlacklistPrefix() {
        return blacklistPrefix;
    }

    public void setBlacklistPrefix(String blacklistPrefix) {
        this.blacklistPrefix = blacklistPrefix;
    }
}