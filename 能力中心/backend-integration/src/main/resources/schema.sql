
-- =============================================
-- 标注平台数据库建表脚本
-- 数据库：annotation_platform
-- 字符集：utf8mb4
-- =============================================

-- 文件类型表
CREATE TABLE IF NOT EXISTS `file_type` (
    `id`          VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `type_name`   INT          NOT NULL COMMENT '文件类型名称(0=图片,1=语音,2=文本,3=视频,4=点云,5=医疗,6=遥感,7=影像)',
    `type_desc`   VARCHAR(255) NULL     COMMENT '类型描述',
    `has_sample`  INT          NOT NULL DEFAULT 0 COMMENT '是否有数据样例(0=否,1=是)',
    `org_id`      VARCHAR(64)  NULL     COMMENT '机构ID',
    `is_deleted`  INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`   BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`   BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '文件类型表';

-- 数据集表
CREATE TABLE IF NOT EXISTS `dataset` (
    `id`                VARCHAR(64)    NOT NULL COMMENT '主键ID',
    `dataset_no`        VARCHAR(64)    NULL     COMMENT '数据集编号',
    `dataset_name`      VARCHAR(255)   NOT NULL COMMENT '数据集名称',
    `dataset_type_name` VARCHAR(255)   NULL     COMMENT '数据集类型名称',
    `file_type_id`      VARCHAR(64)    NULL     COMMENT '文件类型ID',
    `cover_file_id`     VARCHAR(64)    NULL     COMMENT '封面文件ID',
    `description`       TEXT           NULL     COMMENT '描述',
    `dataset_file_type` INT            NOT NULL DEFAULT 0 COMMENT '数据集文件类型(0=原文件,1=结果文件,2=预处理)',
    `file_size`         DECIMAL(20, 4) NULL     COMMENT '文件大小',
    `org_id`            VARCHAR(64)    NULL     COMMENT '机构ID',
    `created_by`        VARCHAR(64)    NULL     COMMENT '创建人',
    `created_time`      BIGINT         NULL     COMMENT '创建时间',
    `updated_time`      BIGINT         NULL     COMMENT '更新时间',
    `is_deleted`        INT            NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`         BIGINT         NULL     COMMENT '创建时间戳',
    `update_at`         BIGINT         NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_file_type_id` (`file_type_id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '数据集表';

-- 数据样例表
CREATE TABLE IF NOT EXISTS `data_sample` (
    `id`             VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `sample_name`    VARCHAR(255) NULL     COMMENT '样例名称',
    `sample_file_id` VARCHAR(64)  NULL     COMMENT '样例文件ID',
    `org_id`         VARCHAR(64)  NULL     COMMENT '机构ID',
    `created_time`   BIGINT       NULL     COMMENT '创建时间',
    `updated_time`   BIGINT       NULL     COMMENT '更新时间',
    `is_deleted`     INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`      BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`      BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '数据样例表';

-- 标签表
CREATE TABLE IF NOT EXISTS `tag` (
    `id`           VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `object_id`    VARCHAR(64)  NULL     COMMENT '关联对象ID',
    `tag_name`     VARCHAR(255) NOT NULL COMMENT '标签名称',
    `tag_type`     INT          NOT NULL DEFAULT 0 COMMENT '标签类型(0=数据集标签,1=单元标签,2=用户标签,3=能力标签)',
    `org_id`       VARCHAR(64)  NULL     COMMENT '机构ID',
    `created_time` BIGINT       NULL     COMMENT '创建时间',
    `updated_time` BIGINT       NULL     COMMENT '更新时间',
    `is_deleted`   INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`    BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`    BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_object_id` (`object_id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '标签表';

-- 数据集批次表
CREATE TABLE IF NOT EXISTS `dataset_batch` (
    `id`              VARCHAR(64)    NOT NULL COMMENT '主键ID',
    `dataset_id`      VARCHAR(64)    NOT NULL COMMENT '数据集ID',
    `batch_name`      VARCHAR(255)   NULL     COMMENT '批次名称',
    `batch_no`        VARCHAR(64)    NULL     COMMENT '批次编号',
    `batch_file_size` DECIMAL(20, 4) NULL     COMMENT '批次文件大小',
    `org_id`          VARCHAR(64)    NULL     COMMENT '机构ID',
    `created_by`      VARCHAR(64)    NULL     COMMENT '创建人',
    `created_time`    BIGINT         NULL     COMMENT '创建时间',
    `updated_time`    BIGINT         NULL     COMMENT '更新时间',
    `is_deleted`      INT            NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`       BIGINT         NULL     COMMENT '创建时间戳',
    `update_at`       BIGINT         NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_dataset_id` (`dataset_id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '数据集批次表';

-- 数据集单元表
CREATE TABLE IF NOT EXISTS `dataset_unit` (
    `id`                  VARCHAR(64)    NOT NULL COMMENT '主键ID',
    `unit_no`             VARCHAR(64)    NULL     COMMENT '单元编号',
    `file_id`             VARCHAR(64)    NULL     COMMENT '文件ID',
    `file_size`           DECIMAL(20, 4) NULL     COMMENT '文件大小',
    `dataset_id`          VARCHAR(64)    NOT NULL COMMENT '数据集ID',
    `batch_id`            VARCHAR(64)    NULL     COMMENT '批次ID',
    `fill_effect_file_id` VARCHAR(64)    NULL     COMMENT '填充效果图文件ID',
    `border_effect_file_id` VARCHAR(64)  NULL     COMMENT '边框效果图文件ID',
    `mask_file_id`        VARCHAR(64)    NULL     COMMENT '黑白mask图文件ID',
    `coordinate_json`     TEXT           NULL     COMMENT '坐标JSON',
    `org_id`              VARCHAR(64)    NULL     COMMENT '机构ID',
    `created_time`        BIGINT         NULL     COMMENT '创建时间',
    `updated_time`        BIGINT         NULL     COMMENT '更新时间',
    `is_deleted`          INT            NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`           BIGINT         NULL     COMMENT '创建时间戳',
    `update_at`           BIGINT         NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_dataset_id` (`dataset_id`),
    KEY `idx_batch_id` (`batch_id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '数据集单元表';

-- 文本分块表
CREATE TABLE IF NOT EXISTS `text_chunk` (
    `id`              VARCHAR(64) NOT NULL COMMENT '主键ID',
    `dataset_unit_id` VARCHAR(64) NOT NULL COMMENT '数据集单元ID',
    `chunk_size`      INT         NULL     COMMENT '分块大小',
    `chunk_overlap`   INT         NULL     COMMENT '分块重叠',
    `separator`       VARCHAR(64) NULL     COMMENT '分隔符',
    `chunk_content`   TEXT        NULL     COMMENT '分块内容',
    `org_id`          VARCHAR(64) NULL     COMMENT '机构ID',
    `created_time`    BIGINT      NULL     COMMENT '创建时间',
    `updated_time`    BIGINT      NULL     COMMENT '更新时间',
    `is_deleted`      INT         NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`       BIGINT      NULL     COMMENT '创建时间戳',
    `update_at`       BIGINT      NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_dataset_unit_id` (`dataset_unit_id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '文本分块表';

-- 数据集任务表
CREATE TABLE IF NOT EXISTS `dataset_task` (
    `id`                   VARCHAR(64) NOT NULL COMMENT '主键ID',
    `operation_type`       INT         NOT NULL DEFAULT 0 COMMENT '操作类型(0=数据集上传,1=数据集下载,2=任务导出到新的数据集)',
    `input`                TEXT        NULL     COMMENT '输入',
    `output`               TEXT        NULL     COMMENT '输出',
    `download_url`         VARCHAR(512) NULL    COMMENT '下载地址',
    `log`                  TEXT        NULL     COMMENT '日志',
    `dataset_id`           VARCHAR(64) NULL     COMMENT '数据集ID',
    `batch_id`             VARCHAR(64) NULL     COMMENT '批次ID',
    `export_fill_effect`   INT         NOT NULL DEFAULT 0 COMMENT '是否导出填充效果图(0=否,1=是)',
    `export_border_effect` INT         NOT NULL DEFAULT 0 COMMENT '是否导出边框效果图(0=否,1=是)',
    `export_mask`          INT         NOT NULL DEFAULT 0 COMMENT '是否导出黑白mask图(0=否,1=是)',
    `operator_id`          VARCHAR(64) NULL     COMMENT '操作人ID',
    `org_id`               VARCHAR(64) NULL     COMMENT '机构ID',
    `created_by`           VARCHAR(64) NULL     COMMENT '创建人',
    `created_time`         BIGINT      NULL     COMMENT '创建时间',
    `is_deleted`           INT         NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`            BIGINT      NULL     COMMENT '创建时间戳',
    `update_at`            BIGINT      NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_dataset_id` (`dataset_id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '数据集任务表';

-- 流程表
CREATE TABLE IF NOT EXISTS `workflow` (
    `id`              VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `workflow_name`   VARCHAR(255) NOT NULL COMMENT '流程名称',
    `org_id`          VARCHAR(64)  NULL     COMMENT '机构ID',
    `assignment_mode` INT          NOT NULL DEFAULT 0 COMMENT '领取方式(0=按条,1=按包)',
    `created_by`      VARCHAR(64)  NULL     COMMENT '创建人',
    `created_time`    BIGINT       NULL     COMMENT '创建时间',
    `updated_time`    BIGINT       NULL     COMMENT '更新时间',
    `is_deleted`      INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`       BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`       BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '流程表';

-- 工序步骤表
CREATE TABLE IF NOT EXISTS `workflow_step` (
    `id`                 VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `workflow_id`        VARCHAR(64)  NOT NULL COMMENT '流程ID',
    `step_name`          VARCHAR(255) NOT NULL COMMENT '步骤名称',
    `step_order`         INT          NOT NULL DEFAULT 0 COMMENT '步骤顺序',
    `step_type`          INT          NOT NULL DEFAULT 0 COMMENT '工序类型(0=标注,1=质检,2=验收)',
    `add_to_answer_lib`  INT          NOT NULL DEFAULT 0 COMMENT '是否加入答案库(0=否,1=是)',
    `show_other_account` INT          NOT NULL DEFAULT 0 COMMENT '是否显示他人账号(0=否,1=是)',
    `reject_step_id`     VARCHAR(64)  NULL     COMMENT '驳回步骤ID',
    `org_id`             VARCHAR(64)  NULL     COMMENT '机构ID',
    `created_by`         VARCHAR(64)  NULL     COMMENT '创建人',
    `created_time`       BIGINT       NULL     COMMENT '创建时间',
    `updated_time`       BIGINT       NULL     COMMENT '更新时间',
    `is_deleted`         INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`          BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`          BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_workflow_id` (`workflow_id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '工序步骤表';

-- 项目表
CREATE TABLE IF NOT EXISTS `project` (
    `id`           VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `project_name` VARCHAR(255) NOT NULL COMMENT '项目名称',
    `org_id`       VARCHAR(64)  NULL     COMMENT '机构ID',
    `description`  TEXT         NULL     COMMENT '描述',
    `created_by`   VARCHAR(64)  NULL     COMMENT '创建人',
    `created_time` BIGINT       NULL     COMMENT '创建时间',
    `updated_time` BIGINT       NULL     COMMENT '更新时间',
    `is_deleted`   INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`    BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`    BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '项目表';

-- 工具图像类型表
CREATE TABLE IF NOT EXISTS `tool_image_type` (
    `id`               VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `image_type_name`  VARCHAR(255) NOT NULL COMMENT '图像类型名称',
    `image_type_class` INT          NOT NULL DEFAULT 0 COMMENT '图像大类(0=闭合多边形,1=点线图形,2=圆形图形,3=3D图形)',
    `is_deleted`       INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`        BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`        BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '工具图像类型表';

-- 工具表
CREATE TABLE IF NOT EXISTS `tool` (
    `id`                     VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `tool_name`              VARCHAR(255) NOT NULL COMMENT '工具名称',
    `template_type`          INT          NOT NULL DEFAULT 0 COMMENT '模板类型(0=通用模板,1=问答对模板)',
    `pre_annotation_display` INT          NOT NULL DEFAULT 0 COMMENT '预标注显示(0=显示实线,1=显示虚线)',
    `has_tag_config`         INT          NOT NULL DEFAULT 0 COMMENT '是否配置标签(0=否,1=是)',
    `org_id`                 VARCHAR(64)  NULL     COMMENT '机构ID',
    `created_by`             VARCHAR(64)  NULL     COMMENT '创建人',
    `created_time`           BIGINT       NULL     COMMENT '创建时间',
    `updated_time`           BIGINT       NULL     COMMENT '更新时间',
    `is_deleted`             INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`              BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`              BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '工具表';

-- 工具图像关联表
CREATE TABLE IF NOT EXISTS `tool_image_rel` (
    `id`            VARCHAR(64) NOT NULL COMMENT '主键ID',
    `tool_id`       VARCHAR(64) NOT NULL COMMENT '工具ID',
    `image_type_id` VARCHAR(64) NOT NULL COMMENT '图像类型ID',
    `is_deleted`    INT         NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`     BIGINT      NULL     COMMENT '创建时间戳',
    `update_at`     BIGINT      NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_tool_id` (`tool_id`),
    KEY `idx_image_type_id` (`image_type_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '工具图像关联表';

-- 标签配置表
CREATE TABLE IF NOT EXISTS `tag_config` (
    `id`               VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `tool_image_rel_id` VARCHAR(64) NOT NULL COMMENT '工具图像关联ID',
    `tag_order`        INT          NOT NULL DEFAULT 0 COMMENT '标签顺序',
    `parent_tag_id`    VARCHAR(64)  NULL     COMMENT '父标签ID',
    `en_name`          VARCHAR(255) NULL     COMMENT '英文名称',
    `zh_name`          VARCHAR(255) NULL     COMMENT '中文名称',
    `other_names`      TEXT         NULL     COMMENT '其他名称',
    `color`            VARCHAR(64)  NULL     COMMENT '颜色',
    `size_limit`       INT          NOT NULL DEFAULT 0 COMMENT '尺寸限制(0=无限制,1=最小宽高,2=最小面积)',
    `setting_type`     INT          NOT NULL DEFAULT 0 COMMENT '设置类型(0=固定值,1=动态值)',
    `condition`        INT          NOT NULL DEFAULT 0 COMMENT '满足条件(0=必须同时满足,1=满足其一)',
    `min_width`        INT          NULL     COMMENT '最小宽度',
    `min_height`       INT          NULL     COMMENT '最小高度',
    `min_area`         INT          NULL     COMMENT '最小面积',
    `aspect_ratio`     VARCHAR(64)  NULL     COMMENT '宽高比',
    `allow_overlap`    INT          NOT NULL DEFAULT 0 COMMENT '允许重叠标注(0=不允许,1=允许)',
    `is_deleted`       INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`        BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`        BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_tool_image_rel_id` (`tool_image_rel_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '标签配置表';

-- 标签属性表
CREATE TABLE IF NOT EXISTS `tag_attribute` (
    `id`               VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `tag_id`           VARCHAR(64)  NOT NULL COMMENT '标签ID',
    `tool_image_rel_id` VARCHAR(64) NOT NULL COMMENT '工具图像关联ID',
    `attr_type`        INT          NOT NULL DEFAULT 0 COMMENT '属性类型(0=平铺单选,1=下拉单选,...)',
    `parent_attr_id`   VARCHAR(64)  NULL     COMMENT '父属性ID',
    `attr_order`       INT          NOT NULL DEFAULT 0 COMMENT '属性顺序',
    `level`            INT          NOT NULL DEFAULT 0 COMMENT '层级',
    `is_required`      INT          NOT NULL DEFAULT 0 COMMENT '是否必填(0=否,1=是)',
    `is_default`       INT          NOT NULL DEFAULT 0 COMMENT '是否默认项(0=否,1=是)',
    `en_name`          VARCHAR(255) NULL     COMMENT '英文名称',
    `zh_name`          VARCHAR(255) NULL     COMMENT '中文名称',
    `other_names`      TEXT         NULL     COMMENT '其他名称',
    `default_rows`     INT          NULL     COMMENT '默认行数',
    `is_deleted`       INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`        BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`        BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_tag_id` (`tag_id`),
    KEY `idx_tool_image_rel_id` (`tool_image_rel_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '标签属性表';

-- 整体属性配置表
CREATE TABLE IF NOT EXISTS `global_attribute_config` (
    `id`             VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `tool_id`        VARCHAR(64)  NOT NULL COMMENT '工具ID',
    `attr_type`      INT          NOT NULL DEFAULT 0 COMMENT '属性类型',
    `parent_attr_id` VARCHAR(64)  NULL     COMMENT '父属性ID',
    `attr_order`     INT          NOT NULL DEFAULT 0 COMMENT '属性顺序',
    `level`          INT          NOT NULL DEFAULT 0 COMMENT '层级',
    `is_required`    INT          NOT NULL DEFAULT 0 COMMENT '是否必填(0=否,1=是)',
    `is_default`     INT          NOT NULL DEFAULT 0 COMMENT '是否默认项(0=否,1=是)',
    `en_name`        VARCHAR(255) NULL     COMMENT '英文名称',
    `zh_name`        VARCHAR(255) NULL     COMMENT '中文名称',
    `other_names`    TEXT         NULL     COMMENT '其他名称',
    `default_rows`   INT          NULL     COMMENT '默认行数',
    `is_deleted`     INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`      BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`      BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_tool_id` (`tool_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '整体属性配置表';

-- 错误项配置表
CREATE TABLE IF NOT EXISTS `error_item_config` (
    `id`               VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `tool_id`          VARCHAR(64)  NOT NULL COMMENT '工具ID',
    `tool_image_rel_id` VARCHAR(64) NULL     COMMENT '工具图像关联ID',
    `item_order`       INT          NOT NULL DEFAULT 0 COMMENT '错误项顺序',
    `level`            INT          NOT NULL DEFAULT 0 COMMENT '层级',
    `en_name`          VARCHAR(255) NULL     COMMENT '英文名称',
    `zh_name`          VARCHAR(255) NULL     COMMENT '中文名称',
    `other_names`      TEXT         NULL     COMMENT '其他名称',
    `is_deleted`       INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`        BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`        BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_tool_id` (`tool_id`),
    KEY `idx_tool_image_rel_id` (`tool_image_rel_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '错误项配置表';

-- 问答属性选项表
CREATE TABLE IF NOT EXISTS `qa_attribute_option` (
    `id`                    VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `tool_id`               VARCHAR(64)  NOT NULL COMMENT '工具ID',
    `parent_attr_id`        VARCHAR(64)  NULL     COMMENT '父属性ID',
    `attr_type`             INT          NOT NULL DEFAULT 0 COMMENT '属性类型',
    `attr_name`             VARCHAR(255) NULL     COMMENT '属性名称',
    `is_default`            INT          NOT NULL DEFAULT 0 COMMENT '是否默认项(0=否,1=是)',
    `en_display`            VARCHAR(255) NULL     COMMENT '英文显示',
    `zh_display`            VARCHAR(255) NULL     COMMENT '中文显示',
    `international_display` VARCHAR(255) NULL     COMMENT '国际化显示',
    `sort_order`            INT          NOT NULL DEFAULT 0 COMMENT '排序',
    `is_deleted`            INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`             BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`             BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_tool_id` (`tool_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '问答属性选项表';

-- 预设问答配置表
CREATE TABLE IF NOT EXISTS `preset_qa_config` (
    `id`          VARCHAR(64) NOT NULL COMMENT '主键ID',
    `tool_id`     VARCHAR(64) NOT NULL COMMENT '工具ID',
    `allow_new_qa` INT        NOT NULL DEFAULT 0 COMMENT '是否允许新增问答',
    `question`    TEXT        NULL     COMMENT '问题',
    `answer`      TEXT        NULL     COMMENT '答案',
    `sort_order`  INT         NOT NULL DEFAULT 0 COMMENT '排序',
    `is_deleted`  INT         NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`   BIGINT      NULL     COMMENT '创建时间戳',
    `update_at`   BIGINT      NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_tool_id` (`tool_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '预设问答配置表';

-- 高级配置表
CREATE TABLE IF NOT EXISTS `advanced_config` (
    `id`                       VARCHAR(64) NOT NULL COMMENT '主键ID',
    `tool_id`                  VARCHAR(64) NOT NULL COMMENT '工具ID',
    `qa_generation_status`     INT         NOT NULL DEFAULT 0 COMMENT '问答生成状态',
    `model_id`                 VARCHAR(64) NULL     COMMENT '模型ID',
    `qa_count`                 INT         NULL     COMMENT '问答数量',
    `answer_count`             INT         NULL     COMMENT '答案数量',
    `question_generation_config` TEXT      NULL     COMMENT '问题生成配置',
    `max_question_length`      INT         NULL     COMMENT '最大问题长度',
    `global_prompt`            TEXT        NULL     COMMENT '全局提示词',
    `answer_prompt`            TEXT        NULL     COMMENT '答案提示词',
    `is_deleted`               INT         NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`                BIGINT      NULL     COMMENT '创建时间戳',
    `update_at`                BIGINT      NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_tool_id` (`tool_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '高级配置表';

-- 答案库表
CREATE TABLE IF NOT EXISTS `answer_library` (
    `id`                   VARCHAR(64) NOT NULL COMMENT '主键ID',
    `tool_id`              VARCHAR(64) NOT NULL COMMENT '工具ID',
    `data_set_unit_id`     VARCHAR(64) NULL     COMMENT '数据集单元ID',
    `annotation_result_id` VARCHAR(64) NULL     COMMENT '标注结果ID',
    `org_id`               VARCHAR(64) NULL     COMMENT '机构ID',
    `created_by`           VARCHAR(64) NULL     COMMENT '创建人',
    `created_time`         BIGINT      NULL     COMMENT '创建时间',
    `updated_time`         BIGINT      NULL     COMMENT '更新时间',
    `is_deleted`           INT         NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`            BIGINT      NULL     COMMENT '创建时间戳',
    `update_at`            BIGINT      NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_tool_id` (`tool_id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '答案库表';

-- 题目表
CREATE TABLE IF NOT EXISTS `question` (
    `id`                VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `answer_library_id` VARCHAR(64)  NOT NULL COMMENT '答案库ID',
    `question_name`     VARCHAR(512) NULL     COMMENT '题目名称',
    `task_id`           VARCHAR(64)  NULL     COMMENT '任务ID',
    `org_id`            VARCHAR(64)  NULL     COMMENT '机构ID',
    `created_by`        VARCHAR(64)  NULL     COMMENT '创建人',
    `created_time`      BIGINT       NULL     COMMENT '创建时间',
    `updated_time`      BIGINT       NULL     COMMENT '更新时间',
    `is_deleted`        INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`         BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`         BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_answer_library_id` (`answer_library_id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '题目表';

-- 标注任务表
CREATE TABLE IF NOT EXISTS `annotation_task` (
    `id`            VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `tool_id`       VARCHAR(64)  NOT NULL COMMENT '工具ID',
    `project_id`    VARCHAR(64)  NULL     COMMENT '项目ID',
    `workflow_id`   VARCHAR(64)  NOT NULL COMMENT '流程ID',
    `task_name`     VARCHAR(255) NOT NULL COMMENT '任务名称',
    `task_status`   INT          NOT NULL DEFAULT 0 COMMENT '任务状态(0=发布中,1=发布失败,2=未开始,3=进行中,4=暂停中,5=已完成)',
    `export_status` INT          NOT NULL DEFAULT 0 COMMENT '导出状态(0=未导出,1=已导出)',
    `icon_file_id`  VARCHAR(64)  NULL     COMMENT '图标文件ID',
    `description`   TEXT         NULL     COMMENT '描述',
    `org_id`        VARCHAR(64)  NULL     COMMENT '机构ID',
    `dataset_id`    VARCHAR(64)  NULL     COMMENT '数据集ID',
    `has_probe`     INT          NOT NULL DEFAULT 0 COMMENT '是否开启探针(0=否,1=是)',
    `package_size`  INT          NULL     COMMENT '包大小',
    `probe_count`   INT          NULL     COMMENT '探针数量',
    `probe_ratio`   INT          NULL     COMMENT '探针比例',
    `created_by`    VARCHAR(64)  NULL     COMMENT '创建人',
    `created_time`  BIGINT       NULL     COMMENT '创建时间',
    `updated_time`  BIGINT       NULL     COMMENT '更新时间',
    `is_deleted`    INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`     BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`     BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_tool_id` (`tool_id`),
    KEY `idx_workflow_id` (`workflow_id`),
    KEY `idx_project_id` (`project_id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '标注任务表';

-- 任务工序关联表
CREATE TABLE IF NOT EXISTS `task_step_rel` (
    `id`                 VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `step_id`            VARCHAR(64)  NOT NULL COMMENT '工序步骤ID',
    `annotation_task_id` VARCHAR(64)  NOT NULL COMMENT '标注任务ID',
    `step_name`          VARCHAR(255) NULL     COMMENT '工序名称',
    `assignment_mode`    INT          NOT NULL DEFAULT 0 COMMENT '领取方式(0=按条,1=按包)',
    `package_size`       INT          NULL     COMMENT '包大小',
    `step_progress`      INT          NOT NULL DEFAULT 0 COMMENT '工序进度',
    `pending_count`      INT          NOT NULL DEFAULT 0 COMMENT '待处理数量',
    `rework_count`       INT          NOT NULL DEFAULT 0 COMMENT '返修数量',
    `in_progress_count`  INT          NOT NULL DEFAULT 0 COMMENT '进行中数量',
    `completed_count`    INT          NOT NULL DEFAULT 0 COMMENT '已完成数量',
    `step_status`        INT          NOT NULL DEFAULT 0 COMMENT '工序状态(0=未开始,1=进行中,2=已完成)',
    `org_id`             VARCHAR(64)  NULL     COMMENT '机构ID',
    `created_by`         VARCHAR(64)  NULL     COMMENT '创建人',
    `created_time`       BIGINT       NULL     COMMENT '创建时间',
    `updated_time`       BIGINT       NULL     COMMENT '更新时间',
    `is_deleted`         INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`          BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`          BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_annotation_task_id` (`annotation_task_id`),
    KEY `idx_step_id` (`step_id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '任务工序关联表';

-- 工序任务团队关联表
CREATE TABLE IF NOT EXISTS `step_team_rel` (
    `id`               VARCHAR(64) NOT NULL COMMENT '主键ID',
    `task_step_rel_id` VARCHAR(64) NOT NULL COMMENT '任务工序关联ID',
    `team_id`          VARCHAR(64) NOT NULL COMMENT '团队ID',
    `created_by`       VARCHAR(64) NULL     COMMENT '创建人',
    `created_time`     BIGINT      NULL     COMMENT '创建时间',
    `updated_time`     BIGINT      NULL     COMMENT '更新时间',
    `is_deleted`       INT         NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`        BIGINT      NULL     COMMENT '创建时间戳',
    `update_at`        BIGINT      NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_task_step_rel_id` (`task_step_rel_id`),
    KEY `idx_team_id` (`team_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '工序任务团队关联表';

-- 工序任务人员关联表
CREATE TABLE IF NOT EXISTS `step_user_rel` (
    `id`                VARCHAR(64) NOT NULL COMMENT '主键ID',
    `task_step_rel_id`  VARCHAR(64) NOT NULL COMMENT '任务工序关联ID',
    `user_id`           VARCHAR(64) NOT NULL COMMENT '用户ID',
    `can_receive_data`  INT         NOT NULL DEFAULT 1 COMMENT '是否允许领取数据(0=否,1=是)',
    `created_by`        VARCHAR(64) NULL     COMMENT '创建人',
    `created_time`      BIGINT      NULL     COMMENT '创建时间',
    `updated_time`      BIGINT      NULL     COMMENT '更新时间',
    `is_deleted`        INT         NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`         BIGINT      NULL     COMMENT '创建时间戳',
    `update_at`         BIGINT      NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_task_step_rel_id` (`task_step_rel_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '工序任务人员关联表';

-- 任务数据集单元表
CREATE TABLE IF NOT EXISTS `task_dataset_unit` (
    `id`               VARCHAR(64) NOT NULL COMMENT '主键ID',
    `task_step_rel_id` VARCHAR(64) NOT NULL COMMENT '任务工序关联ID',
    `dataset_unit_id`  VARCHAR(64) NOT NULL COMMENT '数据集单元ID',
    `assignee_id`      VARCHAR(64) NULL     COMMENT '被分配人ID',
    `is_first_qc`      INT         NOT NULL DEFAULT 0 COMMENT '是否首次质检',
    `is_first_ap`      INT         NOT NULL DEFAULT 0 COMMENT '是否首次验收',
    `status`           INT         NOT NULL DEFAULT 0 COMMENT '操作状态',
    `flow_status`      INT         NOT NULL DEFAULT 3 COMMENT '流程状态(0=标注提交,1=质检提交,2=验收提交,3=无状态)',
    `is_invalid`       INT         NOT NULL DEFAULT 0 COMMENT '是否标记无效(0=有效,1=无效)',
    `created_time`     BIGINT      NULL     COMMENT '创建时间',
    `updated_time`     BIGINT      NULL     COMMENT '更新时间',
    `is_deleted`       INT         NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`        BIGINT      NULL     COMMENT '创建时间戳',
    `update_at`        BIGINT      NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_task_step_rel_id` (`task_step_rel_id`),
    KEY `idx_dataset_unit_id` (`dataset_unit_id`),
    KEY `idx_assignee_id` (`assignee_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '任务数据集单元表';

-- 任务数据集单元日志表
CREATE TABLE IF NOT EXISTS `task_dataset_unit_log` (
    `id`                  VARCHAR(64) NOT NULL COMMENT '主键ID',
    `task_unit_id`        VARCHAR(64) NOT NULL COMMENT '任务单元ID',
    `task_step_rel_id`    VARCHAR(64) NOT NULL COMMENT '任务工序关联ID',
    `status`              INT         NOT NULL DEFAULT 0 COMMENT '操作状态',
    `flow_status`         INT         NOT NULL DEFAULT 3 COMMENT '流程状态',
    `unit_operate_record` TEXT        NULL     COMMENT '单元操作记录',
    `operate_time`        INT         NULL     COMMENT '操作时间',
    `is_first_qc`         INT         NOT NULL DEFAULT 0 COMMENT '是否首次质检',
    `is_first_ap`         INT         NOT NULL DEFAULT 0 COMMENT '是否首次验收',
    `is_invalid`          INT         NOT NULL DEFAULT 0 COMMENT '是否标记无效',
    `reject_reason`       TEXT        NULL     COMMENT '驳回原因',
    `reject_to_step_id`   VARCHAR(64) NULL     COMMENT '驳回到工序ID',
    `handler_id`          VARCHAR(64) NULL     COMMENT '处理人ID',
    `team_id`             VARCHAR(64) NULL     COMMENT '团队ID',
    `result`              TEXT        NULL     COMMENT '结果',
    `created_time`        BIGINT      NULL     COMMENT '创建时间',
    `updated_time`        BIGINT      NULL     COMMENT '更新时间',
    `is_deleted`          INT         NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`           BIGINT      NULL     COMMENT '创建时间戳',
    `update_at`           BIGINT      NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_task_unit_id` (`task_unit_id`),
    KEY `idx_task_step_rel_id` (`task_step_rel_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '任务数据集单元日志表';

-- 批次处理表
CREATE TABLE IF NOT EXISTS `batch_process` (
    `id`                VARCHAR(64) NOT NULL COMMENT '主键ID',
    `task_step_rel_id`  VARCHAR(64) NOT NULL COMMENT '任务工序关联ID',
    `assignee_id`       VARCHAR(64) NULL     COMMENT '被分配人ID',
    `total_count`       INT         NOT NULL DEFAULT 0 COMMENT '总数量',
    `qualified_count`   INT         NOT NULL DEFAULT 0 COMMENT '合格数量',
    `unqualified_count` INT         NOT NULL DEFAULT 0 COMMENT '不合格数量',
    `status`            INT         NOT NULL DEFAULT 0 COMMENT '批次处理流程状态',
    `created_time`      BIGINT      NULL     COMMENT '创建时间',
    `updated_time`      BIGINT      NULL     COMMENT '更新时间',
    `is_deleted`        INT         NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`         BIGINT      NULL     COMMENT '创建时间戳',
    `update_at`         BIGINT      NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_task_step_rel_id` (`task_step_rel_id`),
    KEY `idx_assignee_id` (`assignee_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '批次处理表';

-- 批次单元关联表
CREATE TABLE IF NOT EXISTS `batch_unit_rel` (
    `id`               VARCHAR(64) NOT NULL COMMENT '主键ID',
    `batch_process`    VARCHAR(64) NOT NULL COMMENT '批次处理ID',
    `task_unit_id`     VARCHAR(64) NOT NULL COMMENT '任务单元ID',
    `task_step_rel_id` VARCHAR(64) NOT NULL COMMENT '任务工序关联ID',
    `assignee_id`      VARCHAR(64) NULL     COMMENT '被分配人ID',
    `created_time`     BIGINT      NULL     COMMENT '创建时间',
    `updated_time`     BIGINT      NULL     COMMENT '更新时间',
    `is_deleted`       INT         NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`        BIGINT      NULL     COMMENT '创建时间戳',
    `update_at`        BIGINT      NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_batch_process` (`batch_process`),
    KEY `idx_task_unit_id` (`task_unit_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '批次单元关联表';

-- 数据包表
CREATE TABLE IF NOT EXISTS `data_package` (
    `id`                      VARCHAR(64)    NOT NULL COMMENT '主键ID',
    `package_no`              VARCHAR(64)    NULL     COMMENT '数据包编号',
    `task_step_rel_id`        VARCHAR(64)    NOT NULL COMMENT '任务工序关联ID',
    `task_id`                 VARCHAR(64)    NOT NULL COMMENT '任务ID',
    `status`                  INT            NOT NULL DEFAULT 0 COMMENT '操作状态',
    `flow_status`             INT            NOT NULL DEFAULT 3 COMMENT '流程状态',
    `total_count`             INT            NOT NULL DEFAULT 0 COMMENT '总数量',
    `pending_annotate_count`  INT            NOT NULL DEFAULT 0 COMMENT '待标注数量',
    `pending_rework_count`    INT            NOT NULL DEFAULT 0 COMMENT '待返修数量',
    `qualified_count`         INT            NOT NULL DEFAULT 0 COMMENT '合格数量',
    `unqualified_count`       INT            NOT NULL DEFAULT 0 COMMENT '不合格数量',
    `pass_rate`               DECIMAL(10, 4) NULL     COMMENT '通过率',
    `valid_count`             INT            NOT NULL DEFAULT 0 COMMENT '有效数量',
    `invalid_count`           INT            NOT NULL DEFAULT 0 COMMENT '无效数量',
    `total_object_count`      INT            NOT NULL DEFAULT 0 COMMENT '总对象数量',
    `assignee_id`             VARCHAR(64)    NULL     COMMENT '被分配人ID',
    `assigned_time`           BIGINT         NULL     COMMENT '分配时间',
    `submitted_time`          BIGINT         NULL     COMMENT '提交时间',
    `org_id`                  VARCHAR(64)    NULL     COMMENT '机构ID',
    `created_time`            BIGINT         NULL     COMMENT '创建时间',
    `updated_time`            BIGINT         NULL     COMMENT '更新时间',
    `is_deleted`              INT            NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`               BIGINT         NULL     COMMENT '创建时间戳',
    `update_at`               BIGINT         NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_task_step_rel_id` (`task_step_rel_id`),
    KEY `idx_task_id` (`task_id`),
    KEY `idx_assignee_id` (`assignee_id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '数据包表';

-- 数据包操作日志表
CREATE TABLE IF NOT EXISTS `data_package_log` (
    `id`                       VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `package_id`               VARCHAR(64)  NOT NULL COMMENT '数据包ID',
    `task_step_rel_id`         VARCHAR(64)  NOT NULL COMMENT '任务工序关联ID',
    `step_name`                VARCHAR(255) NULL     COMMENT '工序名称',
    `status`                   INT          NOT NULL DEFAULT 0 COMMENT '操作状态',
    `flow_status`              INT          NOT NULL DEFAULT 3 COMMENT '流程状态',
    `package_operation_record` TEXT         NULL     COMMENT '数据包操作记录',
    `reject_reason`            TEXT         NULL     COMMENT '驳回原因',
    `reject_to_step_id`        VARCHAR(64)  NULL     COMMENT '驳回到工序ID',
    `operator_name`            VARCHAR(255) NULL     COMMENT '操作人名称',
    `operator_team_name`       VARCHAR(255) NULL     COMMENT '操作人团队名称',
    `operation_time`           BIGINT       NULL     COMMENT '操作时间',
    `org_id`                   VARCHAR(64)  NULL     COMMENT '机构ID',
    `created_time`             BIGINT       NULL     COMMENT '创建时间',
    `updated_time`             BIGINT       NULL     COMMENT '更新时间',
    `is_deleted`               INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`                BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`                BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_package_id` (`package_id`),
    KEY `idx_task_step_rel_id` (`task_step_rel_id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '数据包操作日志表';

-- 数据包单元关联表
CREATE TABLE IF NOT EXISTS `package_unit_rel` (
    `id`               VARCHAR(64) NOT NULL COMMENT '主键ID',
    `package_id`       VARCHAR(64) NOT NULL COMMENT '数据包ID',
    `task_unit_id`     VARCHAR(64) NOT NULL COMMENT '任务单元ID',
    `task_id`          VARCHAR(64) NOT NULL COMMENT '任务ID',
    `task_step_rel_id` VARCHAR(64) NOT NULL COMMENT '任务工序关联ID',
    `is_first_qc`      INT         NOT NULL DEFAULT 0 COMMENT '是否首次质检',
    `is_first_ap`      INT         NOT NULL DEFAULT 0 COMMENT '是否首次验收',
    `assignee_id`      VARCHAR(64) NULL     COMMENT '被分配人ID',
    `assigned_time`    BIGINT      NULL     COMMENT '分配时间',
    `submitted_time`   BIGINT      NULL     COMMENT '提交时间',
    `org_id`           VARCHAR(64) NULL     COMMENT '机构ID',
    `created_time`     BIGINT      NULL     COMMENT '创建时间',
    `updated_time`     BIGINT      NULL     COMMENT '更新时间',
    `is_deleted`       INT         NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`        BIGINT      NULL     COMMENT '创建时间戳',
    `update_at`        BIGINT      NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_package_id` (`package_id`),
    KEY `idx_task_unit_id` (`task_unit_id`),
    KEY `idx_task_step_rel_id` (`task_step_rel_id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '数据包单元关联表';

-- 数据释放记录表
CREATE TABLE IF NOT EXISTS `data_release_log` (
    `id`                   VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `task_id`              VARCHAR(64)  NOT NULL COMMENT '任务ID',
    `task_step_rel_id`     VARCHAR(64)  NOT NULL COMMENT '任务工序关联ID',
    `release_to_step_id`   VARCHAR(64)  NULL     COMMENT '释放到工序ID',
    `package_id`           VARCHAR(64)  NULL     COMMENT '数据包ID',
    `dataset_unit_id`      VARCHAR(64)  NULL     COMMENT '数据集单元ID',
    `data_name`            VARCHAR(255) NULL     COMMENT '数据名称',
    `release_account`      VARCHAR(255) NULL     COMMENT '释放账号',
    `release_by`           VARCHAR(64)  NULL     COMMENT '释放人',
    `release_time`         BIGINT       NULL     COMMENT '释放时间',
    `release_reason`       TEXT         NULL     COMMENT '释放原因',
    `original_assignee_id` VARCHAR(64)  NULL     COMMENT '原被分配人ID',
    `original_assigned_time` BIGINT     NULL     COMMENT '原分配时间',
    `org_id`               VARCHAR(64)  NULL     COMMENT '机构ID',
    `created_time`         BIGINT       NULL     COMMENT '创建时间',
    `is_deleted`           INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`            BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`            BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_task_id` (`task_id`),
    KEY `idx_task_step_rel_id` (`task_step_rel_id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '数据释放记录表';

-- 个人任务状态表
CREATE TABLE IF NOT EXISTS `personal_task_status` (
    `id`               VARCHAR(64) NOT NULL COMMENT '主键ID',
    `task_id`          VARCHAR(64) NOT NULL COMMENT '任务ID',
    `task_step_rel_id` VARCHAR(64) NOT NULL COMMENT '任务工序关联ID',
    `assignee_id`      VARCHAR(64) NOT NULL COMMENT '被分配人ID',
    `source_id`        VARCHAR(64) NULL     COMMENT '来源ID',
    `source_type`      INT         NOT NULL DEFAULT 0 COMMENT '来源类型(0=数据包,1=批次,2=数据集单元)',
    `org_id`           VARCHAR(64) NULL     COMMENT '机构ID',
    `created_time`     BIGINT      NULL     COMMENT '创建时间',
    `is_deleted`       INT         NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`        BIGINT      NULL     COMMENT '创建时间戳',
    `update_at`        BIGINT      NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_task_step_rel_id` (`task_step_rel_id`),
    KEY `idx_assignee_id` (`assignee_id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '个人任务状态表';

-- 个人数据集日志关联表
CREATE TABLE IF NOT EXISTS `personal_dataset_log_rel` (
    `id`                      VARCHAR(64) NOT NULL COMMENT '主键ID',
    `personal_task_status_id` VARCHAR(64) NOT NULL COMMENT '个人任务状态ID',
    `task_dataset_unit_log`   VARCHAR(64) NOT NULL COMMENT '任务数据集单元日志ID',
    `create_at`               BIGINT      NULL     COMMENT '创建时间戳',
    `update_at`               BIGINT      NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_personal_task_status_id` (`personal_task_status_id`),
    KEY `idx_task_dataset_unit_log` (`task_dataset_unit_log`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '个人数据集日志关联表';

-- 个人任务统计表
CREATE TABLE IF NOT EXISTS `personal_task_stats` (
    `id`                          VARCHAR(64)    NOT NULL COMMENT '主键ID',
    `task_step_rel_id`            VARCHAR(64)    NOT NULL COMMENT '任务工序关联ID',
    `task_id`                     VARCHAR(64)    NOT NULL COMMENT '任务ID',
    `user_id`                     VARCHAR(64)    NOT NULL COMMENT '用户ID',
    `stat_date`                   DATE           NULL     COMMENT '统计日期',
    `stat_type`                   INT            NOT NULL DEFAULT 0 COMMENT '统计类型(0=整体,1=当日)',
    `pending_rework_package_count` INT           NOT NULL DEFAULT 0 COMMENT '待返修包数量',
    `in_progress_package_count`   INT            NOT NULL DEFAULT 0 COMMENT '进行中包数量',
    `submitted_package_count`     INT            NOT NULL DEFAULT 0 COMMENT '已提交包数量',
    `pending_rework_count`        INT            NOT NULL DEFAULT 0 COMMENT '待返修数量',
    `submitted_annotate_count`    INT            NOT NULL DEFAULT 0 COMMENT '已提交标注数量',
    `total_annotated_count`       INT            NOT NULL DEFAULT 0 COMMENT '总标注数量',
    `valid_count`                 INT            NOT NULL DEFAULT 0 COMMENT '有效数量',
    `invalid_count`               INT            NOT NULL DEFAULT 0 COMMENT '无效数量',
    `total_object_count`          INT            NOT NULL DEFAULT 0 COMMENT '总对象数量',
    `first_pass_rate`             DECIMAL(10, 4) NULL     COMMENT '首次通过率',
    `current_pass_rate`           DECIMAL(10, 4) NULL     COMMENT '当前通过率',
    `unqualified_object_count`    INT            NOT NULL DEFAULT 0 COMMENT '不合格对象数量',
    `object_pass_rate`            DECIMAL(10, 4) NULL     COMMENT '对象通过率',
    `reject_rate`                 DECIMAL(10, 4) NULL     COMMENT '驳回率',
    `rework_count`                INT            NOT NULL DEFAULT 0 COMMENT '返修数量',
    `avg_execution_time`          BIGINT         NULL     COMMENT '平均执行时间',
    `org_id`                      VARCHAR(64)    NULL     COMMENT '机构ID',
    `created_time`                BIGINT         NULL     COMMENT '创建时间',
    `updated_time`                BIGINT         NULL     COMMENT '更新时间',
    `is_deleted`                  INT            NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`                   BIGINT         NULL     COMMENT '创建时间戳',
    `update_at`                   BIGINT         NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_task_step_rel_id` (`task_step_rel_id`),
    KEY `idx_task_id` (`task_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '个人任务统计表';

-- 标注结果表
CREATE TABLE IF NOT EXISTS `annotation_result` (
    `id`                 VARCHAR(64) NOT NULL COMMENT '主键ID',
    `package_unit_rel_id` VARCHAR(64) NOT NULL COMMENT '数据包单元关联ID',
    `task_step_rel_id`   VARCHAR(64) NOT NULL COMMENT '任务工序关联ID',
    `user_id`            VARCHAR(64) NOT NULL COMMENT '用户ID',
    `step_type`          INT         NOT NULL DEFAULT 0 COMMENT '工序类型(0=标注,1=质检,2=验收)',
    `annotation_data`    LONGTEXT    NULL     COMMENT '标注数据',
    `result_status`      INT         NOT NULL DEFAULT 0 COMMENT '结果状态(0=暂存,1=已提交)',
    `qc_result`          INT         NULL     COMMENT '质检结果(0=合格,1=不合格)',
    `qc_reason`          TEXT        NULL     COMMENT '质检原因',
    `qc_comment`         TEXT        NULL     COMMENT '质检备注',
    `accept_result`      INT         NULL     COMMENT '验收结果(0=合格,1=不合格)',
    `accept_comment`     TEXT        NULL     COMMENT '验收备注',
    `submitted_time`     BIGINT      NULL     COMMENT '提交时间',
    `is_rework_result`   INT         NOT NULL DEFAULT 0 COMMENT '是否返修结果(0=否,1=是)',
    `previous_result_id` VARCHAR(64) NULL     COMMENT '上一次结果ID',
    `org_id`             VARCHAR(64) NULL     COMMENT '机构ID',
    `created_time`       BIGINT      NULL     COMMENT '创建时间',
    `updated_time`       BIGINT      NULL     COMMENT '更新时间',
    `is_deleted`         INT         NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`          BIGINT      NULL     COMMENT '创建时间戳',
    `update_at`          BIGINT      NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_package_unit_rel_id` (`package_unit_rel_id`),
    KEY `idx_task_step_rel_id` (`task_step_rel_id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '标注结果表';

-- 机构工具关联表
CREATE TABLE IF NOT EXISTS `org_tool_rel` (
    `id`            VARCHAR(64) NOT NULL COMMENT '主键ID',
    `org_id`        VARCHAR(64) NOT NULL COMMENT '机构ID',
    `template_type` VARCHAR(64) NOT NULL COMMENT '模板类型(0=通用,1=问答)',
    `is_deleted`    INT         NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`     BIGINT      NULL     COMMENT '创建时间戳',
    `update_at`     BIGINT      NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '机构工具关联表';

-- 模型表
CREATE TABLE IF NOT EXISTS `model` (
    `id`           VARCHAR(64)    NOT NULL COMMENT '主键ID',
    `model_name`   VARCHAR(255)   NOT NULL COMMENT '模型名称',
    `provider`     VARCHAR(255)   NULL     COMMENT '提供商',
    `api_endpoint` VARCHAR(512)   NULL     COMMENT 'API端点',
    `api_key`      VARCHAR(512)   NULL     COMMENT 'API密钥',
    `model_type`   INT            NOT NULL DEFAULT 0 COMMENT '模型类型(0=语言模型,1=视觉模型,2=多模态模型)',
    `temperature`  DECIMAL(10, 4) NULL     COMMENT '温度参数',
    `max_tokens`   INT            NULL     COMMENT '最大Token数',
    `created_by`   VARCHAR(64)    NULL     COMMENT '创建人',
    `status`       INT            NOT NULL DEFAULT 1 COMMENT '模型状态(0=禁用,1=启用)',
    `created_time` BIGINT         NULL     COMMENT '创建时间',
    `updated_time` BIGINT         NULL     COMMENT '更新时间',
    `org_id`       VARCHAR(64)    NULL     COMMENT '机构ID',
    `is_deleted`   INT            NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`    BIGINT         NULL     COMMENT '创建时间戳',
    `update_at`    BIGINT         NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '模型表';

-- 能力表
CREATE TABLE IF NOT EXISTS `capability` (
    `id`                  VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `capability_name`     VARCHAR(255) NOT NULL COMMENT '能力名称',
    `input_dataset_type`  VARCHAR(255) NULL     COMMENT '输入数据集类型',
    `output_dataset_type` VARCHAR(255) NULL     COMMENT '输出数据集类型',
    `template_type`       VARCHAR(64)  NULL     COMMENT '模板类型',
    `description`         TEXT         NULL     COMMENT '描述',
    `created_by`          VARCHAR(64)  NULL     COMMENT '创建人',
    `status`              INT          NOT NULL DEFAULT 0 COMMENT '能力状态(0=待发布,1=启用中,2=禁用中)',
    `default_version_id`  VARCHAR(64)  NULL     COMMENT '默认版本ID',
    `created_time`        BIGINT       NULL     COMMENT '创建时间',
    `updated_time`        BIGINT       NULL     COMMENT '更新时间',
    `org_id`              VARCHAR(64)  NULL     COMMENT '机构ID',
    `is_deleted`          INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`           BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`           BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '能力表';

-- 能力版本表
CREATE TABLE IF NOT EXISTS `capability_version` (
    `id`                  VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `capability_id`       VARCHAR(64)  NOT NULL COMMENT '能力ID',
    `version_no`          VARCHAR(64)  NOT NULL COMMENT '版本号',
    `version_alias`       VARCHAR(255) NULL     COMMENT '版本别名',
    `model_config_type`   INT          NOT NULL DEFAULT 0 COMMENT '模型配置地址类型(0=镜像地址,1=模型选择)',
    `docker_image`        VARCHAR(512) NULL     COMMENT 'Docker镜像',
    `model_id`            VARCHAR(64)  NULL     COMMENT '模型ID',
    `label_mapping_type`  INT          NOT NULL DEFAULT 0 COMMENT '标签映射方式(0=不限制,1=模板标签,2=prompt)',
    `need_gpu`            INT          NOT NULL DEFAULT 0 COMMENT '是否需要GPU(0=否,1=是)',
    `cpu_cores`           INT          NULL     COMMENT 'CPU核数',
    `gpu_memory`          INT          NULL     COMMENT 'GPU显存(MB)',
    `ram_memory`          INT          NULL     COMMENT '内存(MB)',
    `created_by`          VARCHAR(64)  NULL     COMMENT '创建人',
    `version_status`      INT          NOT NULL DEFAULT 0 COMMENT '版本状态(0=启用,1=禁用)',
    `is_default`          INT          NOT NULL DEFAULT 0 COMMENT '是否为默认版本(0=否,1=是)',
    `created_time`        BIGINT       NULL     COMMENT '创建时间',
    `updated_time`        BIGINT       NULL     COMMENT '更新时间',
    `org_id`              VARCHAR(64)  NULL     COMMENT '机构ID',
    `is_deleted`          INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`           BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`           BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_capability_id` (`capability_id`),
    KEY `idx_model_id` (`model_id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '能力版本表';

-- 能力运行记录表
CREATE TABLE IF NOT EXISTS `capability_run_log` (
    `id`              VARCHAR(64) NOT NULL COMMENT '主键ID',
    `run_id`          VARCHAR(64) NULL     COMMENT '运行ID',
    `capability_id`   VARCHAR(64) NOT NULL COMMENT '能力ID',
    `version_id`      VARCHAR(64) NOT NULL COMMENT '版本ID',
    `created_by`      VARCHAR(64) NULL     COMMENT '创建人',
    `total_count`     INT         NOT NULL DEFAULT 0 COMMENT '总数量',
    `progress_status` INT         NOT NULL DEFAULT 0 COMMENT '进度状态(0=排队中,1=执行中,2=处理完成,3=已终止,4=处理失败)',
    `success_count`   INT         NOT NULL DEFAULT 0 COMMENT '成功数量',
    `fail_count`      INT         NOT NULL DEFAULT 0 COMMENT '失败数量',
    `created_time`    BIGINT      NULL     COMMENT '创建时间',
    `updated_time`    BIGINT      NULL     COMMENT '更新时间',
    `org_id`          VARCHAR(64) NULL     COMMENT '机构ID',
    `is_deleted`      INT         NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`       BIGINT      NULL     COMMENT '创建时间戳',
    `update_at`       BIGINT      NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_capability_id` (`capability_id`),
    KEY `idx_version_id` (`version_id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '能力运行记录表';

-- 系统配置表
CREATE TABLE IF NOT EXISTS `system_config` (
    `id`              VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `config_key`      VARCHAR(255) NOT NULL COMMENT '配置键',
    `config_value`    TEXT         NULL     COMMENT '配置值',
    `config_file_id`  VARCHAR(64)  NULL     COMMENT '配置文件ID',
    `config_category` INT          NOT NULL DEFAULT 0 COMMENT '配置分类(0=logo,1=image,2=theme,3=language,4=copyright,...)',
    `is_image`        INT          NOT NULL DEFAULT 0 COMMENT '是否为图片(0=否,1=是)',
    `description`     TEXT         NULL     COMMENT '描述',
    `theme_color`     VARCHAR(64)  NULL     COMMENT '主题颜色',
    `language`        VARCHAR(64)  NULL     COMMENT '语言',
    `created_time`    BIGINT       NULL     COMMENT '创建时间',
    `updated_time`    BIGINT       NULL     COMMENT '更新时间',
    `is_deleted`      INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`       BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`       BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '系统配置表';

-- 机构表
CREATE TABLE IF NOT EXISTS `organization` (
    `id`                  VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `org_name`            VARCHAR(255) NOT NULL COMMENT '机构名称',
    `admin_assign_status` INT          NOT NULL DEFAULT 0 COMMENT '管理员分配状态',
    `admin_name`          VARCHAR(255) NULL     COMMENT '管理员名称',
    `description`         TEXT         NULL     COMMENT '描述',
    `status`              INT          NOT NULL DEFAULT 0 COMMENT '机构状态(0=开启,1=关闭)',
    `created_time`        BIGINT       NULL     COMMENT '创建时间',
    `updated_time`        BIGINT       NULL     COMMENT '更新时间',
    `is_deleted`          INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`           BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`           BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '机构表';

-- 团队表
CREATE TABLE IF NOT EXISTS `team` (
    `id`           VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `team_name`    VARCHAR(255) NOT NULL COMMENT '团队名称',
    `org_id`       VARCHAR(64)  NOT NULL COMMENT '机构ID',
    `status`       INT          NOT NULL DEFAULT 0 COMMENT '团队状态(0=开启,1=关闭)',
    `description`  TEXT         NULL     COMMENT '描述',
    `is_default`   INT          NOT NULL DEFAULT 0 COMMENT '是否默认团队(0=否,1=是)',
    `created_time` BIGINT       NULL     COMMENT '创建时间',
    `updated_time` BIGINT       NULL     COMMENT '更新时间',
    `is_deleted`   INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`    BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`    BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '团队表';

-- 用户表
CREATE TABLE IF NOT EXISTS `sys_user` (
    `id`           VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `real_name`    VARCHAR(255) NULL     COMMENT '真实姓名',
    `username`     VARCHAR(255) NOT NULL COMMENT '用户名',
    `password`     VARCHAR(512) NOT NULL COMMENT '密码',
    `email`        VARCHAR(255) NULL     COMMENT '邮箱',
    `phone`        VARCHAR(64)  NULL     COMMENT '手机号',
    `description`  TEXT         NULL     COMMENT '描述',
    `is_locked`    INT          NOT NULL DEFAULT 0 COMMENT '锁定状态(0=未锁定,1=锁定)',
    `status`       INT          NOT NULL DEFAULT 0 COMMENT '账号状态(0=开启,1=关闭)',
    `org_id`       VARCHAR(64)  NULL     COMMENT '机构ID',
    `team_id`      VARCHAR(64)  NULL     COMMENT '团队ID',
    `created_by`   VARCHAR(64)  NULL     COMMENT '创建人',
    `created_time` BIGINT       NULL     COMMENT '创建时间',
    `updated_time` BIGINT       NULL     COMMENT '更新时间',
    `is_deleted`   INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`    BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`    BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_org_id` (`org_id`),
    KEY `idx_team_id` (`team_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- 角色表
CREATE TABLE IF NOT EXISTS `role` (
    `id`           VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `role_name`    VARCHAR(255) NOT NULL COMMENT '角色名称',
    `org_id`       VARCHAR(64)  NULL     COMMENT '机构ID',
    `description`  TEXT         NULL     COMMENT '描述',
    `role_code`    INT          NULL DEFAULT 3 COMMENT '角色标识(0=超级管理员,1=机构管理员,2=团队管理员,3=其他)',
    `status`       INT          NOT NULL DEFAULT 0 COMMENT '角色状态(0=开启,1=关闭,2=默认)',
    `created_by`   VARCHAR(64)  NULL     COMMENT '创建人',
    `created_time` BIGINT       NULL     COMMENT '创建时间',
    `updated_time` BIGINT       NULL     COMMENT '更新时间',
    `is_deleted`   INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`    BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`    BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '角色表';

-- 用户角色关联表
CREATE TABLE IF NOT EXISTS `user_role_rel` (
    `id`         VARCHAR(64) NOT NULL COMMENT '主键ID',
    `user_id`    VARCHAR(64) NOT NULL COMMENT '用户ID',
    `role_id`    VARCHAR(64) NOT NULL COMMENT '角色ID',
    `is_default` INT         NULL DEFAULT 0 COMMENT '是否初始角色(0=否,1=是)',
    `is_deleted` INT         NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`  BIGINT      NULL     COMMENT '创建时间戳',
    `update_at`  BIGINT      NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_role_id` (`role_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户角色关联表';

-- 权限表
CREATE TABLE IF NOT EXISTS `permission` (
    `id`              VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `parent_id`       VARCHAR(64)  NULL     COMMENT '父权限ID',
    `permission_name` VARCHAR(255) NOT NULL COMMENT '权限名称',
    `permission_code` VARCHAR(255) NOT NULL COMMENT '权限代码',
    `route`           VARCHAR(512) NULL     COMMENT '路由',
    `sort_order`      INT          NOT NULL DEFAULT 0 COMMENT '排序',
    `permission_type` INT          NOT NULL DEFAULT 0 COMMENT '权限类别(0=菜单权限,1=按钮权限)',
    `created_time`    BIGINT       NULL     COMMENT '创建时间',
    `updated_time`    BIGINT       NULL     COMMENT '更新时间',
    `is_deleted`      INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`       BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`       BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '权限表';

-- 权限角色关联表
CREATE TABLE IF NOT EXISTS `role_permission_rel` (
    `id`            VARCHAR(64) NOT NULL COMMENT '主键ID',
    `role_id`       VARCHAR(64) NOT NULL COMMENT '角色ID',
    `permission_id` VARCHAR(64) NOT NULL COMMENT '权限ID',
    `created_time`  BIGINT      NULL     COMMENT '创建时间',
    `updated_time`  BIGINT      NULL     COMMENT '更新时间',
    `is_deleted`    INT         NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`     BIGINT      NULL     COMMENT '创建时间戳',
    `update_at`     BIGINT      NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_role_id` (`role_id`),
    KEY `idx_permission_id` (`permission_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '权限角色关联表';

-- 邀请记录表
CREATE TABLE IF NOT EXISTS `invitation_record` (
    `id`               VARCHAR(64)  NOT NULL COMMENT '主键ID',
    `invitee_email`    VARCHAR(255) NOT NULL COMMENT '被邀请人邮箱',
    `invitation_token` VARCHAR(512) NOT NULL COMMENT '邀请Token',
    `org_id`           VARCHAR(64)  NOT NULL COMMENT '机构ID',
    `team_id`          VARCHAR(64)  NULL     COMMENT '团队ID',
    `inviter_id`       VARCHAR(64)  NOT NULL COMMENT '邀请人ID',
    `status`           INT          NOT NULL DEFAULT 0 COMMENT '邀请状态(0=待注册,1=已注册,2=已过期)',
    `expire_time`      BIGINT       NULL     COMMENT '过期时间',
    `created_time`     BIGINT       NULL     COMMENT '创建时间',
    `is_deleted`       INT          NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`        BIGINT       NULL     COMMENT '创建时间戳',
    `update_at`        BIGINT       NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_org_id` (`org_id`),
    KEY `idx_invitee_email` (`invitee_email`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '邀请记录表';

-- 文件映射表
CREATE TABLE IF NOT EXISTS `file_mapping` (
    `id`         VARCHAR(64)    NOT NULL COMMENT '主键ID',
    `file_size`  DECIMAL(20, 4) NULL     COMMENT '文件大小',
    `file_url`   VARCHAR(512)   NULL     COMMENT '文件URL',
    `file_name`  VARCHAR(255)   NULL     COMMENT '文件名称',
    `file_link`  VARCHAR(512)   NULL     COMMENT '文件链接',
    `file_type`  VARCHAR(64)    NULL     COMMENT '文件类型',
    `org_id`     VARCHAR(64)    NULL     COMMENT '机构ID',
    `is_deleted` INT            NOT NULL DEFAULT 0 COMMENT '逻辑删除(0=未删除,1=已删除)',
    `create_at`  BIGINT         NULL     COMMENT '创建时间戳',
    `update_at`  BIGINT         NULL     COMMENT '更新时间戳',
    PRIMARY KEY (`id`),
    KEY `idx_org_id` (`org_id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '文件映射表';
