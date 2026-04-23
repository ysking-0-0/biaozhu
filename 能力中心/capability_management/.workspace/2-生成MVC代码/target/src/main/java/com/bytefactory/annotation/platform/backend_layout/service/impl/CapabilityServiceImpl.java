
package com.bytefactory.annotation.platform.backend_layout.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bytefactory.annotation.platform.backend_layout.dto.request.capability.CapabilityCreateRequest;
import com.bytefactory.annotation.platform.backend_layout.dto.request.capability.CapabilityPageRequest;
import com.bytefactory.annotation.platform.backend_layout.dto.request.capability.CapabilityRunRequest;
import com.bytefactory.annotation.platform.backend_layout.dto.request.capability.CapabilityUpdateRequest;
import com.bytefactory.annotation.platform.backend_layout.dto.request.capability.DatasetSelectPageRequest;
import com.bytefactory.annotation.platform.backend_layout.dto.response.capability.CapabilityDetailResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.capability.CapabilityPageResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.capability.CapabilityRunLogResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.capability.CapabilityVersionPageResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.capability.DatasetSelectPageResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.capability.FileTypeOptionResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.capability.ModelOptionResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.capability.TagOptionResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.capability.ToolOptionResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.common.PageResponse;
import com.bytefactory.annotation.platform.backend_layout.service.CapabilityService;
import com.bytefactory.annotation.platform.entity.Capability;
import com.bytefactory.annotation.platform.entity.CapabilityRunLog;
import com.bytefactory.annotation.platform.entity.CapabilityVersion;
import com.bytefactory.annotation.platform.entity.Dataset;
import com.bytefactory.annotation.platform.entity.DatasetUnit;
import com.bytefactory.annotation.platform.entity.FileMapping;
import com.bytefactory.annotation.platform.entity.FileType;
import com.bytefactory.annotation.platform.entity.Model;
import com.bytefactory.annotation.platform.entity.SysUser;
import com.bytefactory.annotation.platform.entity.Tag;
import com.bytefactory.annotation.platform.entity.Tool;
import com.bytefactory.annotation.platform.getuserinfo.utils.CurrentUserUtils;
import com.bytefactory.annotation.platform.mapper.CapabilityMapper;
import com.bytefactory.annotation.platform.mapper.CapabilityRunLogMapper;
import com.bytefactory.annotation.platform.mapper.CapabilityVersionMapper;
import com.bytefactory.annotation.platform.mapper.DatasetMapper;
import com.bytefactory.annotation.platform.mapper.DatasetUnitMapper;
import com.bytefactory.annotation.platform.mapper.FileMappingMapper;
import com.bytefactory.annotation.platform.mapper.FileTypeMapper;
import com.bytefactory.annotation.platform.mapper.ModelMapper;
import com.bytefactory.annotation.platform.mapper.SysUserMapper;
import com.bytefactory.annotation.platform.mapper.TagMapper;
import com.bytefactory.annotation.platform.mapper.ToolMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CapabilityServiceImpl extends ServiceImpl<CapabilityMapper, Capability> implements CapabilityService {

    @Autowired
    private CapabilityVersionMapper capabilityVersionMapper;

    @Autowired
    private CapabilityRunLogMapper capabilityRunLogMapper;

    @Autowired
    private TagMapper tagMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private FileTypeMapper fileTypeMapper;

    @Autowired
    private ToolMapper toolMapper;

    @Autowired
    private ModelMapper modelMapper;

    @Autowired
    private DatasetMapper datasetMapper;

    @Autowired
    private DatasetUnitMapper datasetUnitMapper;

    @Autowired
    private FileMappingMapper fileMappingMapper;

    // ==================== 枚举转换 ====================

    private String convertCapabilityStatus(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 0: return "待发布";
            case 1: return "启用中";
            case 2: return "禁用中";
            default: return "";
        }
    }

    private String convertVersionStatus(Integer status) {
        if (status == null) return "";
        switch (status) {
            case 0: return "启用";
            case 1: return "禁用";
            default: return "";
        }
    }

    private String convertIsDefault(Integer isDefault) {
        if (isDefault == null) return "";
        return isDefault == 1 ? "是" : "否";
    }

    private String convertTemplateType(Integer templateType) {
        if (templateType == null) return "";
        switch (templateType) {
            case 0: return "通用模板";
            case 1: return "问答对模板";
            default: return "";
        }
    }

    private String convertProgressStatus(Integer progressStatus) {
        if (progressStatus == null) return "";
        switch (progressStatus) {
            case 0: return "排队中";
            case 1: return "执行中";
            case 2: return "处理完成";
            case 3: return "已终止";
            case 4: return "处理失败";
            default: return "";
        }
    }

    private String convertLabelMappingType(Integer labelMappingType) {
        if (labelMappingType == null) return "";
        switch (labelMappingType) {
            case 0: return "不限制";
            case 1: return "模板标签";
            case 2: return "prompt";
            default: return "";
        }
    }

    private String convertModelConfigType(Integer modelConfigType) {
        if (modelConfigType == null) return "";
        switch (modelConfigType) {
            case 0: return "镜像地址";
            case 1: return "模型选择";
            default: return "";
        }
    }

    // ==================== 查询用户真实姓名 ====================

    private String getUserRealName(String userId) {
        if (!StringUtils.hasText(userId)) return null;
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getId, userId)
                        .eq(SysUser::getIsDeleted, 0)
        );
        return user != null ? user.getRealName() : null;
    }

    // ==================== 查询版本别名 ====================

    private String getVersionAlias(String versionId) {
        if (!StringUtils.hasText(versionId)) return null;
        CapabilityVersion version = capabilityVersionMapper.selectOne(
                new LambdaQueryWrapper<CapabilityVersion>()
                        .eq(CapabilityVersion::getId, versionId)
                        .eq(CapabilityVersion::getIsDeleted, 0)
        );
        return version != null ? version.getVersionAlias() : null;
    }

    // ==================== 查询标签列表 ====================

    private List<String> getTagNames(String objectId) {
        List<Tag> tags = tagMapper.selectList(
                new LambdaQueryWrapper<Tag>()
                        .eq(Tag::getObjectId, objectId)
                        .eq(Tag::getTagType, 3)
                        .eq(Tag::getIsDeleted, 0)
        );
        return tags.stream().map(Tag::getTagName).collect(Collectors.toList());
    }

    // ==================== 构建版本响应 ====================

    private CapabilityVersionPageResponse buildVersionPageResponse(CapabilityVersion version) {
        CapabilityVersionPageResponse resp = new CapabilityVersionPageResponse();
        resp.setId(version.getId());
        resp.setVersionNo(version.getVersionNo());
        resp.setVersionAlias(version.getVersionAlias());
        resp.setIsDefault(version.getIsDefault());
        resp.setIsDefaultDesc(convertIsDefault(version.getIsDefault()));
        resp.setCreatorName(getUserRealName(version.getCreatedBy()));
        resp.setCreatedTime(version.getCreatedTime());
        resp.setVersionStatus(version.getVersionStatus());
        resp.setVersionStatusDesc(convertVersionStatus(version.getVersionStatus()));
        return resp;
    }

    // ==================== API 实现 ====================

    @Override
    public PageResponse<CapabilityPageResponse> pageCapability(CapabilityPageRequest request) {
        String orgId = CurrentUserUtils.getOrgId();

        LambdaQueryWrapper<Capability> wrapper = new LambdaQueryWrapper<Capability>()
                .eq(Capability::getOrgId, orgId)
                .eq(Capability::getIsDeleted, 0)
                .like(StringUtils.hasText(request.getCapabilityName()),
                        Capability::getCapabilityName, request.getCapabilityName())
                .eq(request.getStatus() != null, Capability::getStatus, request.getStatus())
                .orderByDesc(Capability::getCreatedTime);

        Page<Capability> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<Capability> resultPage = baseMapper.selectPage(page, wrapper);

        List<CapabilityPageResponse> records = resultPage.getRecords().stream().map(capability -> {
            CapabilityPageResponse resp = new CapabilityPageResponse();
            resp.setId(capability.getId());
            resp.setCapabilityName(capability.getCapabilityName());
            resp.setStatus(capability.getStatus());
            resp.setStatusDesc(convertCapabilityStatus(capability.getStatus()));
            resp.setDefaultVersionAlias(getVersionAlias(capability.getDefaultVersionId()));
            resp.setCreatorName(getUserRealName(capability.getCreatedBy()));
            resp.setCreatedTime(capability.getCreatedTime());
            resp.setTagNames(getTagNames(capability.getId()));

            // 统计排队中和执行中的运行任务数量
            Long queueCount = capabilityRunLogMapper.selectCount(
                    new LambdaQueryWrapper<CapabilityRunLog>()
                            .eq(CapabilityRunLog::getCapabilityId, capability.getId())
                            .eq(CapabilityRunLog::getProgressStatus, 0)
                            .eq(CapabilityRunLog::getIsDeleted, 0)
            );
            Long runningCount = capabilityRunLogMapper.selectCount(
                    new LambdaQueryWrapper<CapabilityRunLog>()
                            .eq(CapabilityRunLog::getCapabilityId, capability.getId())
                            .eq(CapabilityRunLog::getProgressStatus, 1)
                            .eq(CapabilityRunLog::getIsDeleted, 0)
            );
            resp.setQueueCount(queueCount.intValue());
            resp.setRunningCount(runningCount.intValue());
            return resp;
        }).collect(Collectors.toList());

        return PageResponse.of(records, resultPage.getTotal(), request.getPageNum(), request.getPageSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createCapability(CapabilityCreateRequest request) {
        String orgId = CurrentUserUtils.getOrgId();
        String userId = CurrentUserUtils.getUserId();

        if (!StringUtils.hasText(request.getCapabilityName())) {
            throw new RuntimeException("能力名称不能为空");
        }
        if (request.getCapabilityName().length() > 50) {
            throw new RuntimeException("能力名称长度不能超过50个字符");
        }
        if (!StringUtils.hasText(request.getInputDatasetType())) {
            throw new RuntimeException("输入数据集类型不能为空");
        }
        if (!StringUtils.hasText(request.getOutputDatasetType())) {
            throw new RuntimeException("输出数据集类型不能为空");
        }

        // 校验名称唯一
        Long count = baseMapper.selectCount(
                new LambdaQueryWrapper<Capability>()
                        .eq(Capability::getCapabilityName, request.getCapabilityName())
                        .eq(Capability::getOrgId, orgId)
                        .eq(Capability::getIsDeleted, 0)
        );
        if (count > 0) {
            throw new RuntimeException("同机构下能力名称已存在");
        }

        Capability capability = new Capability();
        capability.setId(UUID.randomUUID().toString().replace("-", ""));
        capability.setCapabilityName(request.getCapabilityName());
        capability.setInputDatasetType(request.getInputDatasetType());
        capability.setOutputDatasetType(request.getOutputDatasetType());
        capability.setTemplateType(request.getTemplateType());
        capability.setDescription(request.getDescription());
        capability.setStatus(0);
        capability.setCreatedBy(userId);
        capability.setOrgId(orgId);
        capability.setCreatedTime(System.currentTimeMillis());
        capability.setIsDeleted(0);
        baseMapper.insert(capability);

        // 插入标签
        if (request.getTagNames() != null && !request.getTagNames().isEmpty()) {
            for (String tagName : request.getTagNames()) {
                Tag tag = new Tag();
                tag.setId(UUID.randomUUID().toString().replace("-", ""));
                tag.setObjectId(capability.getId());
                tag.setTagName(tagName);
                tag.setTagType(3);
                tag.setOrgId(orgId);
                tag.setIsDeleted(0);
                tag.setCreatedTime(System.currentTimeMillis());
                tagMapper.insert(tag);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCapability(CapabilityUpdateRequest request) {
        String orgId = CurrentUserUtils.getOrgId();

        Capability existing = baseMapper.selectOne(
                new LambdaQueryWrapper<Capability>()
                        .eq(Capability::getId, request.getId())
                        .eq(Capability::getIsDeleted, 0)
        );
        if (existing == null) {
            throw new RuntimeException("能力不存在");
        }

        if (!StringUtils.hasText(request.getCapabilityName())) {
            throw new RuntimeException("能力名称不能为空");
        }
        if (request.getCapabilityName().length() > 50) {
            throw new RuntimeException("能力名称长度不能超过50个字符");
        }

        // 校验名称唯一（排除自身）
        Long count = baseMapper.selectCount(
                new LambdaQueryWrapper<Capability>()
                        .eq(Capability::getCapabilityName, request.getCapabilityName())
                        .eq(Capability::getOrgId, orgId)
                        .eq(Capability::getIsDeleted, 0)
                        .ne(Capability::getId, request.getId())
        );
        if (count > 0) {
            throw new RuntimeException("同机构下能力名称已存在");
        }

        Capability capability = new Capability();
        capability.setId(request.getId());
        capability.setCapabilityName(request.getCapabilityName());
        capability.setInputDatasetType(request.getInputDatasetType());
        capability.setOutputDatasetType(request.getOutputDatasetType());
        capability.setTemplateType(request.getTemplateType());
        capability.setDescription(request.getDescription());
        capability.setUpdatedTime(System.currentTimeMillis());
        baseMapper.updateById(capability);

        // 删除原有标签
        tagMapper.update(null,
                new LambdaUpdateWrapper<Tag>()
                        .eq(Tag::getObjectId, request.getId())
                        .eq(Tag::getTagType, 3)
                        .set(Tag::getIsDeleted, 1)
        );

        // 重新插入标签
        if (request.getTagNames() != null && !request.getTagNames().isEmpty()) {
            for (String tagName : request.getTagNames()) {
                Tag tag = new Tag();
                tag.setId(UUID.randomUUID().toString().replace("-", ""));
                tag.setObjectId(request.getId());
                tag.setTagName(tagName);
                tag.setTagType(3);
                tag.setOrgId(orgId);
                tag.setIsDeleted(0);
                tag.setCreatedTime(System.currentTimeMillis());
                tagMapper.insert(tag);
            }
        }
    }

    @Override
    public CapabilityDetailResponse getCapabilityDetail(String id) {
        Capability capability = baseMapper.selectOne(
                new LambdaQueryWrapper<Capability>()
                        .eq(Capability::getId, id)
                        .eq(Capability::getIsDeleted, 0)
        );
        if (capability == null) {
            throw new RuntimeException("能力不存在");
        }

        CapabilityDetailResponse resp = new CapabilityDetailResponse();
        resp.setId(capability.getId());
        resp.setCapabilityName(capability.getCapabilityName());
        resp.setStatus(capability.getStatus());
        resp.setStatusDesc(convertCapabilityStatus(capability.getStatus()));
        resp.setDefaultVersionId(capability.getDefaultVersionId());
        resp.setDescription(capability.getDescription());
        resp.setCreatedTime(capability.getCreatedTime());
        resp.setCreatorName(getUserRealName(capability.getCreatedBy()));

        // 默认版本别名
        resp.setDefaultVersionAlias(getVersionAlias(capability.getDefaultVersionId()));

        // 输入数据集类型
        if (StringUtils.hasText(capability.getInputDatasetType())) {
            FileType inputFileType = fileTypeMapper.selectOne(
                    new LambdaQueryWrapper<FileType>()
                            .eq(FileType::getId, capability.getInputDatasetType())
                            .eq(FileType::getIsDeleted, 0)
            );
            if (inputFileType != null) {
                resp.setInputDatasetTypeId(inputFileType.getId());
                resp.setInputDatasetTypeName(inputFileType.getTypeDesc());
            }
        }

        // 输出数据集类型
        if (StringUtils.hasText(capability.getOutputDatasetType())) {
            FileType outputFileType = fileTypeMapper.selectOne(
                    new LambdaQueryWrapper<FileType>()
                            .eq(FileType::getId, capability.getOutputDatasetType())
                            .eq(FileType::getIsDeleted, 0)
            );
            if (outputFileType != null) {
                resp.setOutputDatasetTypeId(outputFileType.getId());
                resp.setOutputDatasetTypeName(outputFileType.getTypeDesc());
            }
        }

        // 模板类型
        if (StringUtils.hasText(capability.getTemplateType())) {
            Tool tool = toolMapper.selectOne(
                    new LambdaQueryWrapper<Tool>()
                            .eq(Tool::getId, capability.getTemplateType())
                            .eq(Tool::getIsDeleted, 0)
            );
            if (tool != null) {
                resp.setTemplateTypeId(tool.getId());
                resp.setTemplateTypeName(convertTemplateType(tool.getTemplateType()));
            }
        }

        // 标签列表
        resp.setTagNames(getTagNames(capability.getId()));

        // 版本列表
        List<CapabilityVersion> versions = capabilityVersionMapper.selectList(
                new LambdaQueryWrapper<CapabilityVersion>()
                        .eq(CapabilityVersion::getCapabilityId, id)
                        .eq(CapabilityVersion::getIsDeleted, 0)
                        .orderByDesc(CapabilityVersion::getCreatedTime)
        );
        List<CapabilityVersionPageResponse> versionResponses = versions.stream()
                .map(this::buildVersionPageResponse)
                .collect(Collectors.toList());
        resp.setVersions(versionResponses);

        // 运行记录
        List<CapabilityRunLog> runLogs = capabilityRunLogMapper.selectList(
                new LambdaQueryWrapper<CapabilityRunLog>()
                        .eq(CapabilityRunLog::getCapabilityId, id)
                        .eq(CapabilityRunLog::getIsDeleted, 0)
                        .orderByDesc(CapabilityRunLog::getCreatedTime)
        );
        List<CapabilityRunLogResponse> runLogResponses = runLogs.stream().map(log -> {
            CapabilityRunLogResponse logResp = new CapabilityRunLogResponse();
            logResp.setRunId(log.getRunId());
            logResp.setVersionAlias(getVersionAlias(log.getVersionId()));
            logResp.setTotalCount(log.getTotalCount());
            logResp.setSuccessCount(log.getSuccessCount());
            logResp.setFailCount(log.getFailCount());
            logResp.setProgressStatus(log.getProgressStatus());
            logResp.setProgressDesc(convertProgressStatus(log.getProgressStatus()));

            // 计算进度百分比
            if (log.getTotalCount() != null && log.getTotalCount() > 0
                    && log.getSuccessCount() != null && log.getFailCount() != null) {
                int processed = log.getSuccessCount() + log.getFailCount();
                int percent = (int) Math.round((double) processed / log.getTotalCount() * 100);
                logResp.setProgressPercent(Math.min(percent, 100));
            } else {
                logResp.setProgressPercent(0);
            }

            // 关联数据集名称（通过 createdBy 查找对应的输入/输出数据集）
            // 此处通过 run_id 关联 dataset 表查询输入输出数据集名称
            // 由于 capability_run_log 未直接存储 dataset_id，通过 run_id 匹配
            // 实际业务中可扩展，此处暂置 null
            logResp.setInputDatasetName(null);
            logResp.setOutputDatasetName(null);

            return logResp;
        }).collect(Collectors.toList());
        resp.setRunLogs(runLogResponses);

        return resp;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publishCapability(String id) {
        Capability capability = baseMapper.selectOne(
                new LambdaQueryWrapper<Capability>()
                        .eq(Capability::getId, id)
                        .eq(Capability::getIsDeleted, 0)
        );
        if (capability == null) {
            throw new RuntimeException("能力不存在");
        }
        if (!Integer.valueOf(0).equals(capability.getStatus())) {
            throw new RuntimeException("仅待发布状态的能力可发布");
        }

        // 校验是否存在启用状态的版本
        Long enabledVersionCount = capabilityVersionMapper.selectCount(
                new LambdaQueryWrapper<CapabilityVersion>()
                        .eq(CapabilityVersion::getCapabilityId, id)
                        .eq(CapabilityVersion::getVersionStatus, 0)
                        .eq(CapabilityVersion::getIsDeleted, 0)
        );
        if (enabledVersionCount == 0) {
            throw new RuntimeException("请先创建并启用至少一个版本后再发布能力");
        }

        baseMapper.update(null,
                new LambdaUpdateWrapper<Capability>()
                        .eq(Capability::getId, id)
                        .set(Capability::getStatus, 1)
                        .set(Capability::getUpdatedTime, System.currentTimeMillis())
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disableCapability(String id) {
        Capability capability = baseMapper.selectOne(
                new LambdaQueryWrapper<Capability>()
                        .eq(Capability::getId, id)
                        .eq(Capability::getIsDeleted, 0)
        );
        if (capability == null) {
            throw new RuntimeException("能力不存在");
        }
        if (!Integer.valueOf(1).equals(capability.getStatus())) {
            throw new RuntimeException("仅启用中状态的能力可禁用");
        }

        baseMapper.update(null,
                new LambdaUpdateWrapper<Capability>()
                        .eq(Capability::getId, id)
                        .set(Capability::getStatus, 2)
                        .set(Capability::getUpdatedTime, System.currentTimeMillis())
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enableCapability(String id) {
        Capability capability = baseMapper.selectOne(
                new LambdaQueryWrapper<Capability>()
                        .eq(Capability::getId, id)
                        .eq(Capability::getIsDeleted, 0)
        );
        if (capability == null) {
            throw new RuntimeException("能力不存在");
        }
        if (!Integer.valueOf(2).equals(capability.getStatus())) {
            throw new RuntimeException("仅禁用中状态的能力可启用");
        }

        baseMapper.update(null,
                new LambdaUpdateWrapper<Capability>()
                        .eq(Capability::getId, id)
                        .set(Capability::getStatus, 1)
                        .set(Capability::getUpdatedTime, System.currentTimeMillis())
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCapability(String id) {
        Capability capability = baseMapper.selectOne(
                new LambdaQueryWrapper<Capability>()
                        .eq(Capability::getId, id)
                        .eq(Capability::getIsDeleted, 0)
        );
        if (capability == null) {
            throw new RuntimeException("能力不存在");
        }
        if (!Integer.valueOf(2).equals(capability.getStatus())) {
            throw new RuntimeException("仅禁用中状态的能力可删除");
        }

        // 逻辑删除能力
        baseMapper.update(null,
                new LambdaUpdateWrapper<Capability>()
                        .eq(Capability::getId, id)
                        .set(Capability::getIsDeleted, 1)
                        .set(Capability::getUpdatedTime, System.currentTimeMillis())
        );

        // 级联删除版本
        capabilityVersionMapper.update(null,
                new LambdaUpdateWrapper<CapabilityVersion>()
                        .eq(CapabilityVersion::getCapabilityId, id)
                        .set(CapabilityVersion::getIsDeleted, 1)
                        .set(CapabilityVersion::getUpdatedTime, System.currentTimeMillis())
        );

        // 级联删除标签
        tagMapper.update(null,
                new LambdaUpdateWrapper<Tag>()
                        .eq(Tag::getObjectId, id)
                        .eq(Tag::getTagType, 3)
                        .set(Tag::getIsDeleted, 1)
        );
    }

    @Override
    public List<FileTypeOptionResponse> listFileTypeOptions() {
        List<FileType> fileTypes = fileTypeMapper.selectList(
                new LambdaQueryWrapper<FileType>()
                        .eq(FileType::getIsDeleted, 0)
        );
        return fileTypes.stream().map(ft -> {
            FileTypeOptionResponse resp = new FileTypeOptionResponse();
            resp.setId(ft.getId());
            resp.setTypeName(ft.getTypeName());
            resp.setTypeDesc(ft.getTypeDesc());
            return resp;
        }).collect(Collectors.toList());
    }

    @Override
    public List<ToolOptionResponse> listToolOptions() {
        List<Tool> tools = toolMapper.selectList(
                new LambdaQueryWrapper<Tool>()
                        .eq(Tool::getIsDeleted, 0)
        );
        return tools.stream().map(tool -> {
            ToolOptionResponse resp = new ToolOptionResponse();
            resp.setId(tool.getId());
            resp.setToolName(tool.getToolName());
            resp.setTemplateType(tool.getTemplateType());
            resp.setTemplateTypeDesc(convertTemplateType(tool.getTemplateType()));
            return resp;
        }).collect(Collectors.toList());
    }

    @Override
    public List<TagOptionResponse> listTagOptions() {
        String orgId = CurrentUserUtils.getOrgId();
        List<Tag> tags = tagMapper.selectList(
                new LambdaQueryWrapper<Tag>()
                        .eq(Tag::getTagType, 3)
                        .eq(Tag::getOrgId, orgId)
                        .eq(Tag::getIsDeleted, 0)
        );
        // 去重
        return tags.stream()
                .collect(Collectors.collectingAndThen(
                        Collectors.toMap(Tag::getTagName, t -> t, (a, b) -> a),
                        map -> map.values().stream().map(tag -> {
                            TagOptionResponse resp = new TagOptionResponse();
                            resp.setId(tag.getId());
                            resp.setTagName(tag.getTagName());
                            return resp;
                        }).collect(Collectors.toList())
                ));
    }

    @Override
    public List<ModelOptionResponse> listModelOptions() {
        List<Model> models = modelMapper.selectList(
                new LambdaQueryWrapper<Model>()
                        .eq(Model::getStatus, 1)
                        .eq(Model::getIsDeleted, 0)
        );
        return models.stream().map(model -> {
            ModelOptionResponse resp = new ModelOptionResponse();
            resp.setId(model.getId());
            resp.setModelName(model.getModelName());
            resp.setModelType(model.getModelType());
            return resp;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void runCapability(CapabilityRunRequest request) {
        String orgId = CurrentUserUtils.getOrgId();
        String userId = CurrentUserUtils.getUserId();

        if (!StringUtils.hasText(request.getCapabilityId())) {
            throw new RuntimeException("能力ID不能为空");
        }
        if (!StringUtils.hasText(request.getVersionId())) {
            throw new RuntimeException("版本ID不能为空");
        }
        if (!StringUtils.hasText(request.getInputDatasetId())) {
            throw new RuntimeException("输入数据集ID不能为空");
        }
        if (!StringUtils.hasText(request.getOutputDatasetName())) {
            throw new RuntimeException("输出数据集名称不能为空");
        }

        // 校验能力
        Capability capability = baseMapper.selectOne(
                new LambdaQueryWrapper<Capability>()
                        .eq(Capability::getId, request.getCapabilityId())
                        .eq(Capability::getIsDeleted, 0)
        );
        if (capability == null || !Integer.valueOf(1).equals(capability.getStatus())) {
            throw new RuntimeException("能力不存在或未启用");
        }

        // 校验版本
        CapabilityVersion version = capabilityVersionMapper.selectOne(
                new LambdaQueryWrapper<CapabilityVersion>()
                        .eq(CapabilityVersion::getId, request.getVersionId())
                        .eq(CapabilityVersion::getIsDeleted, 0)
        );
        if (version == null || !Integer.valueOf(0).equals(version.getVersionStatus())) {
            throw new RuntimeException("版本不存在或未启用");
        }

        // 校验排队任务数量
        Long queueCount = capabilityRunLogMapper.selectCount(
                new LambdaQueryWrapper<CapabilityRunLog>()
                        .eq(CapabilityRunLog::getCapabilityId, request.getCapabilityId())
                        .eq(CapabilityRunLog::getProgressStatus, 0)
                        .eq(CapabilityRunLog::getIsDeleted, 0)
        );
        if (queueCount >= 2) {
            throw new RuntimeException("排队任务已达上限（2个），请等待任务完成后再运行");
        }

        // 查询输入数据集信息
        Dataset inputDataset = datasetMapper.selectOne(
                new LambdaQueryWrapper<Dataset>()
                        .eq(Dataset::getId, request.getInputDatasetId())
                        .eq(Dataset::getIsDeleted, 0)
        );
        if (inputDataset == null) {
            throw new RuntimeException("输入数据集不存在");
        }

        // 统计数据集单元数量
        Long totalCount = datasetUnitMapper.selectCount(
                new LambdaQueryWrapper<DatasetUnit>()
                        .eq(DatasetUnit::getDatasetId, request.getInputDatasetId())
                        .eq(DatasetUnit::getIsDeleted, 0)
        );

        // 插入输出数据集
        Dataset outputDataset = new Dataset();
        outputDataset.setId(UUID.randomUUID().toString().replace("-", ""));
        outputDataset.setDatasetName(request.getOutputDatasetName());
        outputDataset.setDatasetFileType(2);
        outputDataset.setFileTypeId(capability.getOutputDatasetType());
        outputDataset.setOrgId(orgId);
        outputDataset.setCreatedBy(userId);
        outputDataset.setIsDeleted(0);
        outputDataset.setCreatedTime(System.currentTimeMillis());
        datasetMapper.insert(outputDataset);

        // 生成 run_id
        String runId = "ai" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));

        // 插入运行日志
        CapabilityRunLog runLog = new CapabilityRunLog();
        runLog.setId(UUID.randomUUID().toString().replace("-", ""));
        runLog.setRunId(runId);
        runLog.setCapabilityId(request.getCapabilityId());
        runLog.setVersionId(request.getVersionId());
        runLog.setTotalCount(totalCount.intValue());
        runLog.setProgressStatus(0);
        runLog.setSuccessCount(0);
        runLog.setFailCount(0);
        runLog.setOrgId(orgId);
        runLog.setCreatedBy(userId);
        runLog.setIsDeleted(0);
        runLog.setCreatedTime(System.currentTimeMillis());
        capabilityRunLogMapper.insert(runLog);
    }

    @Override
    public PageResponse<DatasetSelectPageResponse> pageDatasetSelect(DatasetSelectPageRequest request) {
        String orgId = CurrentUserUtils.getOrgId();

        boolean isAsc = "asc".equalsIgnoreCase(request.getSortOrder());

        LambdaQueryWrapper<Dataset> wrapper = new LambdaQueryWrapper<Dataset>()
                .eq(Dataset::getDatasetFileType, 0)
                .eq(Dataset::getOrgId, orgId)
                .eq(Dataset::getIsDeleted, 0)
                .like(StringUtils.hasText(request.getDatasetName()),
                        Dataset::getDatasetName, request.getDatasetName());

        if (isAsc) {
            wrapper.orderByAsc(Dataset::getCreatedTime);
        } else {
            wrapper.orderByDesc(Dataset::getCreatedTime);
        }

        Page<Dataset> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<Dataset> resultPage = datasetMapper.selectPage(page, wrapper);

        List<DatasetSelectPageResponse> records = resultPage.getRecords().stream().map(dataset -> {
            DatasetSelectPageResponse resp = new DatasetSelectPageResponse();
            resp.setId(dataset.getId());
            resp.setDatasetName(dataset.getDatasetName());
            resp.setCreatedTime(dataset.getCreatedTime());
            resp.setCreatorName(getUserRealName(dataset.getCreatedBy()));
            resp.setFileSize(dataset.getFileSize());

            // 封面图
            if (StringUtils.hasText(dataset.getCoverFileId())) {
                FileMapping fileMapping = fileMappingMapper.selectOne(
                        new LambdaQueryWrapper<FileMapping>()
                                .eq(FileMapping::getId, dataset.getCoverFileId())
                                .eq(FileMapping::getIsDeleted, 0)
                );
                resp.setCoverFileUrl(fileMapping != null ? fileMapping.getFileUrl() : null);
            } else {
                resp.setCoverFileUrl(null);
            }

            // 文件数量
            Long fileCount = datasetUnitMapper.selectCount(
                    new LambdaQueryWrapper<DatasetUnit>()
                            .eq(DatasetUnit::getDatasetId, dataset.getId())
                            .eq(DatasetUnit::getIsDeleted, 0)
            );
            resp.setFileCount(fileCount.intValue());

            return resp;
        }).collect(Collectors.toList());

        return PageResponse.of(records, resultPage.getTotal(), request.getPageNum(), request.getPageSize());
    }
}
