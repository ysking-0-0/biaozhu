
package com.bytefactory.annotation.platform.backend_layout.dto.response.capability;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class CapabilityDetailResponse {

    @JsonProperty("id")
    private String id;

    @JsonProperty("capability_name")
    private String capabilityName;

    @JsonProperty("status")
    private Integer status;

    @JsonProperty("status_desc")
    private String statusDesc;

    @JsonProperty("default_version_id")
    private String defaultVersionId;

    @JsonProperty("default_version_alias")
    private String defaultVersionAlias;

    @JsonProperty("input_dataset_type_id")
    private String inputDatasetTypeId;

    @JsonProperty("input_dataset_type_name")
    private String inputDatasetTypeName;

    @JsonProperty("output_dataset_type_id")
    private String outputDatasetTypeId;

    @JsonProperty("output_dataset_type_name")
    private String outputDatasetTypeName;

    @JsonProperty("template_type_id")
    private String templateTypeId;

    @JsonProperty("template_type_name")
    private String templateTypeName;

    @JsonProperty("creator_name")
    private String creatorName;

    @JsonProperty("created_time")
    private Long createdTime;

    @JsonProperty("description")
    private String description;

    @JsonProperty("tag_names")
    private List<String> tagNames;

    @JsonProperty("versions")
    private List<CapabilityVersionPageResponse> versions;

    @JsonProperty("run_logs")
    private List<CapabilityRunLogResponse> runLogs;
}
