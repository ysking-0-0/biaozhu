-- ========================================
-- 标注平台初始化数据
-- ========================================

-- 初始化机构数据
INSERT INTO `organization` (`id`, `org_name`, `admin_assign_status`, `admin_name`, `description`, `status`, `created_time`, `updated_time`, `is_deleted`, `create_at`, `update_at`) 
VALUES ('ORG_DEFAULT', '默认机构', 1, '系统管理员', '系统默认机构', 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000);

-- 初始化默认团队
INSERT INTO `team` (`id`, `team_name`, `org_id`, `status`, `description`, `is_default`, `created_time`, `updated_time`, `is_deleted`, `create_at`, `update_at`) 
VALUES ('TEAM_DEFAULT', '默认团队', 'ORG_DEFAULT', 0, '系统默认团队', 1, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000);

-- 初始化超级管理员用户（密码：admin123）
INSERT INTO `sys_user` (`id`, `real_name`, `username`, `password`, `email`, `phone`, `description`, `is_locked`, `status`, `org_id`, `team_id`, `created_by`, `created_time`, `updated_time`, `is_deleted`, `create_at`, `update_at`) 
VALUES ('USER_SUPER_ADMIN', '超级管理员', 'admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'admin@bytefactory.com', '13800138000', '系统超级管理员', 0, 0, 'ORG_DEFAULT', 'TEAM_DEFAULT', 'SYSTEM', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000);

-- 初始化角色：超级管理员
INSERT INTO `role` (`id`, `role_name`, `org_id`, `description`, `status`, `created_by`, `created_time`, `updated_time`, `is_deleted`, `create_at`, `update_at`) 
VALUES ('ROLE_SUPER_ADMIN', '超级管理员', 'ORG_DEFAULT', '拥有系统所有权限', 2, 'SYSTEM', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000);

-- 初始化角色：机构管理员
INSERT INTO `role` (`id`, `role_name`, `org_id`, `description`, `status`, `created_by`, `created_time`, `updated_time`, `is_deleted`, `create_at`, `update_at`) 
VALUES ('ROLE_ORG_ADMIN', '机构管理员', 'ORG_DEFAULT', '机构管理员角色', 0, 'SYSTEM', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000);

-- 初始化角色：普通用户
INSERT INTO `role` (`id`, `role_name`, `org_id`, `description`, `status`, `created_by`, `created_time`, `updated_time`, `is_deleted`, `create_at`, `update_at`) 
VALUES ('ROLE_USER', '普通用户', 'ORG_DEFAULT', '普通用户角色', 0, 'SYSTEM', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000);

-- 绑定超级管理员角色
INSERT INTO `user_role_rel` (`id`, `user_id`, `role_id`, `is_default`, `is_deleted`, `create_at`, `update_at`) 
VALUES ('URR_001', 'USER_SUPER_ADMIN', 'ROLE_SUPER_ADMIN', 1, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000);

-- 初始化权限：系统管理
INSERT INTO `permission` (`id`, `parent_id`, `permission_name`, `permission_code`, `route`, `sort_order`, `permission_type`, `created_time`, `updated_time`, `is_deleted`, `create_at`, `update_at`) 
VALUES 
('PERM_SYSTEM', NULL, '系统管理', 'system', '/system', 1, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000),
('PERM_USER', 'PERM_SYSTEM', '用户管理', 'system:user', '/system/user', 1, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000),
('PERM_ROLE', 'PERM_SYSTEM', '角色管理', 'system:role', '/system/role', 2, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000),
('PERM_ORG', 'PERM_SYSTEM', '机构管理', 'system:org', '/system/org', 3, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000),
('PERM_TEAM', 'PERM_SYSTEM', '团队管理', 'system:team', '/system/team', 4, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000);

-- 初始化权限：数据集管理
INSERT INTO `permission` (`id`, `parent_id`, `permission_name`, `permission_code`, `route`, `sort_order`, `permission_type`, `created_time`, `updated_time`, `is_deleted`, `create_at`, `update_at`) 
VALUES 
('PERM_DATASET', NULL, '数据集管理', 'dataset', '/dataset', 2, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000),
('PERM_DATASET_LIST', 'PERM_DATASET', '数据集列表', 'dataset:list', '/dataset/list', 1, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000),
('PERM_DATASET_CREATE', 'PERM_DATASET', '创建数据集', 'dataset:create', '', 2, 1, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000);

-- 初始化权限：任务管理
INSERT INTO `permission` (`id`, `parent_id`, `permission_name`, `permission_code`, `route`, `sort_order`, `permission_type`, `created_time`, `updated_time`, `is_deleted`, `create_at`, `update_at`) 
VALUES 
('PERM_TASK', NULL, '任务管理', 'task', '/task', 3, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000),
('PERM_TASK_LIST', 'PERM_TASK', '任务列表', 'task:list', '/task/list', 1, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000),
('PERM_TASK_CREATE', 'PERM_TASK', '创建任务', 'task:create', '', 2, 1, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000);

-- 绑定超级管理员权限
INSERT INTO `role_permission_rel` (`id`, `role_id`, `permission_id`, `created_time`, `updated_time`, `is_deleted`, `create_at`, `update_at`) 
VALUES 
('RPR_001', 'ROLE_SUPER_ADMIN', 'PERM_SYSTEM', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000),
('RPR_002', 'ROLE_SUPER_ADMIN', 'PERM_USER', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000),
('RPR_003', 'ROLE_SUPER_ADMIN', 'PERM_ROLE', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000),
('RPR_004', 'ROLE_SUPER_ADMIN', 'PERM_ORG', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000),
('RPR_005', 'ROLE_SUPER_ADMIN', 'PERM_TEAM', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000),
('RPR_006', 'ROLE_SUPER_ADMIN', 'PERM_DATASET', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000),
('RPR_007', 'ROLE_SUPER_ADMIN', 'PERM_DATASET_LIST', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000),
('RPR_008', 'ROLE_SUPER_ADMIN', 'PERM_DATASET_CREATE', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000),
('RPR_009', 'ROLE_SUPER_ADMIN', 'PERM_TASK', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000),
('RPR_010', 'ROLE_SUPER_ADMIN', 'PERM_TASK_LIST', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000),
('RPR_011', 'ROLE_SUPER_ADMIN', 'PERM_TASK_CREATE', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000);

-- 初始化系统配置
INSERT INTO `system_config` (`id`, `config_key`, `config_value`, `config_category`, `is_image`, `description`, `theme_color`, `language`, `created_time`, `updated_time`, `is_deleted`, `create_at`, `update_at`) 
VALUES 
('SYS_CONFIG_001', 'system.name', '标注平台', 4, 0, '系统名称', NULL, '0', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000),
('SYS_CONFIG_002', 'system.copyright', 'Copyright © 2024 ByteFactory', 4, 0, '版权信息', NULL, '0', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000),
('SYS_CONFIG_003', 'system.theme', '#1890ff', 2, 0, '主题颜色', '#1890ff', '0', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000),
('SYS_CONFIG_004', 'system.language', 'zh_CN', 3, 0, '系统语言', NULL, '0', UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000, 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000);

-- 初始化工具图像类型
INSERT INTO `tool_image_type` (`id`, `image_type_name`, `is_deleted`, `create_at`, `update_at`) 
VALUES 
('IMG_TYPE_001', '图片', 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000),
('IMG_TYPE_002', '视频', 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000),
('IMG_TYPE_003', '文本', 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000),
('IMG_TYPE_004', '音频', 0, UNIX_TIMESTAMP() * 1000, UNIX_TIMESTAMP() * 1000);