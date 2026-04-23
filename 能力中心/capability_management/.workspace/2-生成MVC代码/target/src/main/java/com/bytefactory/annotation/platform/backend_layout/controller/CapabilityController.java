
package com.bytefactory.annotation.platform.backend_layout.controller;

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
import com.bytefactory.annotation.platform.backend_layout.dto.response.common.Result;
import com.bytefactory.annotation.platform.backend_layout.service.CapabilityService;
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

import java.util.List;

@Tag(name = "能力管理", description = "能力管理相关接口")
@RestController
@RequestMapping("/api-backend_layout/capability")
public class CapabilityController {

    @Autowired
    private CapabilityService capabilityService;

    @Operation(summary = "能力列表分页查询")
    @GetMapping("/page")
    public Result<PageResponse<CapabilityPageResponse>> pageCapability(
            @RequestParam(value = "page_num", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "page_size", defaultValue = "10") Integer pageSize,
            @RequestParam(value = "capability_name", required = false) String capabilityName,
            @RequestParam(value = "status", required = false) Integer status) {
        CapabilityPageRequest request = new CapabilityPageRequest();
        request.setPageNum(pageNum);
        request.setPageSize(pageSize);
        request.setCapabilityName(capabilityName);
        request.setStatus(status);
        return Result.success(capabilityService.pageCapability(request));
    }

    @Operation(summary = "新建能力")
    @PostMapping("/create")
    public Result<Void> createCapability(@RequestBody CapabilityCreateRequest request) {
        capabilityService.createCapability(request);
        return Result.success();
    }

    @Operation(summary = "编辑能力")
    @PutMapping("/update")
    public Result<Void> updateCapability(@RequestBody CapabilityUpdateRequest request) {
        capabilityService.updateCapability(request);
        return Result.success();
    }

    @Operation(summary = "能力详情")
    @GetMapping("/detail/{id}")
    public Result<CapabilityDetailResponse> getCapabilityDetail(@PathVariable("id") String id) {
        return Result.success(capabilityService.getCapabilityDetail(id));
    }

    @Operation(summary = "发布能力")
    @PutMapping("/publish/{id}")
    public Result<Void> publishCapability(@PathVariable("id") String id) {
        capabilityService.publishCapability(id);
        return Result.success();
    }

    @Operation(summary = "禁用能力")
    @PutMapping("/disable/{id}")
    public Result<Void> disableCapability(@PathVariable("id") String id) {
        capabilityService.disableCapability(id);
        return Result.success();
    }

    @Operation(summary = "启用能力")
    @PutMapping("/enable/{id}")
    public Result<Void> enableCapability(@PathVariable("id") String id) {
        capabilityService.enableCapability(id);
        return Result.success();
    }

    @Operation(summary = "删除能力")
    @DeleteMapping("/delete/{id}")
    public Result<Void> deleteCapability(@PathVariable("id") String id) {
        capabilityService.deleteCapability(id);
        return Result.success();
    }

    @Operation(summary = "获取文件类型下拉列表")
    @GetMapping("/file-type/list")
    public Result<List<FileTypeOptionResponse>> listFileTypeOptions() {
        return Result.success(capabilityService.listFileTypeOptions());
    }

    @Operation(summary = "获取模板类型下拉列表")
    @GetMapping("/tool/list")
    public Result<List<ToolOptionResponse>> listToolOptions() {
        return Result.success(capabilityService.listToolOptions());
    }

    @Operation(summary = "获取能力标签列表")
    @GetMapping("/tag/list")
    public Result<List<TagOptionResponse>> listTagOptions() {
        return Result.success(capabilityService.listTagOptions());
    }

    @Operation(summary = "获取启用模型下拉列表")
    @GetMapping("/model/list")
    public Result<List<ModelOptionResponse>> listModelOptions() {
        return Result.success(capabilityService.listModelOptions());
    }

    @Operation(summary = "运行能力")
    @PostMapping("/run")
    public Result<Void> runCapability(@RequestBody CapabilityRunRequest request) {
        capabilityService.runCapability(request);
        return Result.success();
    }

    @Operation(summary = "选择数据集分页查询")
    @GetMapping("/dataset/page")
    public Result<PageResponse<DatasetSelectPageResponse>> pageDatasetSelect(
            @RequestParam(value = "page_num", defaultValue = "1") Integer pageNum,
            @RequestParam(value = "page_size", defaultValue = "12") Integer pageSize,
            @RequestParam(value = "dataset_name", required = false) String datasetName,
            @RequestParam(value = "sort_order", required = false) String sortOrder) {
        DatasetSelectPageRequest request = new DatasetSelectPageRequest();
        request.setPageNum(pageNum);
        request.setPageSize(pageSize);
        request.setDatasetName(datasetName);
        request.setSortOrder(sortOrder);
        return Result.success(capabilityService.pageDatasetSelect(request));
    }
}
