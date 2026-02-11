package com.investor.config;

import com.investor.common.Result;
import com.investor.common.UserContents;
import com.investor.entity.po.User;
import com.investor.service.IUserService;
import com.investor.util.JwtUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import cn.hutool.json.JSONUtil;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthInterceptor implements HandlerInterceptor {
    private final IUserService userService;

    @Override
    public boolean preHandle(HttpServletRequest request,
            HttpServletResponse response,
            Object handle) throws IOException {
        String token = request.getHeader("Authorization");
        // 如果 Header 没有，尝试从参数获取 (SSE/WebSocket 常用)
        if (token == null || token.isEmpty()) {
            token = request.getParameter("token");
        }

        if (token == null || token.isEmpty()) {
            log.info("令牌为空");
            sendError(response, 401, "请先登录");
            return false;
        }

        // 统一处理 Bearer 前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        boolean verify = JwtUtil.verify(token);
        if (!verify) {
            log.info("token验证失败");
            sendError(response, 401, "登录已过期，请重新登录");
            return false;
        } else {
            Map<String, Object> userInfo = JwtUtil.getUserId(token);
            String role = userInfo.get("role").toString();
            Long userId = Long.valueOf(userInfo.get("userId").toString());
            User user = userService.getById(userId);
            if (user == null) {
                log.info("用户不存在");
                sendError(response, 401, "用户不存在");
                return false;
            }
            if ("BANNED".equals(user.getStatus())) {
                log.info("用户已被封禁");
                sendError(response, 401, "用户已被封禁");
                return false;
            }
            request.setAttribute("userId", userId);
            request.setAttribute("username", userInfo.get("username"));
            request.setAttribute("role", userInfo.get("role"));
            UserContents.setUserId(userId);
            UserContents.setUserName(userInfo.get("username").toString());
            UserContents.setUserRole(role);
            return true;
        }
    }

    public void sendError(HttpServletResponse response, Integer code, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(JSONUtil.toJsonStr(Result.failCMsg(code, message)));
    }

    @Override
    public void afterCompletion(HttpServletRequest request,
            HttpServletResponse response,
            Object handler,
            Exception ex) {
        UserContents.remove();
    }

}
