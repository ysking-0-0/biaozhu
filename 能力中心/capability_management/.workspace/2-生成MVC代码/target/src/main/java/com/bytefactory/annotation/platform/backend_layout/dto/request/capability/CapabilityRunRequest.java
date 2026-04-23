
package com.bytefactory.annotation.platform.backend_layout.dto.request.capability;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CapabilityRunRequest {

    @JsonProperty("capability_id")
    private String capabilityId;

    @JsonProperty("version_id")
    private String versionId;

    @JsonProperty("input_dataset_id")
    private String inputDatasetId;

    @JsonProperty("output_dataset_name")
    private String outputDatasetName;
}
