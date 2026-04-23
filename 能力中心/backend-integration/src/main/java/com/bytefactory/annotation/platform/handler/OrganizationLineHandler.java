package com.bytefactory.annotation.platform.handler;

import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import com.bytefactory.annotation.platform.backend_layout.util.JwtUtil;
import com.bytefactory.annotation.platform.config.OrganizationConfig;
import com.bytefactory.annotation.platform.context.OrganizationContext;
import com.bytefactory.annotation.platform.exception.OrganizationNotFoundException;
import lombok.extern.slf4j.Slf4j;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.StringValue;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import jakarta.servlet.http.HttpServletRequest;

/**
 * 机构行级数据处理器 - 实现多机构数据隔离
 * 
 * @author ByteFactory
 * @version 1.0.0
 */
@Slf4j
@Component
public class OrganizationLineHandler implements TenantLineHandler {

    private final OrganizationConfig organizationConfig;
    private final JwtUtil jwtUtil;

    public OrganizationLineHandler(OrganizationConfig organizationConfig, JwtUtil jwtUtil) {
        this.organizationConfig = organizationConfig;
        this.jwtUtil = jwtUtil;
    }

    /**
     * 获取机构ID值
     */
    @Override
    public Expression getTenantId() {
        // 检查当前请求路径是否被排除
        if (isCurrentPathExcluded()) {
            log.debug("当前请求路径被排除，不添加机构过滤条件");
            return null;
        }
        
        // 检查当前用户是否为超级管理员（roleCode为0）
        String roleCode = getRoleCodeFromRequest();
        
        if ("0".equals(roleCode)) {
            // 超级管理员不添加机构条件，可查看所有数据
            log.debug("超级管理员访问（roleCode=0），不添加机构过滤条件");
            return null;
        }
        
        // 普通用户从上下文获取机构ID
        String organizationId = OrganizationContext.getOrganizationId();
        
        if (organizationId == null || organizationId.isEmpty()) {
            log.error("未能获取到机构ID，拒绝执行SQL");
            throw new OrganizationNotFoundException("机构ID未找到，无法执行数据操作");
        }
        
        log.debug("添加机构过滤条件: {}", organizationId);
        return new StringValue(organizationId);
    }

    /**
     * 检查当前请求路径是否被排除
     */
    private boolean isCurrentPathExcluded() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String requestPath = request.getRequestURI();
                boolean excluded = organizationConfig.isPathExcluded(requestPath);
                if (excluded) {
                    log.debug("请求路径 {} 被排除在机构过滤之外", requestPath);
                }
                return excluded;
            }
        } catch (Exception e) {
            log.warn("检查请求路径是否被排除时发生错误: {}", e.getMessage());
        }
        return false;
    }

    /**
     * 从请求中获取角色代码
     */
    private String getRoleCodeFromRequest() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String authHeader = request.getHeader("Authorization");
                if (authHeader != null && authHeader.startsWith("Bearer ")) {
                    String token = authHeader.substring(7);
                    return jwtUtil.getRoleCodeFromToken(token);
                }
            }
        } catch (Exception e) {
            log.warn("从请求中获取角色代码失败: {}", e.getMessage());
        }
        return null;
    }

    /**
     * 获取机构字段名
     */
    @Override
    public String getTenantIdColumn() {
        return organizationConfig.getColumn();
    }

    /**
     * 根据表名判断是否忽略机构过滤
     */
    @Override
    public boolean ignoreTable(String tableName) {
        boolean ignored = organizationConfig.isTableDisabled(tableName);
        if (ignored) {
            log.debug("表 {} 已配置忽略机构过滤", tableName);
        }
        return ignored;
    }
}
