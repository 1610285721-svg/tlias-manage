package org.example.interceptor;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.example.utils.JwtUtils;
import org.example.utils.UserContext;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Slf4j
@Component
public class TokenInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestURI = request.getRequestURI();

        if (requestURI.contains("/login")) {
            log.info("登录请求，放行");
            return true;
        }

        String token = request.getHeader("token");

        if (token == null || token.equals("")) {
            log.info("请求头中无token，返回401状态码");
            response.setStatus(401);
            return false;
        }

        try {
            Claims claims = JwtUtils.parseToken(token);
            // 存储当前用户信息到ThreadLocal
            Integer userId = claims.get("id", Integer.class);
            String username = claims.get("username", String.class);
            UserContext.set(userId, username);
        } catch (Exception e) {
            log.info("令牌校验失败，返回401状态码");
            response.setStatus(401);
            return false;
        }

        log.info("令牌校验通过，放行");
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        // 清理ThreadLocal
        UserContext.remove();
    }
}
