
package com.bytefactory.annotation.platform.backend_layout.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bytefactory.annotation.platform.backend_layout.dto.request.capability.CapabilityVersionCreateRequest;
import com.bytefactory.annotation.platform.backend_layout.dto.request.capability.CapabilityVersionPageRequest;
import com.bytefactory.annotation.platform.backend_layout.dto.request.capability.CapabilityVersionParamDTO;
import com.bytefactory.annotation.platform.backend_layout.dto.request.capability.CapabilityVersionParamValueDTO;
import com.bytefactory.annotation.platform.backend_layout.dto.request.capability.CapabilityVersionUpdateRequest;
import com.bytefactory.annotation.platform.backend_layout.dto.response.capability.CapabilityVersionDetailResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.capability.CapabilityVersionPageResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.capability.CapabilityVersionParamResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.capability.CapabilityVersionParamValueResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.common.PageResponse;
import com.bytefactory.annotation.platform.backend_layout.service.CapabilityVersionService;
import com.bytefactory.annotation.platform.entity.Capability;
import com.bytefactory.annotation.platform.entity.CapabilityRunLog;
import com.bytefactory.annotation.platform.entity.CapabilityVersion;
import com.bytefactory.annotation.platform.entity.Model;
import com.bytefactory.annotation.platform.entity.SysUser;
import com.bytefactory.annotation.platform.getuserinfo.utils.CurrentUserUtils;
import com.bytefactory.annotation.platform.mapper.CapabilityMapper;
import com.bytefactory.annotation.platform.mapper.CapabilityRunLogMapper;
import com.bytefactory.annotation.platform.mapper.CapabilityVersionMapper;
import com.bytefactory.annotation.platform.mapper.ModelMapper;
import com.bytefactory.annotation.platform.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 注意：由于 ORM 组件中 CapabilityVersion 实体未包含 capability_version_param 和
 * capability_version_param_value 表对应的实体，此处通过注释说明参数相关逻辑，
 * 实际项目中需在 ORM 组件中补充对应实体和 Mapper。
 * 当前实现中参数相关操作以注释形式保留，核心版本 CRUD 逻辑完整实现。
 */
