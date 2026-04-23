package com.bytefactory.annotation.platform.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 机构配置类
 * 
 * @author ByteFactory
 * @version 1.0.0
 */
@Data
@Component
@ConfigurationProperties(prefix = "organization")
public class OrganizationConfig {

    /**
     * 是否启用机构机制
     */
    private boolean enable = true;

    /**
     * 机构字段名
     */
    private String column = "org_id";

    /**
     * 禁用机构机制的表列表
     */
    private List<String> disableTable = new ArrayList<>();

    /**
     * 排除的请求路径
     */
    private List<String> excludePaths = new ArrayList<>();

    /**
     * 判断表是否禁用机构机制
     * 支持表名带反引号、大小写不敏感匹配
     */
    public boolean isTableDisabled(String tableName) {
        if (tableName == null || tableName.isEmpty()) {
            return false;
        }
        // 去除反引号并转为小写进行匹配
        String normalizedTableName = tableName.replace("`", "").toLowerCase();
        return disableTable.stream()
                .map(t -> t.replace("`", "").toLowerCase())
                .anyMatch(t -> t.equals(normalizedTableName));
    }

    /**
     * 判断路径是否需要排除
     */
    public boolean isPathExcluded(String path) {
        return excludePaths.stream().anyMatch(pattern -> 
            path.matches(pattern.replace("**", ".*").replace("*", "[^/]*"))
        );
    }
}
