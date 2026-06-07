package com.myweb.backend.controller.user.account;

import com.myweb.backend.service.user.CodeServer;
import com.myweb.backend.service.user.account.LoginService;
import com.myweb.backend.service.user.account.TokenService;
import com.myweb.backend.utils.form.LoginForm;
import org.apache.tomcat.util.http.fileupload.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.imageio.ImageIO;
import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;

@RestController
public class LoginController {
    @Autowired
    private LoginService loginService;
    
    @Autowired
    private CodeServer codeServer;

    @Autowired
    private TokenService tokenService;
    
    @PostMapping("/api/user/account/token/")
    public Map<String, String> getToken(@RequestBody LoginForm loginForm) {
        return loginService.getToken(loginForm);
    }

    @PostMapping("/api/user/account/token/refresh/")
    public Map<String, String> refreshToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refresh_token");
        return tokenService.refreshToken(refreshToken);
    }

    @PostMapping("/api/user/account/logout/")
    public Map<String, String> logout(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        return tokenService.logout(token);
    }
    
    @GetMapping("/api/kaptcha.jpg/")
    public void kaptcha(HttpServletResponse response, String uuid) throws IOException {
        response.setHeader("Cache-Control", "no-store, no-cache");
        response.setContentType("image/jpeg");
        ServletOutputStream outputStream = response.getOutputStream();
        ImageIO.write(codeServer.createKaptcha(uuid), "jpg", outputStream);
        IOUtils.closeQuietly(outputStream);
    }


}