@Service
public class CapabilityVersionServiceImpl extends ServiceImpl<CapabilityVersionMapper, CapabilityVersion>
        implements CapabilityVersionService {

    @Autowired
    private CapabilityMapper capabilityMapper;

    @Autowired
    private CapabilityRunLogMapper capabilityRunLogMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private ModelMapper modelMapper;

    // ==================== 枚举转换 ====================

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

    private String convertModelConfigType(Integer modelConfigType) {
        if (modelConfigType == null) return "";
        switch (modelConfigType) {
            case 0: return "镜像地址";
            case 1: return "模型选择";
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

    // ==================== 自动生成版本号 ====================

    private String generateVersionNo(String capabilityId) {
        List<CapabilityVersion> versions = baseMapper.selectList(
                new LambdaQueryWrapper<CapabilityVersion>()
                        .eq(CapabilityVersion::getCapabilityId, capabilityId)
                        .eq(CapabilityVersion::getIsDeleted, 0)
                        .orderByDesc(CapabilityVersion::getCreatedTime)
        );
        int maxNo = 0;
        for (CapabilityVersion v : versions) {
            if (v.getVersionNo() != null && v.getVersionNo().startsWith("V")) {
                try {
                    int no = Integer.parseInt(v.getVersionNo().substring(1));
                    if (no > maxNo) maxNo = no;
                } catch (NumberFormatException ignored) {
                }
            }
        }
        return "V" + (maxNo + 1);
    }

    // ==================== API 实现 ====================

    @Override
    public PageResponse<CapabilityVersionPageResponse> pageCapabilityVersion(CapabilityVersionPageRequest request) {
        if (!StringUtils.hasText(request.getCapabilityId())) {
            throw new RuntimeException("能力ID不能为空");
        }

        LambdaQueryWrapper<CapabilityVersion> wrapper = new LambdaQueryWrapper<CapabilityVersion>()
                .eq(CapabilityVersion::getCapabilityId, request.getCapabilityId())
                .eq(CapabilityVersion::getIsDeleted, 0)
                .like(StringUtils.hasText(request.getVersionAlias()),
                        CapabilityVersion::getVersionAlias, request.getVersionAlias())
                .orderByDesc(CapabilityVersion::getCreatedTime);

        Page<CapabilityVersion> page = new Page<>(request.getPageNum(), request.getPageSize());
        Page<CapabilityVersion> resultPage = baseMapper.selectPage(page, wrapper);

        List<CapabilityVersionPageResponse> records = resultPage.getRecords().stream().map(version -> {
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
        }).collect(Collectors.toList());

        return PageResponse.of(records, resultPage.getTotal(), request.getPageNum(), request.getPageSize());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createCapabilityVersion(CapabilityVersionCreateRequest request) {
        String orgId = CurrentUserUtils.getOrgId();
        String userId = CurrentUserUtils.getUserId();

        // 校验能力存在
        Capability capability = capabilityMapper.selectOne(
                new LambdaQueryWrapper<Capability>()
                        .eq(Capability::getId, request.getCapabilityId())
                        .eq(Capability::getIsDeleted, 0)
        );
        if (capability == null) {
            throw new RuntimeException("能力不存在");
        }

        if (!StringUtils.hasText(request.getVersionAlias())) {
            throw new RuntimeException("版本别名不能为空");
        }
        if (request.getVersionAlias().length() > 50) {
            throw new RuntimeException("版本别名长度不能超过50个字符");
        }

        // 校验版本别名唯一
        Long count = baseMapper.selectCount(
                new LambdaQueryWrapper<CapabilityVersion>()
                        .eq(CapabilityVersion::getCapabilityId, request.getCapabilityId())
                        .eq(CapabilityVersion::getVersionAlias, request.getVersionAlias())
                        .eq(CapabilityVersion::getIsDeleted, 0)
        );
        if (count > 0) {
            throw new RuntimeException("同能力下版本别名已存在");
        }

        // 生成版本号
        String versionNo = generateVersionNo(request.getCapabilityId());

        // 判断是否为第一个版本
        Long existingCount = baseMapper.selectCount(
                new LambdaQueryWrapper<CapabilityVersion>()
                        .eq(CapabilityVersion::getCapabilityId, request.getCapabilityId())
                        .eq(CapabilityVersion::getIsDeleted, 0)
        );
        int isDefault = existingCount == 0 ? 1 : 0;

        CapabilityVersion version = new CapabilityVersion();
        version.setId(UUID.randomUUID().toString().replace("-", ""));
        version.setCapabilityId(request.getCapabilityId());
        version.setVersionNo(versionNo);
        version.setVersionAlias(request.getVersionAlias());
        version.setModelConfigType(request.getModelConfigType());
        version.setLabelMappingType(request.getLabelMappingType());
        version.setNeedGpu(request.getNeedGpu());
        version.setCpuCores(request.getCpuCores());
        version.setGpuMemory(request.getGpuMemory());
        version.setRamMemory(request.getRamMemory());
        version.setVersionStatus(0);
        version.setIsDefault(isDefault);
        version.setCreatedBy(userId);
        version.setOrgId(orgId);
        version.setIsDeleted(0);
        version.setCreatedTime(System.currentTimeMillis());

        // 根据 modelConfigType 设置对应字段
        if (request.getModelConfigType() != null && request.getModelConfigType() == 0) {
            version.setDockerImage(request.getDockerImage());
        } else if (request.getModelConfigType() != null && request.getModelConfigType() == 1) {
            version.setModelId(request.getModelId());
        }

        baseMapper.insert(version);

        // 若为默认版本，更新 capability.default_version_id
        if (isDefault == 1) {
            capabilityMapper.update(null,
                    new LambdaUpdateWrapper<Capability>()
                            .eq(Capability::getId, request.getCapabilityId())
                            .set(Capability::getDefaultVersionId, version.getId())
                            .set(Capability::getUpdatedTime, System.currentTimeMillis())
            );
        }

        // 参数配置（capability_version_param / capability_version_param_value）
        // 注：ORM 组件中未定义对应实体，实际项目中需补充实体和 Mapper 后实现
        // if (request.getParams() != null && !request.getParams().isEmpty()) {
        //     for (CapabilityVersionParamDTO param : request.getParams()) {
        //         CapabilityVersionParam paramEntity = new CapabilityVersionParam();
        //         paramEntity.setId(UUID.randomUUID().toString().replace("-", ""));
        //         paramEntity.setVersionId(version.getId());
        //         paramEntity.setParamOrder(param.getParamOrder());
        //         paramEntity.setZhName(param.getZhName());
        //         paramEntity.setEnName(param.getEnName());
        //         paramEntity.setHelpTip(param.getHelpTip());
        //         paramEntity.setIsRequired(param.getIsRequired());
        //         paramEntity.setParamType(param.getParamType());
        //         paramEntity.setDataType(param.getDataType());
        //         paramEntity.setIsDeleted(0);
        //         capabilityVersionParamMapper.insert(paramEntity);
        //         if (param.getValues() != null) {
        //             for (CapabilityVersionParamValueDTO val : param.getValues()) {
        //                 CapabilityVersionParamValue valEntity = new CapabilityVersionParamValue();
        //                 valEntity.setId(UUID.randomUUID().toString().replace("-", ""));
        //                 valEntity.setParamId(paramEntity.getId());
        //                 valEntity.setParentValueId(val.getParentValueId());
        //                 valEntity.setOptionValue(val.getOptionValue());
        //                 valEntity.setOptionDisplay(val.getOptionDisplay());
        //                 valEntity.setIsDefault(val.getIsDefault());
        //                 valEntity.setValueOrder(val.getValueOrder());
        //                 valEntity.setIsDeleted(0);
        //                 capabilityVersionParamValueMapper.insert(valEntity);
        //             }
        //         }
        //     }
        // }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCapabilityVersion(CapabilityVersionUpdateRequest request) {
        CapabilityVersion existing = baseMapper.selectOne(
                new LambdaQueryWrapper<CapabilityVersion>()
                        .eq(CapabilityVersion::getId, request.getId())
                        .eq(CapabilityVersion::getIsDeleted, 0)
        );
        if (existing == null) {
            throw new RuntimeException("版本不存在");
        }

        if (!StringUtils.hasText(request.getVersionAlias())) {
            throw new RuntimeException("版本别名不能为空");
        }
        if (request.getVersionAlias().length() > 50) {
            throw new RuntimeException("版本别名长度不能超过50个字符");
        }

        // 校验版本别名唯一（排除自身）
        Long count = baseMapper.selectCount(
                new LambdaQueryWrapper<CapabilityVersion>()
                        .eq(CapabilityVersion::getCapabilityId, existing.getCapabilityId())
                        .eq(CapabilityVersion::getVersionAlias, request.getVersionAlias())
                        .eq(CapabilityVersion::getIsDeleted, 0)
                        .ne(CapabilityVersion::getId, request.getId())
        );
        if (count > 0) {
            throw new RuntimeException("同能力下版本别名已存在");
        }

        CapabilityVersion version = new CapabilityVersion();
        version.setId(request.getId());
        version.setVersionAlias(request.getVersionAlias());
        version.setModelConfigType(request.getModelConfigType());
        version.setLabelMappingType(request.getLabelMappingType());
        version.setNeedGpu(request.getNeedGpu());
        version.setCpuCores(request.getCpuCores());
        version.setGpuMemory(request.getGpuMemory());
        version.setRamMemory(request.getRamMemory());
        version.setUpdatedTime(System.currentTimeMillis());

        if (request.getModelConfigType() != null && request.getModelConfigType() == 0) {
            version.setDockerImage(request.getDockerImage());
            version.setModelId(null);
        } else if (request.getModelConfigType() != null && request.getModelConfigType() == 1) {
            version.setModelId(request.getModelId());
            version.setDockerImage(null);
        }

        baseMapper.updateById(version);

        // 参数配置更新（ORM 组件中未定义对应实体，实际项目中需补充）
        // 删除原有参数：capabilityVersionParamMapper.update(null,
        //     new LambdaUpdateWrapper<CapabilityVersionParam>()
        //         .eq(CapabilityVersionParam::getVersionId, request.getId())
        //         .set(CapabilityVersionParam::getIsDeleted, 1));
        // 重新插入新参数（同新建版本逻辑）
    }

    @Override
    public CapabilityVersionDetailResponse getCapabilityVersionDetail(String id) {
        CapabilityVersion version = baseMapper.selectOne(
                new LambdaQueryWrapper<CapabilityVersion>()
                        .eq(CapabilityVersion::getId, id)
                        .eq(CapabilityVersion::getIsDeleted, 0)
        );
        if (version == null) {
            throw new RuntimeException("版本不存在");
        }

        CapabilityVersionDetailResponse resp = new CapabilityVersionDetailResponse();
        resp.setId(version.getId());
        resp.setVersionNo(version.getVersionNo());
        resp.setVersionAlias(version.getVersionAlias());
        resp.setVersionStatus(version.getVersionStatus());
        resp.setVersionStatusDesc(convertVersionStatus(version.getVersionStatus()));
        resp.setModelConfigType(version.getModelConfigType());
        resp.setModelConfigTypeDesc(convertModelConfigType(version.getModelConfigType()));
        resp.setDockerImage(version.getDockerImage());
        resp.setLabelMappingType(version.getLabelMappingType());
        resp.setLabelMappingTypeDesc(convertLabelMappingType(version.getLabelMappingType()));
        resp.setNeedGpu(version.getNeedGpu());
        resp.setCpuCores(version.getCpuCores());
        resp.setGpuMemory(version.getGpuMemory());
        resp.setRamMemory(version.getRamMemory());

        // 关联模型名称
        if (version.getModelConfigType() != null && version.getModelConfigType() == 1
                && StringUtils.hasText(version.getModelId())) {
            Model model = modelMapper.selectOne(
                    new LambdaQueryWrapper<Model>()
                            .eq(Model::getId, version.getModelId())
                            .eq(Model::getIsDeleted, 0)
            );
            if (model != null) {
                resp.setModelId(model.getId());
                resp.setModelName(model.getModelName());
            }
        }

        // 参数配置（ORM 组件中未定义对应实体，实际项目中需补充）
        // List<CapabilityVersionParam> params = capabilityVersionParamMapper.selectList(
        //     new LambdaQueryWrapper<CapabilityVersionParam>()
        //         .eq(CapabilityVersionParam::getVersionId, id)
        //         .eq(CapabilityVersionParam::getIsDeleted, 0)
        //         .orderByAsc(CapabilityVersionParam::getParamOrder));
        resp.setParams(Collections.emptyList());

        return resp;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void disableCapabilityVersion(String id) {
        CapabilityVersion version = baseMapper.selectOne(
                new LambdaQueryWrapper<CapabilityVersion>()
                        .eq(CapabilityVersion::getId, id)
                        .eq(CapabilityVersion::getIsDeleted, 0)
        );
        if (version == null) {
            throw new RuntimeException("版本不存在");
        }
        if (!Integer.valueOf(0).equals(version.getVersionStatus())) {
            throw new RuntimeException("仅启用状态的版本可禁用");
        }

        baseMapper.update(null,
                new LambdaUpdateWrapper<CapabilityVersion>()
                        .eq(CapabilityVersion::getId, id)
                        .set(CapabilityVersion::getVersionStatus, 1)
                        .set(CapabilityVersion::getUpdatedTime, System.currentTimeMillis())
        );

        // 若为默认版本，自动切换默认版本
        if (Integer.valueOf(1).equals(version.getIsDefault())) {
            // 取消当前版本默认状态
            baseMapper.update(null,
                    new LambdaUpdateWrapper<CapabilityVersion>()
                            .eq(CapabilityVersion::getId, id)
                            .set(CapabilityVersion::getIsDefault, 0)
            );

            // 查找同能力下其他启用状态的版本
            List<CapabilityVersion> otherEnabledVersions = baseMapper.selectList(
                    new LambdaQueryWrapper<CapabilityVersion>()
                            .eq(CapabilityVersion::getCapabilityId, version.getCapabilityId())
                            .eq(CapabilityVersion::getVersionStatus, 0)
                            .eq(CapabilityVersion::getIsDeleted, 0)
                            .ne(CapabilityVersion::getId, id)
                            .orderByDesc(CapabilityVersion::getCreatedTime)
            );

            if (!otherEnabledVersions.isEmpty()) {
                CapabilityVersion newDefault = otherEnabledVersions.get(0);
                baseMapper.update(null,
                        new LambdaUpdateWrapper<CapabilityVersion>()
                                .eq(CapabilityVersion::getId, newDefault.getId())
                                .set(CapabilityVersion::getIsDefault, 1)
                );
                capabilityMapper.update(null,
                        new LambdaUpdateWrapper<Capability>()
                                .eq(Capability::getId, version.getCapabilityId())
                                .set(Capability::getDefaultVersionId, newDefault.getId())
                                .set(Capability::getUpdatedTime, System.currentTimeMillis())
                );
            } else {
                capabilityMapper.update(null,
                        new LambdaUpdateWrapper<Capability>()
                                .eq(Capability::getId, version.getCapabilityId())
                                .set(Capability::getDefaultVersionId, null)
                                .set(Capability::getUpdatedTime, System.currentTimeMillis())
                );
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void enableCapabilityVersion(String id) {
        CapabilityVersion version = baseMapper.selectOne(
                new LambdaQueryWrapper<CapabilityVersion>()
                        .eq(CapabilityVersion::getId, id)
                        .eq(CapabilityVersion::getIsDeleted, 0)
        );
        if (version == null) {
            throw new RuntimeException("版本不存在");
        }
        if (!Integer.valueOf(1).equals(version.getVersionStatus())) {
            throw new RuntimeException("仅禁用状态的版本可启用");
        }

        baseMapper.update(null,
                new LambdaUpdateWrapper<CapabilityVersion>()
                        .eq(CapabilityVersion::getId, id)
                        .set(CapabilityVersion::getVersionStatus, 0)
                        .set(CapabilityVersion::getUpdatedTime, System.currentTimeMillis())
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCapabilityVersion(String id) {
        CapabilityVersion version = baseMapper.selectOne(
                new LambdaQueryWrapper<CapabilityVersion>()
                        .eq(CapabilityVersion::getId, id)
                        .eq(CapabilityVersion::getIsDeleted, 0)
        );
        if (version == null) {
            throw new RuntimeException("版本不存在");
        }

        // 校验无进行中的运行任务
        Long runningCount = capabilityRunLogMapper.selectCount(
                new LambdaQueryWrapper<CapabilityRunLog>()
                        .eq(CapabilityRunLog::getVersionId, id)
                        .in(CapabilityRunLog::getProgressStatus, 0, 1)
                        .eq(CapabilityRunLog::getIsDeleted, 0)
        );
        if (runningCount > 0) {
            throw new RuntimeException("该版本存在进行中的运行任务，无法删除");
        }

        baseMapper.update(null,
                new LambdaUpdateWrapper<CapabilityVersion>()
                        .eq(CapabilityVersion::getId, id)
                        .set(CapabilityVersion::getIsDeleted, 1)
                        .set(CapabilityVersion::getUpdatedTime, System.currentTimeMillis())
        );

        // 若为默认版本，自动切换默认版本
        if (Integer.valueOf(1).equals(version.getIsDefault())) {
            List<CapabilityVersion> otherVersions = baseMapper.selectList(
                    new LambdaQueryWrapper<CapabilityVersion>()
                            .eq(CapabilityVersion::getCapabilityId, version.getCapabilityId())
                            .eq(CapabilityVersion::getIsDeleted, 0)
                            .ne(CapabilityVersion::getId, id)
                            .orderByDesc(CapabilityVersion::getCreatedTime)
            );

            if (!otherVersions.isEmpty()) {
                CapabilityVersion newDefault = otherVersions.get(0);
                baseMapper.update(null,
                        new LambdaUpdateWrapper<CapabilityVersion>()
                                .eq(CapabilityVersion::getId, newDefault.getId())
                                .set(CapabilityVersion::getIsDefault, 1)
                );
                capabilityMapper.update(null,
                        new LambdaUpdateWrapper<Capability>()
                                .eq(Capability::getId, version.getCapabilityId())
                                .set(Capability::getDefaultVersionId, newDefault.getId())
                                .set(Capability::getUpdatedTime, System.currentTimeMillis())
                );
            } else {
                capabilityMapper.update(null,
                        new LambdaUpdateWrapper<Capability>()
                                .eq(Capability::getId, version.getCapabilityId())
                                .set(Capability::getDefaultVersionId, null)
                                .set(Capability::getUpdatedTime, System.currentTimeMillis())
                );
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultCapabilityVersion(String id) {
        CapabilityVersion version = baseMapper.selectOne(
                new LambdaQueryWrapper<CapabilityVersion>()
                        .eq(CapabilityVersion::getId, id)
                        .eq(CapabilityVersion::getIsDeleted, 0)
        );
        if (version == null) {
            throw new RuntimeException("版本不存在");
        }
        if (!Integer.valueOf(0).equals(version.getVersionStatus())) {
            throw new RuntimeException("禁用中的版本不支持设置为默认版本");
        }

        // 取消同能力下所有版本的默认状态
        baseMapper.update(null,
                new LambdaUpdateWrapper<CapabilityVersion>()
                        .eq(CapabilityVersion::getCapabilityId, version.getCapabilityId())
                        .set(CapabilityVersion::getIsDefault, 0)
        );

        // 设置当前版本为默认
        baseMapper.update(null,
                new LambdaUpdateWrapper<CapabilityVersion>()
                        .eq(CapabilityVersion::getId, id)
                        .set(CapabilityVersion::getIsDefault, 1)
                        .set(CapabilityVersion::getUpdatedTime, System.currentTimeMillis())
        );

        // 更新 capability.default_version_id
        capabilityMapper.update(null,
                new LambdaUpdateWrapper<Capability>()
                        .eq(Capability::getId, version.getCapabilityId())
                        .set(Capability::getDefaultVersionId, id)
                        .set(Capability::getUpdatedTime, System.currentTimeMillis())
        );
    }
}
