
package com.bytefactory.annotation.platform.backend_layout.dto.response.capability;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class CapabilityVersionDetailResponse {

    @JsonProperty("id")
    private String id;

    @JsonProperty("version_no")
    private String versionNo;

    @JsonProperty("version_alias")
    private String versionAlias;

    @JsonProperty("version_status")
    private Integer versionStatus;

    @JsonProperty("version_status_desc")
    private String versionStatusDesc;

    @JsonProperty("model_config_type")
    private Integer modelConfigType;

    @JsonProperty("model_config_type_desc")
    private String modelConfigTypeDesc;

    @JsonProperty("model_id")
    private String modelId;

    @JsonProperty("model_name")
    private String modelName;

    @JsonProperty("docker_image")
    private String dockerImage;

    @JsonProperty("label_mapping_type")
    private Integer labelMappingType;

    @JsonProperty("label_mapping_type_desc")
    private String labelMappingTypeDesc;

    @JsonProperty("need_gpu")
    private Integer needGpu;

    @JsonProperty("cpu_cores")
    private Integer cpuCores;

    @JsonProperty("gpu_memory")
    private Integer gpuMemory;

    @JsonProperty("ram_memory")
    private Integer ramMemory;

    @JsonProperty("params")
    private List<CapabilityVersionParamResponse> params;
}
