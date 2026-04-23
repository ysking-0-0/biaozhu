
package com.bytefactory.annotation.platform.backend_layout.dto.request.capability;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.util.List;

@Data
public class CapabilityUpdateRequest {

    @JsonProperty("id")
    private String id;

    @JsonProperty("capability_name")
    private String capabilityName;

    @JsonProperty("input_dataset_type")
    private String inputDatasetType;

    @JsonProperty("output_dataset_type")
    private String outputDatasetType;

    @JsonProperty("template_type")
    private String templateType;

    @JsonProperty("description")
    private String description;

    @JsonProperty("tag_names")
    private List<String> tagNames;
}
