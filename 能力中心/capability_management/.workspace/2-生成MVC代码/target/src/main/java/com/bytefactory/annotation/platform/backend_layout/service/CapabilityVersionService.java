
package com.bytefactory.annotation.platform.backend_layout.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bytefactory.annotation.platform.backend_layout.dto.request.capability.CapabilityVersionCreateRequest;
import com.bytefactory.annotation.platform.backend_layout.dto.request.capability.CapabilityVersionPageRequest;
import com.bytefactory.annotation.platform.backend_layout.dto.request.capability.CapabilityVersionUpdateRequest;
import com.bytefactory.annotation.platform.backend_layout.dto.response.capability.CapabilityVersionDetailResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.capability.CapabilityVersionPageResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.common.PageResponse;
import com.bytefactory.annotation.platform.entity.CapabilityVersion;

public interface CapabilityVersionService extends IService<CapabilityVersion> {

    PageResponse<CapabilityVersionPageResponse> pageCapabilityVersion(CapabilityVersionPageRequest request);

    void createCapabilityVersion(CapabilityVersionCreateRequest request);

    void updateCapabilityVersion(CapabilityVersionUpdateRequest request);

    CapabilityVersionDetailResponse getCapabilityVersionDetail(String id);

    void disableCapabilityVersion(String id);

    void enableCapabilityVersion(String id);

    void deleteCapabilityVersion(String id);

    void setDefaultCapabilityVersion(String id);
}
