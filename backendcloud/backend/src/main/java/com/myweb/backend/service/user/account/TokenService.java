package com.myweb.backend.service.user.account;

import java.util.Map;

public interface TokenService {
    Map<String, String> refreshToken(String refreshToken);
    Map<String, String> logout(String token);
}