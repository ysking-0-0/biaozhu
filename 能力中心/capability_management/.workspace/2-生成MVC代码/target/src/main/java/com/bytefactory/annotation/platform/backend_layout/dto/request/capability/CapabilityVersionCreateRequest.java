
package com.bytefactory.annotation.platform.backend_layout.dto.request.capability;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class CapabilityVersionCreateRequest {

    @JsonProperty("capability_id")
    private String capabilityId;

    @JsonProperty("version_alias")
    private String versionAlias;

    @JsonProperty("model_config_type")
    private Integer modelConfigType;

    @JsonProperty("docker_image")
    private String dockerImage;

    @JsonProperty("model_id")
    private String modelId;

    @JsonProperty("label_mapping_type")
    private Integer labelMappingType;

    @JsonProperty("need_gpu")
    private Integer needGpu;

    @JsonProperty("cpu_cores")
    private Integer cpuCores;

    @JsonProperty("gpu_memory")
    private Integer gpuMemory;

    @JsonProperty("ram_memory")
    private Integer ramMemory;

    @JsonProperty("params")
    private List<CapabilityVersionParamDTO> params;
}
