
package com.bytefactory.annotation.platform.backend_layout.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bytefactory.annotation.platform.backend_layout.dto.request.capability.CapabilityCreateRequest;
import com.bytefactory.annotation.platform.backend_layout.dto.request.capability.CapabilityPageRequest;
import com.bytefactory.annotation.platform.backend_layout.dto.request.capability.CapabilityRunRequest;
import com.bytefactory.annotation.platform.backend_layout.dto.request.capability.CapabilityUpdateRequest;
import com.bytefactory.annotation.platform.backend_layout.dto.request.capability.DatasetSelectPageRequest;
import com.bytefactory.annotation.platform.backend_layout.dto.response.capability.CapabilityDetailResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.capability.CapabilityPageResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.capability.DatasetSelectPageResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.capability.FileTypeOptionResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.capability.ModelOptionResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.capability.TagOptionResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.capability.ToolOptionResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.common.PageResponse;
import com.bytefactory.annotation.platform.entity.Capability;

import java.util.List;

public interface CapabilityService extends IService<Capability> {

    PageResponse<CapabilityPageResponse> pageCapability(CapabilityPageRequest request);

    void createCapability(CapabilityCreateRequest request);

    void updateCapability(CapabilityUpdateRequest request);

    CapabilityDetailResponse getCapabilityDetail(String id);

    void publishCapability(String id);

    void disableCapability(String id);

    void enableCapability(String id);

    void deleteCapability(String id);

    List<FileTypeOptionResponse> listFileTypeOptions();

    List<ToolOptionResponse> listToolOptions();

    List<TagOptionResponse> listTagOptions();

    List<ModelOptionResponse> listModelOptions();

    void runCapability(CapabilityRunRequest request);

    PageResponse<DatasetSelectPageResponse> pageDatasetSelect(DatasetSelectPageRequest request);
}
