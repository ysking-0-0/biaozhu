package com.bytefactory.annotation.platform.filter;

import com.bytefactory.annotation.platform.config.OrganizationConfig;
import com.bytefactory.annotation.platform.context.OrganizationContext;
import com.bytefactory.annotation.platform.getuserinfo.utils.CurrentUserUtils;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * 机构过滤器 - 从Token中提取机构ID并设置到上下文
 * 
 * @author ByteFactory
 * @version 1.0.0
 */
@Slf4j
@Component
@Order(1)
public class OrganizationFilter implements Filter {

    private final OrganizationConfig organizationConfig;

    public OrganizationFilter(OrganizationConfig organizationConfig) {
        this.organizationConfig = organizationConfig;
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        String requestPath = httpRequest.getRequestURI();
        
        try {
            // 检查是否启用机构机制且路径未被排除
            if (organizationConfig.isEnable() && !organizationConfig.isPathExcluded(requestPath)) {
                // 从JWT Token中获取机构ID
                String orgId = CurrentUserUtils.getOrgId();
                
                if (orgId != null && !orgId.isEmpty()) {
                    OrganizationContext.setOrganizationId(orgId);
                    log.debug("设置机构ID到上下文: {}, 请求路径: {}", orgId, requestPath);
                } else {
                    log.warn("未能获取到机构ID, 请求路径: {}", requestPath);
                }
            }
            
            chain.doFilter(request, response);
            
        } catch (ExpiredJwtException e) {
            // JWT Token 过期，记录日志但不抛出异常，让后续过滤器处理认证
            log.warn("JWT Token 已过期, 请求路径: {}, 过期时间: {}", requestPath, e.getClaims().getExpiration());
            // 继续过滤器链，让 JwtAuthenticationFilter 或其他认证机制处理
            chain.doFilter(request, response);
        } catch (JwtException e) {
            // 其他 JWT 解析异常，记录日志但继续执行
            log.warn("JWT Token 解析失败, 请求路径: {}, 错误: {}", requestPath, e.getMessage());
            chain.doFilter(request, response);
        } finally {
            // 请求结束后清空ThreadLocal
            OrganizationContext.clear();
            log.debug("清空机构上下文, 请求路径: {}", requestPath);
        }
    }
}
