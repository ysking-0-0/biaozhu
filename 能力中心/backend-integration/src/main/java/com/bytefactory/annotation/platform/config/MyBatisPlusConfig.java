package com.bytefactory.annotation.platform.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import com.bytefactory.annotation.platform.backend_layout.util.JwtUtil;
import com.bytefactory.annotation.platform.handler.OrganizationLineHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis Plus配置类
 * 
 * @author ByteFactory
 * @version 1.0.0
 */
@Configuration
public class MyBatisPlusConfig {

    @Autowired
    private OrganizationConfig organizationConfig;

    @Autowired
    private JwtUtil jwtUtil;

    /**
     * 配置MyBatis Plus拦截器
     * 添加分页插件
     * 
     * @return MybatisPlusInterceptor
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        
        // 添加机构数据权限拦截器（必须在分页插件之前）
        if (organizationConfig.isEnable()) {
            TenantLineInnerInterceptor tenantInterceptor = new TenantLineInnerInterceptor();
            tenantInterceptor.setTenantLineHandler(new OrganizationLineHandler(organizationConfig, jwtUtil));
            interceptor.addInnerInterceptor(tenantInterceptor);
        }

        // 添加分页插件
        PaginationInnerInterceptor paginationInterceptor = new PaginationInnerInterceptor(DbType.MYSQL);
        // 设置请求的页面大于最大页后操作，true调回到首页，false继续请求，默认false
        paginationInterceptor.setOverflow(false);
        // 设置单页分页条数限制，默认无限制
        paginationInterceptor.setMaxLimit(500L);
        
        interceptor.addInnerInterceptor(paginationInterceptor);
        
        return interceptor;
    }
}
