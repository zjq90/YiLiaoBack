package com.yiliao.admin.interceptor;

import com.alibaba.fastjson.JSON;
import com.yiliao.admin.common.Result;
import com.yiliao.admin.util.JwtTokenUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    @Autowired
    private JwtTokenUtil jwtTokenUtil;

    private static final String[] EXCLUDE_PATHS = {
            "/admin/login",
            "/customer/login",
            "/customer/register"
    };

    private static final String[] EXCLUDE_SUFFIXES = {
            ".html",
            ".css",
            ".js",
            ".png",
            ".jpg",
            ".gif",
            ".ico"
    };

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String requestURI = request.getRequestURI();

        for (String excludePath : EXCLUDE_PATHS) {
            if (requestURI.equals(excludePath)) {
                return true;
            }
        }

        for (String suffix : EXCLUDE_SUFFIXES) {
            if (requestURI.endsWith(suffix)) {
                return true;
            }
        }

        String token = getTokenFromRequest(request);

        if (!StringUtils.hasText(token)) {
            handleUnauthorized(response, "未登录或登录已过期");
            return false;
        }

        if (!jwtTokenUtil.validateToken(token)) {
            handleUnauthorized(response, "登录已过期，请重新登录");
            return false;
        }

        Long userId = jwtTokenUtil.getUserIdFromToken(token);
        String username = jwtTokenUtil.getUsernameFromToken(token);

        request.setAttribute("userId", userId);
        request.setAttribute("username", username);

        return true;
    }

    private String getTokenFromRequest(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            return header.substring(7);
        }

        String token = request.getParameter("token");
        if (StringUtils.hasText(token)) {
            return token;
        }

        return null;
    }

    private void handleUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");

        Result<Object> result = Result.error(401, message);
        response.getWriter().write(JSON.toJSONString(result));
        response.getWriter().flush();
    }
}