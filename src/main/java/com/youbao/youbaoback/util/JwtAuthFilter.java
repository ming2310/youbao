package com.youbao.youbaoback.util;

import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class JwtAuthFilter extends OncePerRequestFilter {
    
    private final JwtUtils jwtUtils;
    
    public JwtAuthFilter(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }
    
    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws IOException, ServletException {
        try {
            String token = parseToken(request);
            if (token != null && jwtUtils.validateToken(token)) {
                String openid = jwtUtils.getOpenidFromToken(token);
                
                // 将openid设置到请求属性中，供后续使用
                request.setAttribute("openid", openid);
            }
        } catch (Exception e) {
            logger.error("JWT处理失败", e);
        }
        
        filterChain.doFilter(request, response);
    }
    
    private String parseToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            return header.substring(7);
        }
        return null;
    }

}