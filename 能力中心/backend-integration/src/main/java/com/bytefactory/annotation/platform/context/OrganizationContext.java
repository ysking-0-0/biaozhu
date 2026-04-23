package com.bytefactory.annotation.platform.context;

/**
 * 机构上下文 - 基于ThreadLocal存储当前请求的机构ID
 * 
 * @author ByteFactory
 * @version 1.0.0
 */
public class OrganizationContext {

    private static final ThreadLocal<String> ORGANIZATION_ID_HOLDER = new ThreadLocal<>();

    /**
     * 设置当前机构ID
     */
    public static void setOrganizationId(String organizationId) {
        ORGANIZATION_ID_HOLDER.set(organizationId);
    }

    /**
     * 获取当前机构ID
     */
    public static String getOrganizationId() {
        return ORGANIZATION_ID_HOLDER.get();
    }

    /**
     * 清空当前机构ID
     */
    public static void clear() {
        ORGANIZATION_ID_HOLDER.remove();
    }
}