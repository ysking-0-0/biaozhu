
package com.bytefactory.annotation.platform.backend_layout.controller;

import com.bytefactory.annotation.platform.backend_layout.dto.request.capability.CapabilityVersionCreateRequest;
import com.bytefactory.annotation.platform.backend_layout.dto.request.capability.CapabilityVersionPageRequest;
import com.bytefactory.annotation.platform.backend_layout.dto.request.capability.CapabilityVersionUpdateRequest;
import com.bytefactory.annotation.platform.backend_layout.dto.response.capability.CapabilityVersionDetailResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.capability.CapabilityVersionPageResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.common.PageResponse;
import com.bytefactory.annotation.platform.backend_layout.dto.response.common.Result;
import com.bytefactory.annotation.platform.backend_layout.service.CapabilityVersionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "能力版本管理", description = "能力版本管理相关接口")
@RestController
@RequestMapping("/api-backend_layout/capability/version")
public class CapabilityVersionController {

    @Autowired
    private CapabilityVersionService capabilityVersionService;

    @Operation(summary = "版本列表分页查询")
    @GetMapping("/page")
    public Result<PageResponse<CapabilityVersionPageResponse>> pageCapabilityVersion(
            @RequestParam(value = "page_num", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "page_size", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "capability_id") String capabilityId,
            @RequestParam(value = "version_alias", required = false) String versionAlias) {
        CapabilityVersionPageRequest request = new CapabilityVersionPageRequest();
        request.setPageNum(pageNum);
        request.setPageSize(pageSize);
        request.setCapabilityId(capabilityId);
        request.setVersionAlias(versionAlias);
        return Result.success(capabilityVersionService.pageCapabilityVersion(request));
    }

    @Operation(summary = "新建版本")
    @PostMapping("/create")
    public Result<Void> createCapabilityVersion(@RequestBody CapabilityVersionCreateRequest request) {
        capabilityVersionService.createCapabilityVersion(request);
        return Result.success();
    }

    @Operation(summary = "编辑版本")
    @PutMapping("/update")
    public Result<Void> updateCapabilityVersion(@RequestBody CapabilityVersionUpdateRequest request) {
        capabilityVersionService.updateCapabilityVersion(request);
        return Result.success();
    }

    @Operation(summary = "版本详情")
    @GetMapping("/detail/{id}")
    public Result<CapabilityVersionDetailResponse> getCapabilityVersionDetail(
            @PathVariable("id") String id) {
        return Result.success(capabilityVersionService.getCapabilityVersionDetail(id));
    }

    @Operation(summary = "禁用版本")
    @PutMapping("/disable/{id}")
    public Result<Void> disableCapabilityVersion(@PathVariable("id") String id) {
        capabilityVersionService.disableCapabilityVersion(id);
        return Result.success();
    }

    @Operation(summary = "启用版本")
    @PutMapping("/enable/{id}")
    public Result<Void> enableCapabilityVersion(@PathVariable("id") String id) {
        capabilityVersionService.enableCapabilityVersion(id);
        return Result.success();
    }

    @Operation(summary = "删除版本")
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteCapabilityVersion(@PathVariable("id") String id) {
        capabilityVersionService.deleteCapabilityVersion(id);
        return Result.success();
    }

    @Operation(summary = "设为默认版本")
    @PutMapping("/set-default/{id}")
    public Result<Void> setDefaultCapabilityVersion(@PathVariable("id") String id) {
        capabilityVersionService.setDefaultCapabilityVersion(id);
        return Result.success();
    }
}
